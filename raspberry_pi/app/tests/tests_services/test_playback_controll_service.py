# app/tests/tests_services/test_playback_control_service.py
"""Unit tests for the PlaybackControlService state management logic."""

import pytest
from unittest.mock import AsyncMock, call, MagicMock, patch # patch hinzugefügt
from typing import Optional, Dict, Any

from sqlalchemy.ext.asyncio import AsyncSession

# Passe den Import an, falls der Service jetzt anders heißt oder woanders liegt
from main.core_logic.playback_control_service import PlaybackControlService
from main.models import Song, Cluster # Cluster importieren

pytestmark = pytest.mark.asyncio

# --- Helper Mocks ---

@pytest.fixture
def mock_get_statefile_field(mocker):
    """Mocks get_statefile_field. Kann im Test spezifischer konfiguriert werden (z.B. mit side_effect)."""
    return mocker.patch("main.core_logic.playback_control_service.get_statefile_field", AsyncMock())

@pytest.fixture
def mock_set_statefile_field(mocker):
    """Mocks set_statefile_field."""
    return mocker.patch("main.core_logic.playback_control_service.set_statefile_field", AsyncMock(return_value=True))

@pytest.fixture
def mock_get_next_song_in_playlist(mocker):
    """Mocks get_next_song_in_playlist."""
    return mocker.patch("main.core_logic.playback_control_service.get_next_song_in_playlist", AsyncMock())

@pytest.fixture
def mock_cluster_manager_get_by_id(mocker):
    """Mocks ClusterManager().get_by_id."""
    # Da du ClusterManager().get_by_id aufrufst, müssen wir die Instanz und dann die Methode mocken.
    # Einfacher ist es, wenn ClusterManager.get_by_id eine @staticmethod wäre.
    # Annahme hier: Wir mocken die Methode auf der Klasse, und die Instanzerstellung im Service ist okay.
    # Wenn ClusterManager im Service als Klassenvariable `cluster_manager = ClusterManager()` instanziiert wird:
    # return mocker.patch("main.core_logic.playback_control_service.PlaybackControlService.cluster_manager.get_by_id", AsyncMock())
    # Wenn es bei jedem Aufruf neu instanziiert wird `ClusterManager().get_by_id`:
    mock_cluster_manager_instance = AsyncMock()
    mocker.patch("main.core_logic.playback_control_service.ClusterManager", return_value=mock_cluster_manager_instance)
    return mock_cluster_manager_instance.get_by_id


# --- Arduino Hook Fixtures (unverändert) ---
@pytest.fixture
def mock_inform_arduino_play(mocker):
    return mocker.patch("main.core_logic.playback_control_service._inform_arduino_play", AsyncMock())

@pytest.fixture
def mock_inform_arduino_stop(mocker):
    return mocker.patch("main.core_logic.playback_control_service._inform_arduino_stop", AsyncMock())

@pytest.fixture
def mock_inform_arduino_skip(mocker):
    return mocker.patch("main.core_logic.playback_control_service._inform_arduino_skip", AsyncMock())


# --- Tests für start_default_playback ---

async def test_start_default_playback_no_cluster_id_in_statefile(
    db_session: AsyncSession, mocker,
    mock_get_statefile_field, mock_set_statefile_field, mock_inform_arduino_stop
):
    """Test start_default_playback when no cluster_id is found in StateFile."""
    mock_get_statefile_field.return_value = None # Simuliert, dass "cluster_id" nicht gefunden wird

    result = await PlaybackControlService.start_default_playback(db_session)

    assert result is False
    mock_get_statefile_field.assert_called_once_with(db_session, "cluster_id")
    mock_set_statefile_field.assert_called_once_with(db_session, "cluster_play", False)
    mock_inform_arduino_stop.assert_called_once()


async def test_start_default_playback_cluster_not_found(
    db_session: AsyncSession, mocker,
    mock_get_statefile_field, mock_cluster_manager_get_by_id,
    mock_set_statefile_field, mock_inform_arduino_stop
):
    """Test start_default_playback when cluster_id exists but Cluster object is not found."""
    mock_get_statefile_field.return_value = 99 # Eine existierende cluster_id
    mock_cluster_manager_get_by_id.return_value = None # ClusterManager findet keinen Cluster

    result = await PlaybackControlService.start_default_playback(db_session)

    assert result is False
    mock_get_statefile_field.assert_called_once_with(db_session, "cluster_id")
    mock_cluster_manager_get_by_id.assert_called_once_with(db_session, 99)
    mock_set_statefile_field.assert_called_once_with(db_session, "cluster_play", False)
    mock_inform_arduino_stop.assert_called_once()


