from sqlalchemy.future import select
from sqlalchemy import insert, delete
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Dict, Any, Optional, List
from main.models import Playlist
from main.models.Playlist import playlist_songs

class PlaylistManager:
    """
    Manages CRUD operations and song associations for Playlist entities.
    """
    
    @staticmethod
    async def replace_songs(session: AsyncSession, playlist_id: int, song_ids: List[int]):
        """
        Replaces all songs associated with a given playlist with a new list of songs.

        This is done by first deleting all existing song associations for the playlist
        and then inserting new associations for the provided song IDs.
        The order of song_ids in the input list is not explicitly preserved by this
        method in the database unless the 'playlist_songs' association table
        has a position column that is handled separately or by database defaults/triggers.

        Args:
            session: The SQLAlchemy async session.
            playlist_id: The ID of the playlist whose songs are to be replaced.
            song_ids: A list of song IDs to associate with the playlist.
                    If empty, all existing songs for the playlist will be removed.
        """
        await session.execute(
            delete(playlist_songs)
            .where(playlist_songs.c.playlist_id == playlist_id)
        )
        if song_ids:
            await session.execute(
                insert(playlist_songs),
                [
                    {"playlist_id": playlist_id, "song_id": s_id} # Renamed s to s_id for clarity
                    for s_id in song_ids
                ]
            )

    @staticmethod
    async def get_by_id(session: AsyncSession, playlist_id: int) -> Optional[Playlist]:
        """
        Retrieves a Playlist entity by its primary key (ID).

        Args:
            session: The SQLAlchemy async session.
            playlist_id: The ID of the playlist to retrieve.

        Returns:
            The Playlist ORM object if found, otherwise None.
        """
        return (
            await session.execute(
                select(Playlist).where(Playlist.id == playlist_id)
            )
        ).scalar_one_or_none()

    @staticmethod
    async def create(session: AsyncSession, playlist_data: Dict[str, Any]) -> Playlist:
        """
        Creates a new Playlist entity with the given data.

        Args:
            session: The SQLAlchemy async session.
            playlist_data: A dictionary containing the attributes for the new playlist.

        Returns:
            The newly created Playlist ORM object.
        """
        playlist = Playlist(**playlist_data)
        session.add(playlist)
        return playlist

    @staticmethod
    async def get_or_create(
        session: AsyncSession,
        playlist_id: int,
        defaults: Optional[Dict[str, Any]] = None
    ) -> Playlist:
        """
        Retrieves a Playlist by its ID, or creates it if it does not exist.

        If the playlist is created, it will be initialized with the 'id' from
        playlist_id and any key-value pairs provided in the 'defaults' dictionary.

        Args:
            session: The SQLAlchemy async session.
            playlist_id: The ID of the playlist to retrieve or create.
            defaults: A dictionary of default values to use if the playlist is created.
                      The 'id' will be overridden by playlist_id.

        Returns:
            The existing or newly created Playlist ORM object.
        """
        playlist = await PlaylistManager.get_by_id(session, playlist_id)
        if playlist:
            return playlist
        new_data = {**(defaults or {}), 'id': playlist_id}
        return await PlaylistManager.create(session, new_data)

    @staticmethod
    async def get_first_song_in_playlist(session: AsyncSession, playlist_id: int) -> Optional[int]:
        """
        Retrieves the ID of the first song in a given playlist, ordered by song_id.

        Note: This ordering is by the song's own ID, not by a specific position
        within the playlist, unless the 'playlist_songs' table or relationship
        is structured to enforce a different order that this query respects.

        Args:
            session: The SQLAlchemy async session.
            playlist_id: The ID of the playlist from which to get the first song.

        Returns:
            The song_id (int) of the first song if the playlist is not empty,
            otherwise None.
        """
        result = await session.execute(
            select(playlist_songs.c.song_id)
            .where(playlist_songs.c.playlist_id == playlist_id)
            .order_by(playlist_songs.c.song_id)
        )
        return result.scalars().first()