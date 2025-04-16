import asyncio
from sqlalchemy import select
from database.database import get_session
from models import Song

async def insert_single_song():
    async with get_session() as session:
        new_song = Song(
            song_name="Test Song",
            song_data="/music/test_song.mp3",
            playlist_id=None  # oder eine ID, falls du es zuordnen willst
        )
        session.add(new_song)
        await session.commit()
        print("Song gespeichert mit ID:", new_song.song_id)

async def show_all_songs():
    async with get_session() as session:
        result = await session.execute(select(Song))
        songs = result.scalars().all()
        for song in songs:
            print(f"🎵 {song.song_id}: {song.song_name} - {song.song_data}")

if __name__ == "__main__":
    asyncio.run(insert_single_song())
    asyncio.run(show_all_songs())
