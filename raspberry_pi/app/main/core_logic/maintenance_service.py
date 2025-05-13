# Löscht Songs, die nicht in einer Playlist sind, kp wie oder in welchen intervall das laufen soll.

import os
import aiofiles
import aiofiles.os
from sqlalchemy import select, func
from sqlalchemy.orm import selectinload # Not strictly needed for this query but good for others
from main.models import Song # Assuming playlist_songs is your Table object
from main.models.Playlist import playlist_songs
from main.logger import setup_logger
from sqlalchemy.ext.asyncio import AsyncSession

logger = setup_logger(__name__)

class MaintenanceService:
    @staticmethod
    async def delete_orphaned_songs(session: AsyncSession):
        """
        Finds songs not in any playlist and deletes them (file & DB record).
        Call this within its own 'async with session.begin():' block.
        """
        logger.info("Starting orphaned song cleanup...")

        # Subquery to find all song_ids that ARE present in the playlist_songs association table
        songs_in_any_playlist_subquery = select(playlist_songs.c.song_id).distinct().subquery()

        stmt = select(Song).where(Song.song_id.notin_(select(songs_in_any_playlist_subquery)))
        
        result = await session.execute(stmt)
        orphaned_songs = result.scalars().all()

        if not orphaned_songs:
            logger.info("No orphaned songs found.")
            return 0

        deleted_count = 0
        for song in orphaned_songs:
            logger.info(f"Processing orphaned song: ID {song.song_id}, Path: {song.song_path}")
            try:
                if song.song_path and await aiofiles.os.path.exists(song.song_path):
                    await aiofiles.os.remove(song.song_path)
                    logger.info(f"Deleted file: {song.song_path}")
                await session.delete(song) 
                deleted_count += 1
            except Exception as e:
                logger.error(f"Error deleting orphaned song {song.song_id} (Path: {song.song_path}): {e}", exc_info=True)
        
        logger.info(f"Staged {deleted_count} orphaned songs for deletion.")
        return deleted_count