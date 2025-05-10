from sqlalchemy.future import select
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Dict, Any, Optional

from main.models import Playlist

class PlaylistManager:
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
