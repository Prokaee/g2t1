from sqlalchemy.future import select
from sqlalchemy import insert, delete
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Dict, Any, Optional, List
from main.models import Playlist
from main.models.Playlist import playlist_songs

class PlaylistManager:
    
    @staticmethod
    async def replace_songs(session, playlist_id: int, song_ids: List[int]):
        await session.execute(
            delete(playlist_songs)
            .where(playlist_songs.c.playlist_id == playlist_id)
        )
        if song_ids:
            await session.execute(
                insert(playlist_songs),
                [
                    {"playlist_id": playlist_id, "song_id": s}
                    for s in song_ids
                ]
            )


    @staticmethod
    async def get_by_id(session: AsyncSession, playlist_id: int) -> Optional[Playlist]:
        return (
            await session.execute(
                select(Playlist).where(Playlist.id == playlist_id)
            )
        ).scalar_one_or_none()

    @staticmethod
    async def create(session: AsyncSession, playlist_data: Dict[str, Any]) -> Playlist:
        playlist = Playlist(**playlist_data)
        session.add(playlist)
        return playlist

    @staticmethod
    async def get_or_create(
        session: AsyncSession,
        playlist_id: int,
        defaults: Optional[Dict[str, Any]] = None
    ) -> Playlist:
        playlist = await PlaylistManager.get_by_id(session, playlist_id)
        if playlist:
            return playlist
        new_data = {**(defaults or {}), 'id': playlist_id}
        return await PlaylistManager.create(session, new_data)

    @staticmethod
    async def get_first_song_in_playlist(session: AsyncSession, playlist_id: int) -> Optional[int]:
        result = await session.execute(
            select(playlist_songs.c.song_id)
            .where(playlist_songs.c.playlist_id == playlist_id)
            .order_by(playlist_songs.c.song_id)
        )
        return result.scalars().first()