# app/tests/integration/test_database_helpers.py
import pytest

from main.models.Playlist import Playlist
from main.models.Song import Song
from main.models.StateFile import StateFile
from main.database.database_helpers import get_next_song_in_playlist, set_statefile_field


@pytest.mark.asyncio
async def test_get_next_song_in_playlist_cycles(session):
    # 1) Playlist und Songs anlegen
    playlist = Playlist(playlist_name="TestPlaylist")
    session.add(playlist)
    await session.flush()  # playlist.playlist_id ist jetzt gesetzt

    songs = [
        Song(
            song_name="Chill Vibes1",
            artist="Artist1",
            seconds=260,
            song_path="/music/chill_vibes1.mp3",
            playlist_id=playlist.playlist_id,
            playlist_position=0
        ),
        Song(
            song_name="Chill Vibes2",
            artist="Artist2",
            seconds=310,
            song_path="/music/chill_vibes2.mp3",
            playlist_id=playlist.playlist_id,
            playlist_position=1
        ),
        Song(
            song_name="Chill Vibes3",
            artist="Artist3",
            seconds=130,
            song_path="/music/chill_vibes3.mp3",
            playlist_id=playlist.playlist_id,
            playlist_position=2
        ),
    ]
    session.add_all(songs)
    await session.flush()

    # 2) StateFile initialisieren auf den ersten Song
    statefile = StateFile(
        stateFile_id=1,
        webapp_assigned_device_id=1,
        device_room_id=1,
        cluster_id=1,
        web_server_address="localhost",
        web_server_port=8000,
        echo_mode_settings=False,
        echo_mode_end="00:00",
        echo_mode_timeout=0,
        timed_playback_settings=False,
        timed_playback_start="00:00",
        default_playlist_id=None,
        currently_running_playlist_id=playlist.playlist_id,
        currently_running_song_id=songs[0].song_id
    )
    session.add(statefile)
    await session.commit()

    # 3) Die Funktion sollte im Kreis weitergehen
    next_song = await get_next_song_in_playlist(session)
    assert next_song.song_name == "Chill Vibes2"

    next_song = await get_next_song_in_playlist(session)
    assert next_song.song_name == "Chill Vibes3"

    next_song = await get_next_song_in_playlist(session)
    assert next_song.song_name == "Chill Vibes1"


@pytest.mark.asyncio
async def test_set_statefile_field_and_handle_none(session):
    # 1) Playlist und zwei Songs anlegen
    playlist = Playlist(playlist_name="AnotherList")
    session.add(playlist)
    await session.flush()

    s1 = Song(
        song_name="A",
        artist="X",
        seconds=100,
        song_path="/music/a.mp3",
        playlist_id=playlist.playlist_id,
        playlist_position=0
    )
    s2 = Song(
        song_name="B",
        artist="Y",
        seconds=200,
        song_path="/music/b.mp3",
        playlist_id=playlist.playlist_id,
        playlist_position=1
    )
    session.add_all([s1, s2])
    await session.flush()

    # 2) StateFile initialisieren auf den zweiten Song
    statefile = StateFile(
        stateFile_id=1,
        webapp_assigned_device_id=1,
        device_room_id=1,
        cluster_id=1,
        web_server_address="localhost",
        web_server_port=8000,
        echo_mode_settings=False,
        echo_mode_end="00:00",
        echo_mode_timeout=0,
        timed_playback_settings=False,
        timed_playback_start="00:00",
        default_playlist_id=None,
        currently_running_playlist_id=playlist.playlist_id,
        currently_running_song_id=s2.song_id
    )
    session.add(statefile)
    await session.commit()

    # 3) Loop zurück zum ersten Song
    next_song = await get_next_song_in_playlist(session)
    assert next_song.song_name == "A"

    # 4) Setze currently_running_song_id auf None → keine Songs mehr
    await set_statefile_field(session, "currently_running_song_id", None)
    result = await get_next_song_in_playlist(session)
    assert result is None
