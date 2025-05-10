# app/tests/tests_services/test_playback_control_service.py
"""Unit tests for the PlaybackControlService state management logic."""

import pytest
from unittest.mock import AsyncMock, call, MagicMock
from typing import Optional, Dict, Any

from sqlalchemy.ext.asyncio import AsyncSession

from main.core_logic.playback_control_service import PlaybackControlService
from main.models import Song

pytestmark = pytest.mark.asyncio

# --- Helper Mocks (largely the same, removed get_cluster_playlist_id from mock_get_statefile_values) ---

def mock_get_statefile_values(mocker, field_values: Dict[str, Any]):
    """Mocks get_statefile_field to return predefined values."""
    async def _get_field(session, field_name):
        return field_values.get(field_name)
    
    mocker.patch("main.core_logic.playback_control_service.get_statefile_field", side_effect=_get_field)


def mock_set_statefile_field(mocker):
    """Mocks set_statefile_field to simulate successful staging."""
    return mocker.patch("main.core_logic.playback_control_service.set_statefile_field", AsyncMock(return_value=True))

def mock_get_next_song_in_playlist(mocker, return_song: Optional[Song]):
    """Mocks get_next_song_in_playlist."""
    return mocker.patch("main.core_logic.playback_control_service.get_next_song_in_playlist", AsyncMock(return_value=return_song))

# Mocks for Arduino-Kommunikation
@pytest.fixture
def mock_inform_arduino_play(mocker):
    return mocker.patch("main.core_logic.playback_control_service._inform_arduino_play", AsyncMock())

@pytest.fixture
def mock_inform_arduino_stop(mocker):
    return mocker.patch("main.core_logic.playback_control_service._inform_arduino_stop", AsyncMock())

@pytest.fixture
def mock_inform_arduino_skip(mocker):
    return mocker.patch("main.core_logic.playback_control_service._inform_arduino_skip", AsyncMock())


# --- Tests for start_playback ---

async def test_start_playback_no_current_or_default_playlist(db_session: AsyncSession, mocker, mock_inform_arduino_stop):
    """Test start_playback when no current_playlist_id and no default_playlist_id are set."""
    mock_get_statefile_values(mocker, {
        "currently_running_playlist_id": None,
        "default_playlist_id": None
    })
    mock_set_field = mock_set_statefile_field(mocker)

    result = await PlaybackControlService.start_playback(db_session)

    assert result is False
    mock_set_field.assert_called_once_with(db_session, "cluster_play", False)
    mock_inform_arduino_stop.assert_called_once()


async def test_start_playback_uses_default_playlist_success(db_session: AsyncSession, mocker, mock_inform_arduino_play):
    """Test start_playback successfully starts using the default_playlist_id."""
    default_pid = 10
    song_to_play = Song(song_id=101, song_name="Default Start")

    mock_get_statefile_values(mocker, {
        "currently_running_playlist_id": None,
        "default_playlist_id": default_pid
    })
    mock_set_field = mock_set_statefile_field(mocker)
    mock_get_next_song_in_playlist(mocker, song_to_play)

    result = await PlaybackControlService.start_playback(db_session)

    assert result is True
    expected_set_calls = [
        call(db_session, "currently_running_playlist_id", default_pid),
        call(db_session, "currently_running_song_id", None), # Set before get_next_song
        call(db_session, "cluster_play", True),
        # Note: get_next_song_in_playlist is assumed to update "currently_running_song_id"
        # with song_to_play.song_id if it's part of its contract.
        # If not, you'd expect another call here for it.
        # Based on the original service, get_next_song_in_playlist implies it updates this.
    ]
    # Use this if order matters and these are the *only* calls
    # mock_set_field.assert_has_calls(expected_set_calls, any_order=False)
    # More robustly, check for specific calls if other calls might occur:
    mock_set_field.assert_any_call(db_session, "currently_running_playlist_id", default_pid)
    mock_set_field.assert_any_call(db_session, "currently_running_song_id", None)
    mock_set_field.assert_any_call(db_session, "cluster_play", True)

    mock_inform_arduino_play.assert_called_once_with(song_to_play.song_id)


