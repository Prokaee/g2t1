from sqlalchemy.future import select
from sqlalchemy.ext.asyncio import AsyncSession
from main.models.Song import Song # Assuming Song is directly in models or models.Song refers to the file
from typing import Optional # Added for clarity in return type, though | None is also valid

class SongManager:
    """
    Manages database operations for Song entities.
    """

    @staticmethod
    async def get_by_id(session: AsyncSession, song_id: int) -> Optional[Song]: # Changed to Optional[Song] for consistency
        """
        Retrieves a Song entity by its primary key (song_id).

        Args:
            session: The SQLAlchemy async session.
            song_id: The ID of the song to retrieve.

        Returns:
            The Song ORM object if found, otherwise None.
        """
        res = await session.execute(select(Song).where(Song.song_id==song_id))
        return res.scalar_one_or_none()

    @staticmethod
    async def create(session: AsyncSession, **kwargs) -> Song:
        """
        Creates a new Song entity with the given attributes.

        Args:
            session: The SQLAlchemy async session.
            **kwargs: Keyword arguments representing the attributes of the new song
                      (e.g., song_id, song_name, artist, seconds, song_path).

        Returns:
            The newly created Song ORM object.
        """
        song = Song(**kwargs)
        session.add(song)
        return song