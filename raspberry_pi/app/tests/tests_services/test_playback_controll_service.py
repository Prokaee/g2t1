# app/tests/tests_services/test_playback_control_service.py
"""Unit tests for the PlaybackControlService state management logic."""

import pytest
from unittest.mock import AsyncMock, call, MagicMock # MagicMock hinzugefügt für komplexere Mocks
from typing import Optional, Dict, Any # Dict, Any hinzugefügt

from sqlalchemy.ext.asyncio import AsyncSession

from main.core_logic.playback_control_service import PlaybackControlService
from main.models import Song

pytestmark = pytest.mark.asyncio

# --- Angepasste Helper Mocks ---

def mock_get_statefile_values(mocker, field_values: Dict[str, Any]):
    """
    Mocks get_statefile_field to return predefined values.
    Also prepares a base mock for get_cluster_playlist_id that can be overridden.
    """
    async def _get_field(session, field_name):
        return field_values.get(field_name)
    
    mocker.patch("main.core_logic.playback_control_service.get_statefile_field", side_effect=_get_field)
    # Standard-Mock für get_cluster_playlist_id (kann in Tests überschrieben werden)
    mocker.patch("main.core_logic.playback_control_service.get_cluster_playlist_id", AsyncMock(return_value=None))


def mock_set_statefile_field(mocker):
    """Mocks set_statefile_field to simulate successful staging."""
    # Gibt einen AsyncMock zurück, damit wir Aufrufe darauf prüfen können
    return mocker.patch("main.core_logic.playback_control_service.set_statefile_field", AsyncMock(return_value=True))

def mock_get_next_song_in_playlist(mocker, return_song: Optional[Song]):
    """Mocks get_next_song_in_playlist."""
    return mocker.patch("main.core_logic.playback_control_service.get_next_song_in_playlist", AsyncMock(return_value=return_song))

# Mocks für Arduino-Kommunikation (als Fixtures, das ist gut so)
@pytest.fixture
def mock_inform_arduino_play(mocker):
    return mocker.patch("main.core_logic.playback_control_service._inform_arduino_play", AsyncMock())

@pytest.fixture
def mock_inform_arduino_stop(mocker):
    return mocker.patch("main.core_logic.playback_control_service._inform_arduino_stop", AsyncMock())

@pytest.fixture
def mock_inform_arduino_skip(mocker):
    return mocker.patch("main.core_logic.playback_control_service._inform_arduino_skip", AsyncMock())


# --- Tests für start_default_playlist ---

async def test_start_default_playlist_no_cluster_playlist1_id(db_session: AsyncSession, mocker, mock_inform_arduino_stop):
    """Test start_default_playlist when the cluster has no playlist1_id configured."""
    mock_get_statefile_values(mocker, {}) # Keine relevanten Werte im StateFile für diesen Test
    mock_set_field = mock_set_statefile_field(mocker)
    # Mocke get_cluster_playlist_id, um None für Playlist 1 zurückzugeben
    mocker.patch("main.core_logic.playback_control_service.get_cluster_playlist_id", AsyncMock(return_value=None))

    result = await PlaybackControlService.start_default_playlist(db_session)

    assert result is False
    # cluster_play sollte auf False gesetzt und Arduino informiert werden
    mock_set_field.assert_any_call(db_session, "cluster_play", False) # _start_specific_playlist macht das
    mock_inform_arduino_stop.assert_called_once()


async def test_start_default_playlist_success(db_session: AsyncSession, mocker, mock_inform_arduino_play):
    """Test start_default_playlist successfully starts the default playlist."""
    default_pid_from_cluster = 10
    song_to_play = Song(song_id=101, song_name="Default Start")

    mock_get_statefile_values(mocker, {}) # StateFile-Felder sind hier weniger relevant als der Cluster-Call
    mock_set_field = mock_set_statefile_field(mocker)
    
    # Mocke get_cluster_playlist_id, um die ID der Default-Playlist zurückzugeben
    async def _get_cluster_playlist(session, num):
        if num == 1: return default_pid_from_cluster
        return None
    mocker.patch("main.core_logic.playback_control_service.get_cluster_playlist_id", side_effect=_get_cluster_playlist)
    
    mock_get_next_song_in_playlist(mocker, song_to_play)

    result = await PlaybackControlService.start_default_playlist(db_session)

    assert result is True
    # Überprüfe die wichtigsten Aufrufe an set_statefile_field
    mock_set_field.assert_any_call(db_session, "currently_running_playlist_id", default_pid_from_cluster)
    mock_set_field.assert_any_call(db_session, "currently_running_song_id", None) # Vor dem get_next_song_in_playlist
    mock_set_field.assert_any_call(db_session, "cluster_play", True)
    # get_next_song_in_playlist mockt den internen set_statefile_field für currently_running_song_id
    mock_inform_arduino_play.assert_called_once_with(song_to_play.song_id)