async def test_start_playback_uses_current_playlist_success(db_session: AsyncSession, mocker, mock_inform_arduino_play):
    """Test start_playback successfully starts using an existing currently_running_playlist_id."""
    current_pid = 15
    song_to_play = Song(song_id=102, song_name="Current Playlist Start")

    # default_playlist_id shouldn't be needed if currently_running_playlist_id is set
    mock_get_statefile_values(mocker, {
        "currently_running_playlist_id": current_pid,
        "default_playlist_id": 99 # Some other value, to ensure it's not used
    })
    mock_set_field = mock_set_statefile_field(mocker)
    mock_get_next_song_in_playlist(mocker, song_to_play)

    result = await PlaybackControlService.start_playback(db_session)

    assert result is True
    # Ensure default_playlist_id related calls are NOT made for currently_running_playlist_id
    # and currently_running_song_id if current_playlist_id was already set.
    # The service code does NOT reset currently_running_song_id if current_playlist_id is already set.
    # This might be a point of review for the service logic if a "resume" should clear the current song.
    # The current service logic:
    # if current_playlist_id is None:
    #    ...
    #    await set_statefile_field(session, "currently_running_song_id", None)
    # else (current_playlist_id is NOT None):
    #    (no setting of currently_running_song_id to None here)

    # So, we only expect cluster_play to be set to True in this specific path before arduino play.
    mock_set_field.assert_any_call(db_session, "cluster_play", True)
    
    # Verify that it did NOT try to set a new currently_running_playlist_id
    # or reset currently_running_song_id to None in this path.
    # This is tricky because mock_set_field is an AsyncMock.
    # We can check which calls were made:
    calls_to_set_field = mock_set_field.mock_calls
    assert call(db_session, "currently_running_playlist_id", current_pid) not in calls_to_set_field
    assert call(db_session, "currently_running_song_id", None) not in calls_to_set_field


    mock_inform_arduino_play.assert_called_once_with(song_to_play.song_id)


async def test_start_playback_playlist_is_empty(db_session: AsyncSession, mocker, mock_inform_arduino_stop):
    """Test start_playback when the determined playlist (default or current) is empty."""
    default_pid = 11
    mock_get_statefile_values(mocker, {
        "currently_running_playlist_id": None, # Force use of default
        "default_playlist_id": default_pid
    })
    mock_set_field = mock_set_statefile_field(mocker)
    mock_get_next_song_in_playlist(mocker, None) # Playlist is empty

    result = await PlaybackControlService.start_playback(db_session)

    assert result is False
    mock_set_field.assert_any_call(db_session, "cluster_play", False)
    mock_set_field.assert_any_call(db_session, "currently_running_song_id", None) # Service sets this when playlist is empty
    mock_inform_arduino_stop.assert_called_once()


# --- Tests für stop_playback (should remain the same as your version) ---

async def test_stop_playback_success(db_session: AsyncSession, mocker, mock_inform_arduino_stop):
    """Test stop_playback successfully sets state and informs Arduino."""
    mock_set_field = mock_set_statefile_field(mocker)
    # This mock isn't strictly necessary for stop_playback but good for safety
    mock_get_statefile_values(mocker, {})

    result = await PlaybackControlService.stop_playback(db_session)

    assert result is True
    mock_set_field.assert_called_once_with(db_session, "cluster_play", False)
    mock_inform_arduino_stop.assert_called_once()



async def test_skip_song_no_current_playlist(db_session: AsyncSession, mocker, mock_inform_arduino_stop):
    """Test skip_song when no currently_running_playlist_id is set."""
    mock_get_statefile_values(mocker, {"currently_running_playlist_id": None})
    mock_set_field = mock_set_statefile_field(mocker)
    mocked_get_next_song_func = mock_get_next_song_in_playlist(mocker, None)

    result = await PlaybackControlService.skip_song(db_session)

    assert result is False
    # Service sets cluster_play to False when no current_playlist_id
    mock_set_field.assert_called_once_with(db_session, "cluster_play", False)
    mock_inform_arduino_stop.assert_called_once()
    mocked_get_next_song_func.assert_not_called()


async def test_skip_song_success(db_session: AsyncSession, mocker, mock_inform_arduino_skip):
    """Test skip_song successfully finds and sets the next song."""
    current_pid_val = 30
    next_song = Song(song_id=302, song_name="Skipped To Song")

    # For skip_song, it assumes playback might be ongoing or should start.
    # The service code sets cluster_play=True if a next song is found.
    mock_get_statefile_values(mocker, {
        "currently_running_playlist_id": current_pid_val,
        # "cluster_play": False # If you want to test skip implies start
    })
    mock_set_field = mock_set_statefile_field(mocker)
    mock_get_next_song_in_playlist(mocker, next_song)

    result = await PlaybackControlService.skip_song(db_session)

    assert result is True
    # Service sets cluster_play to True if a next song is found.
    mock_set_field.assert_any_call(db_session, "cluster_play", True)
    mock_inform_arduino_skip.assert_called_once_with(next_song.song_id)

async def test_skip_song_playlist_empty_after_current(db_session: AsyncSession, mocker, mock_inform_arduino_stop):
    """Test skip_song when the current playlist becomes empty after the current song."""
    current_pid_val = 31
    mock_get_statefile_values(mocker, {"currently_running_playlist_id": current_pid_val})
    mock_set_field = mock_set_statefile_field(mocker)
    mock_get_next_song_in_playlist(mocker, None) # No next song

    result = await PlaybackControlService.skip_song(db_session)

    assert result is False
    mock_set_field.assert_any_call(db_session, "cluster_play", False)
    mock_set_field.assert_any_call(db_session, "currently_running_song_id", None)
    mock_inform_arduino_stop.assert_called_once()