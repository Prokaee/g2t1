from sqlalchemy.future import select
from sqlalchemy.ext.asyncio import AsyncSession
from main.models.Song import Song

class SongManager:
    @staticmethod
    async def get_by_id(session: AsyncSession, song_id: int) -> Song | None:
        res = await session.execute(select(Song).where(Song.song_id==song_id))
        return res.scalar_one_or_none()

    @staticmethod
    async def create(session: AsyncSession, **kwargs) -> Song:
        song = Song(**kwargs)
        session.add(song)
        await session.commit()
        await session.refresh(song)
        return song
