import pytest
from main.models import Playlist ,Song
from sqlalchemy import select
from sqlalchemy.orm import selectinload

@pytest.mark.asyncio
class TestPlaylistModel:

    async def test_create_playlist(self, session):
        playlist = Playlist(playlist_name="Test 1", is_favorite=True)
        session.add(playlist)
        await session.commit()

        result = await session.execute(select(Playlist))
        found = result.scalars().first()

        assert found.playlist_name == "Test 1"
        assert found.is_favorite == True

    async def test_adding_songs(self, session):
        playlist = Playlist(playlist_name="Test 2", is_favorite=False)
        session.add(playlist)
        await session.flush() 

        song1 = Song(song_name="Test Song 1", song_data="/music/test_song_1.mp3", playlist_id=playlist.playlist_id)
        song2 = Song(song_name="Test Song 2", song_data="/music/test_song_2.mp3", playlist_id=playlist.playlist_id)
        session.add(song1)
        session.add(song2)
        await session.commit()

        result = await session.execute(
            select(Playlist).options(selectinload(Playlist.songs))
        )
        found = result.scalars().first()

        assert found.playlist_name == "Test 2"
        assert found.is_favorite is False
        assert len(found.songs) == 2
        assert found.songs[0].song_name == "Test Song 1"
        assert found.songs[0].song_data == "/music/test_song_1.mp3"
        assert found.songs[1].song_name == "Test Song 2"
        assert found.songs[1].song_data == "/music/test_song_2.mp3"
        assert found.songs[0].playlist_id == found.playlist_id
        assert found.songs[1].playlist_id == found.playlist_id



    async def test_removing_songs(self, session):

        playlist = Playlist(playlist_name="Test 3", is_favorite=False)
        session.add(playlist)
        await session.flush()

        song1 = Song(song_name="Test Song 3", song_data="/music/test_song_3.mp3", playlist_id=playlist.playlist_id)
        song2 = Song(song_name="Test Song 4", song_data="/music/test_song_4.mp3", playlist_id=playlist.playlist_id)
        session.add_all([song1, song2])
        await session.commit()

        song_to_delete = await session.get(Song, song1.song_id)
        await session.delete(song_to_delete)
        await session.commit()

        result = await session.execute(
            select(Playlist).options(selectinload(Playlist.songs))
        )
        found = result.scalars().first()

        assert len(found.songs) == 1
        remaining_song = found.songs[0]
        assert remaining_song.song_name == "Test Song 4"
        assert remaining_song.song_data == "/music/test_song_4.mp3"
        assert remaining_song.song_id == song2.song_id
        assert remaining_song.playlist_id == playlist.playlist_id