async def test_start_default_playback_no_playlist1_id_in_cluster(
    db_session: AsyncSession, mocker,
    mock_get_statefile_field, mock_cluster_manager_get_by_id,
    mock_set_statefile_field, mock_inform_arduino_stop
):
    """Test start_default_playback when Cluster exists but has no playlist1_id."""
    cluster_id_val = 10
    mock_cluster_obj = Cluster(id=cluster_id_val, name="TestCluster", playlist1_id=None, playlist2_id=202) # playlist1_id ist None

    mock_get_statefile_field.return_value = cluster_id_val
    mock_cluster_manager_get_by_id.return_value = mock_cluster_obj

    result = await PlaybackControlService.start_default_playback(db_session)

    assert result is False
    mock_set_statefile_field.assert_called_once_with(db_session, "cluster_play", False)
    mock_inform_arduino_stop.assert_called_once()


async def test_start_default_playback_success(
    db_session: AsyncSession, mocker,
    mock_get_statefile_field, mock_cluster_manager_get_by_id, mock_set_statefile_field,
    mock_get_next_song_in_playlist, mock_inform_arduino_play
):
    """Test start_default_playback successfully starts the default playlist."""
    cluster_id_val = 10
    default_pid_from_cluster = 101
    song_to_play = Song(song_id=1, song_name="Default Start Song")
    mock_cluster_obj = Cluster(id=cluster_id_val, name="TestCluster", playlist1_id=default_pid_from_cluster)

    mock_get_statefile_field.return_value = cluster_id_val
    mock_cluster_manager_get_by_id.return_value = mock_cluster_obj
    mock_get_next_song_in_playlist.return_value = song_to_play

    result = await PlaybackControlService.start_default_playback(db_session)

    assert result is True
    mock_set_statefile_field.assert_any_call(db_session, "currently_running_playlist_id", default_pid_from_cluster)
    mock_set_statefile_field.assert_any_call(db_session, "currently_running_song_id", None)
    mock_set_statefile_field.assert_any_call(db_session, "cluster_play", True)
    mock_get_next_song_in_playlist.assert_called_once_with(db_session)
    mock_inform_arduino_play.assert_called_once_with(song_to_play.song_id)


async def test_start_default_playback_playlist_is_empty(
    db_session: AsyncSession, mocker,
    mock_get_statefile_field, mock_cluster_manager_get_by_id, mock_set_statefile_field,
    mock_get_next_song_in_playlist, mock_inform_arduino_stop
):
    """Test start_default_playback when the default playlist is empty."""
    cluster_id_val = 10
    default_pid_from_cluster = 101
    mock_cluster_obj = Cluster(id=cluster_id_val, name="TestCluster", playlist1_id=default_pid_from_cluster)

    mock_get_statefile_field.return_value = cluster_id_val
    mock_cluster_manager_get_by_id.return_value = mock_cluster_obj
    mock_get_next_song_in_playlist.return_value = None # Playlist ist leer

    result = await PlaybackControlService.start_default_playback(db_session)

    assert result is False
    mock_set_statefile_field.assert_any_call(db_session, "currently_running_playlist_id", default_pid_from_cluster)
    mock_set_statefile_field.assert_any_call(db_session, "currently_running_song_id", None)
    mock_set_statefile_field.assert_any_call(db_session, "cluster_play", False) # Wird auf False gesetzt
    mock_inform_arduino_stop.assert_called_once()


# --- Tests für start_alternative_playback (analog zu default) ---

async def test_start_alternative_playback_no_playlist2_id_in_cluster(
    db_session: AsyncSession, mocker,
    mock_get_statefile_field, mock_cluster_manager_get_by_id,
    mock_set_statefile_field, mock_inform_arduino_stop
):
    """Test start_alternative_playback when Cluster exists but has no playlist2_id."""
    cluster_id_val = 10
    # playlist2_id ist None oder nicht vorhanden (je nach Modelldefinition)
    mock_cluster_obj = Cluster(id=cluster_id_val, name="TestCluster", playlist1_id=101, playlist2_id=None)

    mock_get_statefile_field.return_value = cluster_id_val
    mock_cluster_manager_get_by_id.return_value = mock_cluster_obj

    result = await PlaybackControlService.start_alternative_playback(db_session)

    assert result is False
    mock_set_statefile_field.assert_called_once_with(db_session, "cluster_play", False)
    mock_inform_arduino_stop.assert_called_once()


