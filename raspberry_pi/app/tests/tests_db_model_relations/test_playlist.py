import pytest
from sqlalchemy import select
from sqlalchemy.orm import selectinload

from main.models import Playlist, Song


@pytest.mark.asyncio
class TestPlaylistModel:

    async def test_create_playlist(self, session):
        playlist = Playlist(title="Test 1", visibility="PRIVATE")
        session.add(playlist)
        await session.commit()

        result = await session.execute(select(Playlist))
        found = result.scalars().first()

        assert found.title == "Test 1"
        assert found.visibility == "PRIVATE"

    async def test_adding_songs(self, session):
        playlist = Playlist(title="Test 2", visibility="INTERN")
        session.add(playlist)

        song1 = Song(song_name="Test Song 1", artist="Artist 1", seconds=180, song_path="/music/test1.mp3")
        song2 = Song(song_name="Test Song 2", artist="Artist 2", seconds=200, song_path="/music/test2.mp3")

        playlist.songs.extend([song1, song2])

        session.add_all([song1, song2])
        await session.commit()

        result = await session.execute(
            select(Playlist).options(selectinload(Playlist.songs))
        )
        found = result.scalars().first()

        assert found.title == "Test 2"
        assert len(found.songs) == 2
        assert {s.song_name for s in found.songs} == {"Test Song 1", "Test Song 2"}

    async def test_removing_songs(self, session):
        playlist = Playlist(title="Test 3", visibility="PUBLIC")
        session.add(playlist)

        song1 = Song(song_name="Test Song 3", artist="Artist 3", seconds=220, song_path="/music/test3.mp3")
        song2 = Song(song_name="Test Song 4", artist="Artist 4", seconds=240, song_path="/music/test4.mp3")

        playlist.songs.extend([song1, song2])
        session.add_all([song1, song2])
        await session.commit()

        # Remove song1 from playlist (but not necessarily from DB)
        playlist.songs.remove(song1)
        await session.commit()

        result = await session.execute(
            select(Playlist).options(selectinload(Playlist.songs)).where(Playlist.id == playlist.id)
        )
        found = result.scalars().first()

        assert found is not None
        assert len(found.songs) == 1
        assert found.songs[0].song_name == "Test Song 4"
