import asyncio
from typing import List, Optional

from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select

from main.database.playlist_crud import PlaylistManager
from main.database.cluster_crud import ClusterManager
from main.services.song_service import fetch_or_create_song
from main.models import Playlist, Song
from main.models.Playlist import playlist_songs
from main.communication.backend.schemas import PlaylistDTO
from main.logger import setup_logger
from main.communication.ble_arduino.ble_backend_interface import BleManager


import aiofiles
import aiofiles.os
import os

logger = setup_logger(__name__)


class PlaylistService:
    """
    Provides services for managing Playlists, including synchronization with
    backend data and cleanup of orphaned songs and files.
    """

    @staticmethod
    async def delete_orphaned_playlists(
        session: AsyncSession,
    ) -> int:
        """
        Deletes playlists that are no longer referenced in the cluster's
        playlist1_id or playlist2_id.

        :param session: The SQLAlchemy async session.
        :return: Number of playlists deleted.
        """
        cluster = await ClusterManager.get_cluster_from_statefile(session)
        if not cluster:
            logger.warning("delete_orphaned_playlists: No cluster found, skipping.")
            return 0
        active_ids = {pid for pid in [cluster.playlist1_id, cluster.playlist2_id] if pid is not None}

        if not active_ids:
            logger.info("delete_orphaned_playlists: No active playlist IDs in cluster. All existing playlists might be considered orphans.")
        result = await session.execute(select(Playlist.id))
        all_db_playlist_ids = {row[0] for row in result.all()}

        orphan_ids = all_db_playlist_ids - active_ids

        deleted_count = 0
        if not orphan_ids:
            logger.info("delete_orphaned_playlists: No orphaned playlists found to delete.")
            return 0

        for pid in orphan_ids:
            try:
                playlist_to_delete = await PlaylistManager.get_by_id(session, pid)
                if playlist_to_delete:
                    await session.delete(playlist_to_delete)
                    logger.info(f"Deleted orphan playlist ID {pid} ('{playlist_to_delete.title}').")
                    deleted_count += 1
            except Exception as e:
                logger.error(f"Error deleting orphan playlist ID {pid}: {e}", exc_info=True)

        return deleted_count


    @staticmethod
    async def delete_orphaned_songs(session: AsyncSession) -> int:
        """
        Identifies and deletes songs from the database and filesystem
        that are no longer associated with any playlist.

        This method should be called within an existing database transaction
        managed by the caller.

        Args:
            session: The SQLAlchemy async session.

        Returns:
            The number of song records (and their corresponding files) deleted.
        """
        logger.info("Starting orphaned song cleanup in DB...")

        subq = select(playlist_songs.c.song_id).distinct().subquery()
        stmt = select(Song).where(Song.song_id.notin_(select(subq)))

        result = await session.execute(stmt)
        orphaned_songs = result.scalars().all()

        if not orphaned_songs:
            logger.info("No orphaned song DB entries found.")
            return 0

        deleted_count = 0
        for song in orphaned_songs:
            logger.info(f"Processing orphaned song: ID {song.song_id}, Path {song.song_path}, Title '{song.song_name}'")
            try:
                if song.song_path and await aiofiles.os.path.exists(song.song_path):
                    try:
                        await aiofiles.os.remove(song.song_path)
                        logger.info(f"Successfully deleted orphaned file: {song.song_path}")
                    except Exception as file_e:
                        logger.error(f"Error deleting orphaned file {song.song_path}: {file_e}", exc_info=True)
                elif song.song_path:
                    logger.warning(f"Orphaned song ID {song.song_id} has path {song.song_path}, but file does not exist.")

                await session.delete(song)
                logger.info(f"Successfully deleted orphaned song DB entry for ID {song.song_id}.")
                deleted_count += 1
            except Exception as db_e: # Fehler beim Löschen des DB-Eintrags
                logger.error(f"Error deleting orphaned song DB entry for ID {song.song_id}: {db_e}", exc_info=True)

        logger.info(f"Finished orphaned song cleanup. Deleted {deleted_count} orphaned song records (and attempted file deletions).")
        return deleted_count

    @staticmethod
    async def delete_orphaned_files_only(session: AsyncSession) -> int:
        """
        Scans the configured song directory for audio files that do not have a
        corresponding entry in the Song database table and deletes these orphaned files.

        This method does not delete any database records. It is useful for cleaning
        up stray audio files on the disk that are no longer tracked by the application.
        This method should be called within an existing database transaction.

        Args:
            session: The SQLAlchemy async session.

        Returns:
            The number of orphaned files deleted from the filesystem.
        """
        from pathlib import Path
        from main.services.song_service import SONG_DIRECTORY # Import SONG_DIRECTORY

        logger.info("Starting orphaned file cleanup in SONG_DIRECTORY...")

        try:
            song_dir_path = Path(SONG_DIRECTORY)
            if not await asyncio.to_thread(song_dir_path.is_dir): 
                logger.warning(f"SONG_DIRECTORY '{SONG_DIRECTORY}' does not exist or is not a directory. Skipping orphaned file cleanup.")
                return 0
            directory_files_str = []
            try:
                entries = await asyncio.to_thread(os.listdir, song_dir_path)
                for entry in entries:
                    full_path = song_dir_path / entry
                    if await asyncio.to_thread(os.path.isfile, full_path):
                        directory_files_str.append(str(full_path))
            except OSError as e:
                logger.error(f"Error listing directory '{song_dir_path}': {e}", exc_info=True)
                return 0

        except Exception as e: 
            logger.error(f"Failed to prepare for listing SONG_DIRECTORY '{SONG_DIRECTORY}': {e}", exc_info=True)
            return 0

        result = await session.execute(select(Song.song_path))
        known_db_paths = {row[0] for row in result.all() if row[0] is not None}
        orphan_files_on_disk = [
            f_path for f_path in directory_files_str if f_path not in known_db_paths
        ]

        if not orphan_files_on_disk:
            logger.info("No orphaned files found in SONG_DIRECTORY.")
            return 0

        deleted_file_count = 0
        for filepath_str in orphan_files_on_disk:
            try:
                await asyncio.to_thread(os.remove, filepath_str)
                logger.info(f"Deleted orphaned file: {filepath_str}")
                deleted_file_count += 1
            except Exception as e:
                logger.error(f"Error deleting orphaned file {filepath_str}: {e}", exc_info=True)

        logger.info(f"Deleted {deleted_file_count} orphaned files from SONG_DIRECTORY.")
        return deleted_file_count

    @staticmethod
    async def process_playlist_update_from_backend(
        session: AsyncSession,
        playlist_dto: Optional[PlaylistDTO],
    ) -> Optional[Playlist]:
        """
        Synchronizes a local playlist with data received from the backend.

        If playlist_dto is None, it implies that the corresponding playlist on the
        backend might have been deleted or is not applicable. In such cases,
        no specific playlist is updated, but general cleanup operations are still performed.

        Args:
            session: The SQLAlchemy async session.
            playlist_dto: A PlaylistDTO object containing the playlist ID, title,
                          and a list of song IDs. Can be None.

        Returns:
            The synchronized Playlist ORM object if playlist_dto was provided and
            processing was successful, otherwise None.
        """
        playlist_obj: Optional[Playlist] = None

        if playlist_dto is None:
            logger.info(
                "process_playlist_update_from_backend: Received None for playlist_dto. "
                "No specific playlist will be updated. Proceeding with general cleanup."
            )
        else:
            logger.info(
                f"Processing playlist update for DTO: ID {playlist_dto.id}, Title '{playlist_dto.title}'"
            )
            playlist_obj = await PlaylistManager.get_or_create(
                session,
                playlist_id=playlist_dto.id,
                defaults={"title": playlist_dto.title},
            )

            if not playlist_obj:
                logger.error(
                    f"Failed to get or create playlist with ID {playlist_dto.id}. Aborting playlist-specific update."
                )
            else:
                logger.info(
                    f"Playlist-Objekt geladen: ID {playlist_obj.id}, aktueller Titel '{playlist_obj.title}'"
                )
                if playlist_obj.title != playlist_dto.title:
                    old_title = playlist_obj.title
                    playlist_obj.title = playlist_dto.title
                    logger.info(
                        f"Playlist {playlist_obj.id}: Titel geändert von '{old_title}' zu '{playlist_dto.title}'"
                    )
                processed_songs: List[Song] = []
                if playlist_dto.songs:
                    logger.info(f"Playlist DTO {playlist_dto.id} hat {len(playlist_dto.songs)} Songs.")
                    for song_id_from_dto in playlist_dto.songs:
                        if song_id_from_dto is None:
                            logger.warning(
                                f"Encountered a None song_id in DTO for playlist {playlist_dto.id}. Skipping."
                            )
                            continue
                        song_orm_object = await fetch_or_create_song(session, song_id_from_dto)
                        if song_orm_object:
                            processed_songs.append(song_orm_object)
                        else:
                            logger.warning(
                                f"Could not fetch/create song with ID {song_id_from_dto} for playlist {playlist_dto.id}."
                            )
                else:
                    logger.info(
                        f"Playlist DTO {playlist_dto.id} enthält keine Songs oder song-Liste ist None. "
                        "Alle bestehenden Songs in der lokalen Playlist werden gelöscht."
                    )
                song_ids_to_associate = [s.song_id for s in processed_songs if s.song_id is not None]
                await PlaylistManager.replace_songs(
                    session, playlist_obj.id, song_ids_to_associate
                )
                logger.info(
                    f"Associated {len(song_ids_to_associate)} songs with local playlist ID {playlist_obj.id}."
                )
        logger.info("Performing global cleanup operations...")

        removed_db_playlists = await PlaylistService.delete_orphaned_playlists(session)
        logger.info(f"Cleanup removed {removed_db_playlists} orphaned playlists from DB.")

        removed_db_song_orphans = await PlaylistService.delete_orphaned_songs(session)
        logger.info(f"Cleanup removed {removed_db_song_orphans} orphaned song entries from DB (and their files).)")

        removed_file_orphans = await PlaylistService.delete_orphaned_files_only(session)
        logger.info(f"Cleanup removed {removed_file_orphans} orphaned files from disk.")

        try:
            BleManager.ble_update_data()
            logger.info("Successfully notified BLE interface about data update.")
        except Exception as e:
            logger.error(f"Failed to notify BLE interface: {e}", exc_info=True)

        return playlist_obj