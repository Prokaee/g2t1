# app/tests/tests_services/test_playback_control_service.py
"""Unit tests for the PlaybackControlService state management logic."""

import pytest
from typing import Optional
from unittest.mock import AsyncMock, call # Import 'call' for checking call arguments

from sqlalchemy.ext.asyncio import AsyncSession # For type hinting

from main.core_logic.playback_control_service import PlaybackControlService
from main.models import Song # For creating mock Song objects

pytestmark = pytest.mark.asyncio

# --- Helper Mocks (similar to what we had for test_playlist_service) ---

def mock_state_field_getter(mocker, field_values: dict):
    """Mocks get_statefile_field to return values from field_values dict."""
    async def _get_field(session, field_name):
        # Loggen, welches Feld angefragt wird, kann beim Debuggen helfen
        # print(f"DEBUG_MOCK: get_statefile_field called for '{field_name}', returning {field_values.get(field_name)}")
        return field_values.get(field_name)
    
    # Patch im Namespace des PlaybackControlService-Moduls
    return mocker.patch("main.core_logic.playback_control_service.get_statefile_field", side_effect=_get_field)

def mock_state_field_setter(mocker):
    """Mocks set_statefile_field to simulate successful staging."""
    return mocker.patch("main.core_logic.playback_control_service.set_statefile_field", AsyncMock(return_value=True))

def mock_get_next_song(mocker, return_song: Optional[Song]):
    """Mocks get_next_song_in_playlist."""
    return mocker.patch("main.core_logic.playback_control_service.get_next_song_in_playlist", AsyncMock(return_value=return_song))

# Mocks für die Arduino-Kommunikations-Platzhalter
@pytest.fixture
def mock_inform_arduino_play(mocker):
    return mocker.patch("main.core_logic.playback_control_service._inform_arduino_play", AsyncMock())

@pytest.fixture
def mock_inform_arduino_stop(mocker):
    return mocker.patch("main.core_logic.playback_control_service._inform_arduino_stop", AsyncMock())

@pytest.fixture
def mock_inform_arduino_skip(mocker):
    return mocker.patch("main.core_logic.playback_control_service._inform_arduino_skip", AsyncMock())


# --- Tests für start_playback ---

async def test_start_playback_no_playlists(db_session: AsyncSession, mocker, mock_inform_arduino_stop):
    """Test start_playback when no current and no default playlist is set."""
    mock_get_field = mock_state_field_getter(mocker, {
        "currently_running_playlist_id": None,
        "default_playlist_id": None
    })
    mock_set_field = mock_state_field_setter(mocker)

    result = await PlaybackControlService.start_playback(db_session)

    assert result is False
    mock_set_field.assert_called_once_with(db_session, "cluster_play", False)
    mock_inform_arduino_stop.assert_called_once()


async def test_start_playback_uses_default_playlist(db_session: AsyncSession, mocker, mock_inform_arduino_play):
    """Test start_playback successfully starts with the default playlist."""
    default_pid = 10
    song_to_play = Song(song_id=101, song_name="Default Start")
    
    mock_get_field = mock_state_field_getter(mocker, {
        "currently_running_playlist_id": None,
        "default_playlist_id": default_pid
    })
    mock_set_field = mock_state_field_setter(mocker)
    mock_get_next_song(mocker, song_to_play)

    result = await PlaybackControlService.start_playback(db_session)

    assert result is True
    expected_set_calls_for_start = [
        call(db_session, "currently_running_playlist_id", default_pid),
        call(db_session, "currently_running_song_id", None), # Set before calling get_next_song
        call(db_session, "cluster_play", True)
        # Note: get_next_song_in_playlist also calls set_statefile_field internally
    ]
    # Check if all expected calls were made, regardless of other internal calls by get_next_song
    for expected_call in expected_set_calls_for_start:
         mock_set_field.assert_any_call(*expected_call.args, **expected_call.kwargs)
    
    mock_inform_arduino_play.assert_called_once_with(song_to_play.song_id)


async def test_start_playback_current_playlist_empty(db_session: AsyncSession, mocker, mock_inform_arduino_stop):
    """Test start_playback when the current playlist is set but is empty (no next song)."""
    mock_get_field = mock_state_field_getter(mocker, {"currently_running_playlist_id": 20})
    mock_set_field = mock_state_field_setter(mocker)
    mock_get_next_song(mocker, None) # Simulate empty playlist

    result = await PlaybackControlService.start_playback(db_session)

    assert result is False
    # Expect cluster_play to be set to False, and current_song_id to None
    mock_set_field.assert_any_call(db_session, "cluster_play", False)
    mock_set_field.assert_any_call(db_session, "currently_running_song_id", None)
    mock_inform_arduino_stop.assert_called_once()


async def test_start_playback_with_current_playlist(db_session: AsyncSession, mocker, mock_inform_arduino_play):
    """Test start_playback when a current playlist and song are available."""
    current_pid = 20
    song_to_play = Song(song_id=201, song_name="Current Playlist Song")

    mock_get_field = mock_state_field_getter(mocker, {"currently_running_playlist_id": current_pid})
    mock_set_field = mock_state_field_setter(mocker)
    mock_get_next_song(mocker, song_to_play)

    result = await PlaybackControlService.start_playback(db_session)

    assert result is True
    mock_set_field.assert_any_call(db_session, "cluster_play", True)
    mock_inform_arduino_play.assert_called_once_with(song_to_play.song_id)

# --- Tests für stop_playback ---

async def test_stop_playback_success(db_session: AsyncSession, mocker, mock_inform_arduino_stop):
    """Test stop_playback successfully sets state and informs Arduino."""
    mock_set_field = mock_state_field_setter(mocker)

    result = await PlaybackControlService.stop_playback(db_session)

    assert result is True
    mock_set_field.assert_called_once_with(db_session, "cluster_play", False)
    mock_inform_arduino_stop.assert_called_once()


async def test_skip_song_success(db_session: AsyncSession, mocker, mock_inform_arduino_skip):
    """Test skip_song successfully finds and sets the next song."""
    current_pid = 30
    next_song = Song(song_id=302, song_name="Skipped To Song")

    mock_get_field = mock_state_field_getter(mocker, {"currently_running_playlist_id": current_pid})
    mock_set_field = mock_state_field_setter(mocker)
    mock_get_next_song(mocker, next_song)

    result = await PlaybackControlService.skip_song(db_session)

    assert result is True
    # get_next_song_in_playlist (mocked) should have been called
    # set_statefile_field for cluster_play=True should have been called
    mock_set_field.assert_any_call(db_session, "cluster_play", True)
    mock_inform_arduino_skip.assert_called_once_with(next_song.song_id)


async def test_skip_song_playlist_empty(db_session: AsyncSession, mocker, mock_inform_arduino_stop):
    """Test skip_song when the current playlist is empty (no next song)."""
    current_pid = 31
    mock_get_field = mock_state_field_getter(mocker, {"currently_running_playlist_id": current_pid})
    mock_set_field = mock_state_field_setter(mocker)
    mock_get_next_song(mocker, None) # Simulate empty playlist

    result = await PlaybackControlService.skip_song(db_session)

    assert result is False
    expected_set_calls = [
        call(db_session, "cluster_play", False),
        call(db_session, "currently_running_song_id", None)
    ]
    for expected_call in expected_set_calls:
         mock_set_field.assert_any_call(*expected_call.args, **expected_call.kwargs)
    mock_inform_arduino_stop.assert_called_once()