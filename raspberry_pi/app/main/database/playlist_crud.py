from sqlalchemy.future import select
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Dict, Any, Optional

from main.models import Playlist 
from main.logger import setup_logger

logger = setup_logger(__name__) # Initialize logger for this module

class PlaylistManager:
    """Manages database operations for Playlist models without committing transactions."""

    @staticmethod
    async def get_by_id(session: AsyncSession, playlist_id: int) -> Optional[Playlist]:
        """
        Retrieve a Playlist by its primary key (ID).

        Args:
            session: The SQLAlchemy async session.
            playlist_id: The ID of the playlist to retrieve.

        Returns:
            The Playlist object if found, otherwise None.
        """
        try:
            result = await session.execute(
                select(Playlist).where(Playlist.id == playlist_id)
            )
            return result.scalar_one_or_none()
        except Exception as e:
            logger.error(f"Error fetching playlist by id {playlist_id}: {e}", exc_info=True)
            return None

    @staticmethod
    async def create(session: AsyncSession, playlist_data: Dict[str, Any]) -> Playlist:
        """
        Create a new Playlist instance and add it to the session (stages for commit).

        Args:
            session: The SQLAlchemy async session.
            playlist_data: A dictionary containing the attributes for the new playlist,
                           including its primary key 'id'. 
                           Example: {"id": 101, "title": "My Playlist", ...}

        Returns:
            The newly created (but not yet committed) Playlist object.
        """
        new_playlist = Playlist(**playlist_data)
        session.add(new_playlist)
        logger.info(f"Staged new playlist for creation with data: {playlist_data}")
        return new_playlist

    @staticmethod
    async def get_or_create(
        session: AsyncSession,
        playlist_id: int, 
        defaults: Optional[Dict[str, Any]] = None
    ) -> Playlist:
        """
        Retrieve a Playlist by ID, or create it if it doesn't exist.

        Checks if a playlist with the given `playlist_id` exists. If yes, returns it.
        If not, creates a new playlist using the `playlist_id` as the primary key
        and any key-value pairs provided in the `defaults` dictionary for other attributes.
        Does not commit the transaction.

        Args:
            session: The SQLAlchemy async session.
            playlist_id: The primary key ID of the playlist to get or create.
            defaults: A dictionary of default values for other attributes if creating.

        Returns:
            The existing or newly created Playlist object.
        """
        playlist_instance = await PlaylistManager.get_by_id(session, playlist_id)
        if playlist_instance:
            logger.debug(f"Playlist with id {playlist_id} found in DB.")
            return playlist_instance
        else:
            logger.info(f"Playlist with id {playlist_id} not found, creating new one.")
            if defaults is None:
                defaults = {}
            
            creation_data = defaults.copy()
            creation_data['id'] = playlist_id # Explicitly set the primary key for creation

            return await PlaylistManager.create(session, creation_data)