async def test_start_default_playlist_is_empty(db_session: AsyncSession, mocker, mock_inform_arduino_stop):
    """Test start_default_playlist when the default playlist is empty."""
    default_pid_from_cluster = 11
    mock_get_statefile_values(mocker, {})
    mock_set_field = mock_set_statefile_field(mocker)
    mocker.patch("main.core_logic.playback_control_service.get_cluster_playlist_id", AsyncMock(return_value=default_pid_from_cluster))
    mock_get_next_song_in_playlist(mocker, None) # Playlist ist leer

    result = await PlaybackControlService.start_default_playlist(db_session)

    assert result is False
    mock_set_field.assert_any_call(db_session, "cluster_play", False)
    mock_set_field.assert_any_call(db_session, "currently_running_song_id", None)
    mock_inform_arduino_stop.assert_called_once()

# --- Tests für start_alternative_playlist (analog zu default) ---

async def test_start_alternative_playlist_success(db_session: AsyncSession, mocker, mock_inform_arduino_play):
    """Test start_alternative_playlist successfully starts the alternative playlist."""
    alt_pid_from_cluster = 20
    song_to_play = Song(song_id=201, song_name="Alternative Start")

    mock_get_statefile_values(mocker, {})
    mock_set_field = mock_set_statefile_field(mocker)
    async def _get_cluster_playlist(session, num):
        if num == 2: return alt_pid_from_cluster
        return None
    mocker.patch("main.core_logic.playback_control_service.get_cluster_playlist_id", side_effect=_get_cluster_playlist)
    mock_get_next_song_in_playlist(mocker, song_to_play)

    result = await PlaybackControlService.start_alternative_playlist(db_session)

    assert result is True
    mock_set_field.assert_any_call(db_session, "currently_running_playlist_id", alt_pid_from_cluster)
    mock_set_field.assert_any_call(db_session, "cluster_play", True)
    mock_inform_arduino_play.assert_called_once_with(song_to_play.song_id)


# --- Tests für stop_playback (bleibt strukturell ähnlich) ---

async def test_stop_playback_success(db_session: AsyncSession, mocker, mock_inform_arduino_stop):
    """Test stop_playback successfully sets state and informs Arduino."""
    mock_set_field = mock_set_statefile_field(mocker)
    # Mocke get_statefile_field für den Fall, dass es intern von set_statefile_field
    # oder anderen Teilen aufgerufen wird, um Fehler zu vermeiden (obwohl nicht direkt hier relevant)
    mock_get_statefile_values(mocker, {})


    result = await PlaybackControlService.stop_playback(db_session)

    assert result is True
    mock_set_field.assert_called_once_with(db_session, "cluster_play", False)
    mock_inform_arduino_stop.assert_called_once()


# --- Tests für skip_song (Logik bleibt ähnlich, aber `default_playlist_id` ist weg) ---

async def test_skip_song_no_current_playlist(db_session: AsyncSession, mocker, mock_inform_arduino_stop):
    """Test skip_song when no currently_running_playlist_id is set."""
    mock_get_statefile_values(mocker, {"currently_running_playlist_id": None})
    mock_set_field = mock_set_statefile_field(mocker)
    # get_next_song_in_playlist sollte nicht aufgerufen werden
    mocked_get_next_song_func = mock_get_next_song_in_playlist(mocker, None)


    result = await PlaybackControlService.skip_song(db_session)

    assert result is False
    mock_set_field.assert_called_once_with(db_session, "cluster_play", False)
    mock_inform_arduino_stop.assert_called_once()
    mocked_get_next_song_func.assert_not_called()


async def test_skip_song_success(db_session: AsyncSession, mocker, mock_inform_arduino_skip):
    """Test skip_song successfully finds and sets the next song."""
    current_pid_val = 30
    next_song = Song(song_id=302, song_name="Skipped To Song")

    mock_get_statefile_values(mocker, {"currently_running_playlist_id": current_pid_val})
    mock_set_field = mock_set_statefile_field(mocker)
    mock_get_next_song_in_playlist(mocker, next_song)

    result = await PlaybackControlService.skip_song(db_session)

    assert result is True
    mock_set_field.assert_any_call(db_session, "cluster_play", True)
    mock_inform_arduino_skip.assert_called_once_with(next_song.song_id)