async def test_start_alternative_playback_success(
    db_session: AsyncSession, mocker,
    mock_get_statefile_field, mock_cluster_manager_get_by_id, mock_set_statefile_field,
    mock_get_next_song_in_playlist, mock_inform_arduino_play
):
    """Test start_alternative_playback successfully starts the alternative playlist."""
    cluster_id_val = 10
    alt_pid_from_cluster = 202
    song_to_play = Song(song_id=2, song_name="Alternative Start Song")
    mock_cluster_obj = Cluster(id=cluster_id_val, name="TestCluster", playlist1_id=101, playlist2_id=alt_pid_from_cluster)

    mock_get_statefile_field.return_value = cluster_id_val
    mock_cluster_manager_get_by_id.return_value = mock_cluster_obj
    mock_get_next_song_in_playlist.return_value = song_to_play

    result = await PlaybackControlService.start_alternative_playback(db_session)

    assert result is True
    mock_set_statefile_field.assert_any_call(db_session, "currently_running_playlist_id", alt_pid_from_cluster)
    mock_set_statefile_field.assert_any_call(db_session, "currently_running_song_id", None)
    mock_set_statefile_field.assert_any_call(db_session, "cluster_play", True)
    mock_inform_arduino_play.assert_called_once_with(song_to_play.song_id)


# --- Tests für stop_playback (bleibt strukturell ähnlich) ---

async def test_stop_playback_success(
    db_session: AsyncSession, mocker,
    mock_set_statefile_field, mock_inform_arduino_stop
):
    """Test stop_playback successfully sets state and informs Arduino."""
    # get_statefile_field wird hier nicht direkt von stop_playback aufgerufen
    result = await PlaybackControlService.stop_playback(db_session)

    assert result is True
    mock_set_statefile_field.assert_called_once_with(db_session, "cluster_play", False)
    mock_inform_arduino_stop.assert_called_once()


# --- Tests für skip_song (Logik bleibt ähnlich) ---

async def test_skip_song_no_current_playlist(
    db_session: AsyncSession, mocker,
    mock_get_statefile_field, mock_set_statefile_field,
    mock_get_next_song_in_playlist, mock_inform_arduino_stop
):
    """Test skip_song when no currently_running_playlist_id is set."""
    mock_get_statefile_field.return_value = None # currently_running_playlist_id ist None

    result = await PlaybackControlService.skip_song(db_session)

    assert result is False
    # In diesem Fall wird get_statefile_field einmal für "currently_running_playlist_id" aufgerufen
    mock_get_statefile_field.assert_called_once_with(db_session, "currently_running_playlist_id")
    mock_set_statefile_field.assert_called_once_with(db_session, "cluster_play", False)
    mock_inform_arduino_stop.assert_called_once()
    mock_get_next_song_in_playlist.assert_not_called()


async def test_skip_song_success(
    db_session: AsyncSession, mocker,
    mock_get_statefile_field, mock_set_statefile_field,
    mock_get_next_song_in_playlist, mock_inform_arduino_skip
):
    """Test skip_song successfully finds and sets the next song."""
    current_pid_val = 30
    next_song = Song(song_id=302, song_name="Skipped To Song")

    mock_get_statefile_field.return_value = current_pid_val # currently_running_playlist_id
    mock_get_next_song_in_playlist.return_value = next_song

    result = await PlaybackControlService.skip_song(db_session)

    assert result is True
    mock_get_statefile_field.assert_called_once_with(db_session, "currently_running_playlist_id")
    mock_set_statefile_field.assert_any_call(db_session, "cluster_play", True) # Wird auf True gesetzt
    mock_inform_arduino_skip.assert_called_once_with(next_song.song_id)


async def test_skip_song_playlist_empty_after_current(
    db_session: AsyncSession, mocker,
    mock_get_statefile_field, mock_set_statefile_field,
    mock_get_next_song_in_playlist, mock_inform_arduino_stop
):
    """Test skip_song when the current playlist becomes empty after the current song."""
    current_pid_val = 31

    mock_get_statefile_field.return_value = current_pid_val # currently_running_playlist_id
    mock_get_next_song_in_playlist.return_value = None # Kein nächster Song

    result = await PlaybackControlService.skip_song(db_session)

    assert result is False
    mock_get_statefile_field.assert_called_once_with(db_session, "currently_running_playlist_id")
    mock_set_statefile_field.assert_any_call(db_session, "cluster_play", False)
    mock_set_statefile_field.assert_any_call(db_session, "currently_running_song_id", None)
    mock_inform_arduino_stop.assert_called_once()