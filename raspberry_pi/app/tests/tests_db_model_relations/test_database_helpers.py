import pytest
from unittest.mock import patch
from contextlib import asynccontextmanager
from main.models import Playlist, Song, StateFile
from main.database.database_helpers import (
    get_next_song_in_playlist,
    set_statefile_field,
    get_statefile_field,
)

@pytest.mark.asyncio
class TestStateFileInit:

    @asynccontextmanager
    async def patched_session(self, session):
        yield session

    async def test_get_next_song_in_playlist(self, session):

        playlist = Playlist(playlist_name="TestPlaylist")
        session.add(playlist)
        await session.flush()

        songs = [
            Song(song_name="Chill Vibes1", song_data="Lofi · 2023 · 4:20", song_path="/music/chill_vibes1.mp3", playlist_id=playlist.playlist_id, playlist_position=0),
            Song(song_name="Chill Vibes2", song_data="Lofi · 2023 · 5:10", song_path="/music/chill_vibes2.mp3", playlist_id=playlist.playlist_id, playlist_position=1),
            Song(song_name="Chill Vibes3", song_data="Lofi · 2023 · 2:10", song_path="/music/chill_vibes3.mp3", playlist_id=playlist.playlist_id, playlist_position=2),
        ]
        session.add_all(songs)
        await session.flush()

        statefile = StateFile(
            stateFile_id=1,
            webapp_assigned_device_id="test_device",
            device_room_id=1,
            cluster_id=1,
            web_server_address="localhost",
            web_server_port=8000,
            currently_running_song_id=songs[0].song_id,
            currently_running_playlist_id=playlist.playlist_id
        )
        session.add(statefile)
        await session.commit()

        next_song = await get_next_song_in_playlist(session)
        assert next_song is not None
        assert next_song.song_name == "Chill Vibes2"

        next_song = await get_next_song_in_playlist(session)
        assert next_song is not None
        assert next_song.song_name == "Chill Vibes3"

        next_song = await get_next_song_in_playlist(session)
        assert next_song is not None
        assert next_song.song_name == "Chill Vibes1"

        await set_statefile_field(session, "currently_running_song_id", songs[2].song_id)
        looped_song = await get_next_song_in_playlist(session)
        assert looped_song is not None
        assert looped_song.song_name == "Chill Vibes1"

        await set_statefile_field(session, "currently_running_song_id", None)
        result = await get_next_song_in_playlist(session)
        assert result is None
