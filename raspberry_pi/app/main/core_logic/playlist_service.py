import asyncio
from typing import List, Optional

from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select

from main.database.playlist_crud import PlaylistManager
from main.core_logic.song_service import fetch_or_create_song
from main.models import Playlist, Song
from main.models.Playlist import playlist_songs
from main.communication.schemas import PlaylistDTO
from main.logger import setup_logger


import aiofiles
import aiofiles.os
import os

logger = setup_logger(__name__)


class PlaylistService:
    """Handles business logic related to Playlists."""

    @staticmethod
    async def delete_orphaned_songs(session: AsyncSession) -> int:
        """
        Finds songs not in any playlist and deletes them (file & DB record).
        Must be called inside a transaction started by the caller.
        Returns number of songs deleted.
        """
        logger.info("Starting orphaned song cleanup in DB...")

        subq = select(playlist_songs.c.song_id).distinct().subquery()
        stmt = select(Song).where(Song.song_id.notin_(select(subq)))

        result = await session.execute(stmt)
        orphaned = result.scalars().all()

        if not orphaned:
            logger.info("No orphaned DB entries found.")
            return 0

        deleted = 0
        for song in orphaned:
            logger.info(f"Orphaned song ID {song.song_id}, Path {song.song_path}")
            try:
                if song.song_path and await aiofiles.os.path.exists(song.song_path):
                    await aiofiles.os.remove(song.song_path)
                    logger.info(f"Deleted file: {song.song_path}")
                await session.delete(song)
                deleted += 1
            except Exception as e:
                logger.error(f"Error deleting orphan {song.song_id}: {e}", exc_info=True)

        logger.info(f"Deleted {deleted} orphaned songs from DB and FS.")
        return deleted

    @staticmethod
    async def delete_orphaned_files_only(session: AsyncSession) -> int:
        """
        Scans the SONG_DIRECTORY for files that have no corresponding DB record and deletes them.
        Does NOT delete DB records. Useful to clean stray files on disk.
        Returns number of files deleted.
        """
        from pathlib import Path
        from main.core_logic.song_service import SONG_DIRECTORY

        logger.info("Starting orphaned file cleanup in SONG_DIRECTORY...")
        # Gather all file paths in the directory
        try:
            files = await asyncio.to_thread(lambda: [str(p) for p in Path(SONG_DIRECTORY).iterdir() if p.is_file()])
        except Exception as e:
            logger.error(f"Failed to list SONG_DIRECTORY {SONG_DIRECTORY}: {e}", exc_info=True)
            return 0

        # Fetch all known song paths from DB
        result = await session.execute(select(Song.song_path))
        known_paths = {row[0] for row in result.all() if row[0]}

        # Identify orphan files
        orphan_files = [f for f in files if f not in known_paths]
        if not orphan_files:
            logger.info("No orphaned files found in directory.")
            return 0

        # Delete orphan files
        deleted = 0
        for filepath in orphan_files:
            try:
                await asyncio.to_thread(os.remove, filepath)
                logger.info(f"Deleted orphan file: {filepath}")
                deleted += 1
            except Exception as e:
                logger.error(f"Error deleting file {filepath}: {e}", exc_info=True)

        logger.info(f"Deleted {deleted} orphaned files from SONG_DIRECTORY.")
        return deleted

    @staticmethod
    async def process_playlist_update_from_backend(
        session: AsyncSession,
        playlist_dto: PlaylistDTO,
    ) -> Optional[Playlist]:
        """
        Synchronizes playlist with backend data, and removes orphaned songs.
        The caller is responsible for transaction management (opening/committing).
        """
        logger.info(
            f"Processing playlist update ID {playlist_dto.id}, Title '{playlist_dto.title}'"
        )

        if not playlist_dto:
            logger.info("No PlaylistDTO provided.")
            return None

        # Create or update the playlist entity
        playlist_obj = await PlaylistManager.get_or_create(
            session,
            playlist_id=playlist_dto.id,
            defaults={
                "title": playlist_dto.title,
                "visibility": playlist_dto.visibility.value,
            },
        )
        if not playlist_obj:
            logger.error(
                f"Failed to get/create playlist {playlist_dto.id}."
            )
            return None

        # Build new song list
        songs: List[Song] = []
        if playlist_dto.songs:
            for sid in playlist_dto.songs:
                song = await fetch_or_create_song(session, sid)
                if song:
                    songs.append(song)
                else:
                    logger.warning(f"Could not fetch/create song {sid}.")
        else:
            logger.info(f"Playlist {playlist_dto.id} contains no songs.")

        # Replace playlist-song associations
        song_ids = [s.song_id for s in songs]
        await PlaylistManager.replace_songs(
            session, playlist_obj.id, song_ids
        )

        # Cleanup orphaned DB entries and files
        removed_db = await PlaylistService.delete_orphaned_songs(session)
        logger.info(f"Cleanup removed {removed_db} orphaned DB entries.")

        # Cleanup orphan files on disk
        removed_files = await PlaylistService.delete_orphaned_files_only(session)
        logger.info(f"Cleanup removed {removed_files} orphaned files.")

        return playlist_obj
