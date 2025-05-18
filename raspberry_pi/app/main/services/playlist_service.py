import asyncio
from typing import List, Optional

from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select

from main.database.playlist_crud import PlaylistManager
from main.database.cluster_crud import ClusterManager
from main.services.song_service import fetch_or_create_song # Assuming this is the correct import path
from main.models import Playlist, Song
from main.models.Playlist import playlist_songs # Assuming this is the association table object
from main.communication.backend.schemas import PlaylistDTO # Assuming this is the correct import path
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
        active_ids = {cluster.playlist1_id, cluster.playlist2_id}

        result = await session.execute(select(Playlist.id))
        all_ids = {row[0] for row in result.all()}

        orphan_ids = all_ids - active_ids

        deleted = 0
        for pid in orphan_ids:
            try:
                playlist = await PlaylistManager.get_by_id(session, pid)
                if playlist:
                    await session.delete(playlist)
                    logger.info(f"Deleted orphan playlist ID {pid}.")
                    deleted += 1
            except Exception as e:
                logger.error(f"Error deleting playlist ID {pid}: {e}", exc_info=True)

        return deleted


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
            logger.info("No orphaned DB entries found.")
            return 0

        deleted_count = 0
        for song in orphaned_songs:
            logger.info(f"Orphaned song ID {song.song_id}, Path {song.song_path}")
            try:
                if song.song_path and await aiofiles.os.path.exists(song.song_path):
                    await aiofiles.os.remove(song.song_path)
                    logger.info(f"Deleted file: {song.song_path}")
                await session.delete(song)
                deleted_count += 1
            except Exception as e:
                logger.error(f"Error deleting orphan {song.song_id}: {e}", exc_info=True)

        logger.info(f"Deleted {deleted_count} orphaned songs from DB and FS.")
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
        from main.services.song_service import SONG_DIRECTORY

        logger.info("Starting orphaned file cleanup in SONG_DIRECTORY...")
        
        try:
            song_dir_path = Path(SONG_DIRECTORY)
            if not await asyncio.to_thread(song_dir_path.is_dir):
                logger.warning(f"SONG_DIRECTORY {SONG_DIRECTORY} does not exist or is not a directory. Skipping orphaned file cleanup.")
                return 0
            directory_files_str = await asyncio.to_thread(os.listdir, SONG_DIRECTORY)
            files_in_directory = [
                str(song_dir_path / f) for f in directory_files_str 
                if await asyncio.to_thread(lambda p: (song_dir_path / p).is_file(), f)
            ]
        except Exception as e:
            logger.error(f"Failed to list SONG_DIRECTORY {SONG_DIRECTORY}: {e}", exc_info=True)
            return 0

        
        result = await session.execute(select(Song.song_path))
        known_db_paths = {row[0] for row in result.all() if row[0]}

        
        orphan_files_on_disk = [f_path for f_path in files_in_directory if f_path not in known_db_paths]
        
        if not orphan_files_on_disk:
            logger.info("No orphaned files found in directory.")
            return 0

        
        deleted_file_count = 0
        for filepath in orphan_files_on_disk:
            try:
                await asyncio.to_thread(os.remove, filepath)
                logger.info(f"Deleted orphan file: {filepath}")
                deleted_file_count += 1
            except Exception as e:
                logger.error(f"Error deleting file {filepath}: {e}", exc_info=True)

        logger.info(f"Deleted {deleted_file_count} orphaned files from SONG_DIRECTORY.")
        return deleted_file_count

    @staticmethod
    async def process_playlist_update_from_backend(
        session: AsyncSession,
        playlist_dto: PlaylistDTO,
    ) -> Optional[Playlist]:
        """
        Synchronizes a local playlist with data received from the backend.

        This involves getting or creating the playlist entity, replacing its
        associated songs based on the song IDs in the DTO, and then performing
        cleanup operations to delete orphaned song database entries and orphaned
        audio files from the filesystem.
        The caller is responsible for managing the overall database transaction.

        Args:
            session: The SQLAlchemy async session.
            playlist_dto: A PlaylistDTO object containing the playlist ID, title,
                          and a list of song IDs.

        Returns:
            The synchronized Playlist ORM object if successful, otherwise None.
        """
        logger.info(
            f"Processing playlist update ID {playlist_dto.id}, Title '{playlist_dto.title}'"
        )

        if not playlist_dto:
            logger.info("No PlaylistDTO provided.")
            return None

        
        playlist_obj = await PlaylistManager.get_or_create(
            session,
            playlist_id=playlist_dto.id,
            defaults={
                "title": playlist_dto.title,
            },
        )
        if not playlist_obj:
            logger.error(
                f"Failed to get/create playlist {playlist_dto.id}."
            )
            return None

        
        processed_songs: List[Song] = []
        if playlist_dto.songs:
            for song_id_from_dto in playlist_dto.songs:
                song_orm_object = await fetch_or_create_song(session, song_id_from_dto)
                if song_orm_object:
                    processed_songs.append(song_orm_object)
                else:
                    logger.warning(f"Could not fetch/create song with ID {song_id_from_dto} for playlist {playlist_dto.id}.")
        else:
            logger.info(f"Playlist {playlist_dto.id} (DTO) contains no songs; existing songs will be cleared.")

        
        song_ids_to_associate = [s.song_id for s in processed_songs]
        await PlaylistManager.replace_songs(
            session, playlist_obj.id, song_ids_to_associate
        )
        logger.info(f"Associated {len(song_ids_to_associate)} songs with playlist {playlist_obj.id}.")


        removed_db_playlists = await PlaylistService.delete_orphaned_playlists(session)
        logger.info(f"Cleanup removed {removed_db_playlists} orphaned DB entries after playlist update.")
        
        removed_db_orphans = await PlaylistService.delete_orphaned_songs(session)
        logger.info(f"Cleanup removed {removed_db_orphans} orphaned DB entries after playlist update.")

        
        removed_file_orphans = await PlaylistService.delete_orphaned_files_only(session)
        logger.info(f"Cleanup removed {removed_file_orphans} orphaned files from disk after playlist update.")


        BleManager.ble_update_data()
        return playlist_obj