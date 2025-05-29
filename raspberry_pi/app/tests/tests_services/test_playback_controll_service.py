# app/tests/tests_services/test_playback_control_service.py
import pytest
from unittest.mock import AsyncMock, call, MagicMock, patch
from typing import Optional

from sqlalchemy.ext.asyncio import AsyncSession

# Corrected import path for PlaybackControlService based on typical project structure
# and the logger setup `setup_logger(__name__)` in the service file.
from main.services.playback_control_service import PlaybackControlService
from main.models import Song, Cluster, Playlist # Assuming Playlist model is used/needed by mocks
from main.communication.backend.schemas import PlaybackResponseDTO

pytestmark = pytest.mark.asyncio

# Fixtures for mocking ClusterManager methods
@pytest.fixture
def mock_cluster_manager_get_from_statefile(mocker):
    return mocker.patch("main.services.playback_control_service.ClusterManager.get_cluster_from_statefile", AsyncMock())

@pytest.fixture
def mock_cluster_manager_activate_playlist(mocker):
    # This mock will be used for ClusterManager.activate_playlist_with_song
    return mocker.patch("main.services.playback_control_service.ClusterManager.activate_playlist_with_song", AsyncMock(return_value=None))

@pytest.fixture
def mock_cluster_manager_deactivate_playback(mocker):
    return mocker.patch("main.services.playback_control_service.ClusterManager.deactivate_playback", AsyncMock(return_value=None))

@pytest.fixture
def mock_cluster_manager_pause_playback(mocker):
    return mocker.patch("main.services.playback_control_service.ClusterManager.pause_playback", AsyncMock(return_value=None))

@pytest.fixture
def mock_cluster_manager_set_next_song(mocker):
    return mocker.patch("main.services.playback_control_service.ClusterManager.set_next_song_in_playlist", AsyncMock())

# Fixture for mocking PlaylistManager method
@pytest.fixture
def mock_playlist_manager_get_first_song(mocker):
    return mocker.patch("main.services.playback_control_service.PlaylistManager.get_first_song_in_playlist", AsyncMock())

# Fixtures for mocking Arduino communication helper functions
@pytest.fixture
def mock_inform_arduino_play(mocker):
    return mocker.patch("main.services.playback_control_service._inform_arduino_play", AsyncMock())

@pytest.fixture
def mock_inform_arduino_stop(mocker):
    return mocker.patch("main.services.playback_control_service._inform_arduino_stop", AsyncMock())

@pytest.fixture
def mock_inform_arduino_skip(mocker):
    return mocker.patch("main.services.playback_control_service._inform_arduino_skip", AsyncMock())

# Fixture for mocking the music player
@pytest.fixture
def mock_player(mocker):
    player_mock = AsyncMock()
    player_mock.start_or_resume = AsyncMock()
    player_mock.pause = AsyncMock()
    player_mock.stop = AsyncMock()
    return mocker.patch("main.services.playback_control_service.player", player_mock)

# Fixture for mocking session.commit
@pytest.fixture
def mock_session_commit(mocker, db_session: AsyncSession):
    return mocker.patch.object(db_session, 'commit', AsyncMock())


# Helper function to create a mock cluster
def create_mock_cluster(
    id_val=1, name="TestCluster", playlist1_id=None, playlist2_id=None,
    is_playing=False, current_song_id=None, current_playlist_id=None
) -> Cluster:
    return Cluster(
        id=id_val, name=name,
        playlist1_id=playlist1_id, playlist2_id=playlist2_id,
        is_playing=is_playing, current_song_id=current_song_id,
        current_playlist_id=current_playlist_id
    )

# --- Tests for start_arduino ---
async def test_start_arduino_already_playing(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_inform_arduino_play,
    mock_player,
    mock_session_commit
):
    mock_cluster = create_mock_cluster(is_playing=True, current_song_id=1, current_playlist_id=10)
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster

    result = await PlaybackControlService.start_arduino(db_session)

    assert result is True
    mock_inform_arduino_play.assert_called_once()
    mock_session_commit.assert_called_once()
    mock_player.start_or_resume.assert_called_once()

async def test_start_arduino_no_current_playlist_starts_default(
    db_session: AsyncSession,
    mocker, # For mocking PlaybackControlService.start_default_playback
    mock_cluster_manager_get_from_statefile,
    mock_inform_arduino_play,
    # mock_player and mock_session_commit will be called by start_default_playback
):
    mock_cluster = create_mock_cluster(is_playing=False, current_playlist_id=None)
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster

    mock_start_default = mocker.patch(
        "main.services.playback_control_service.PlaybackControlService.start_default_playback",
        AsyncMock(return_value=True) # Assuming success
    )

    result = await PlaybackControlService.start_arduino(db_session)

    assert result is True
    mock_start_default.assert_called_once_with(db_session)
    mock_inform_arduino_play.assert_called_once()


async def test_start_arduino_reactivate_playlist_with_song(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_cluster_manager_activate_playlist,
    mock_inform_arduino_play,
    mock_player,
    mock_session_commit
):
    current_pid = 10
    current_sid = 1
    mock_cluster = create_mock_cluster(
        is_playing=False, current_playlist_id=current_pid, current_song_id=current_sid
    )
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster

    # Simulate activate_playlist_with_song keeping current_song_id
    async def activate_effect(session, cluster, playlist_id, song_id):
        cluster.current_playlist_id = playlist_id
        cluster.current_song_id = song_id
        cluster.is_playing = True # activate_playlist_with_song should set this
    mock_cluster_manager_activate_playlist.side_effect = activate_effect

    result = await PlaybackControlService.start_arduino(db_session)

    assert result is True
    mock_cluster_manager_activate_playlist.assert_called_once_with(
        db_session, mock_cluster, playlist_id=current_pid, song_id=current_sid
    )
    mock_inform_arduino_play.assert_called_once()
    mock_session_commit.assert_called_once()
    mock_player.start_or_resume.assert_called_once()

async def test_start_arduino_reactivate_playlist_no_song_after_activation(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_cluster_manager_activate_playlist,
    mock_inform_arduino_play,
    mock_player,
    mock_session_commit
):
    current_pid = 10
    mock_cluster = create_mock_cluster(
        is_playing=False, current_playlist_id=current_pid, current_song_id=None # Start with no song
    )
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster

    # Simulate activate_playlist_with_song resulting in no current_song_id
    async def activate_effect(session, cluster, playlist_id, song_id):
        cluster.current_playlist_id = playlist_id
        cluster.current_song_id = None # e.g., playlist empty
        cluster.is_playing = False
    mock_cluster_manager_activate_playlist.side_effect = activate_effect

    result = await PlaybackControlService.start_arduino(db_session)

    assert result is True
    mock_cluster_manager_activate_playlist.assert_called_once_with(
        db_session, mock_cluster, playlist_id=current_pid, song_id=None
    )
    mock_inform_arduino_play.assert_called_once()
    mock_session_commit.assert_not_called() # Because current_song_id is None
    mock_player.start_or_resume.assert_not_called() # Because current_song_id is None

# --- Tests for start_default_playback ---
async def test_start_default_playback_no_cluster_found(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_inform_arduino_play, # Not called
    mock_player # Not called
):
    mock_cluster_manager_get_from_statefile.return_value = None

    result = await PlaybackControlService.start_default_playback(db_session)

    assert result is False
    mock_cluster_manager_get_from_statefile.assert_called_once_with(db_session)
    mock_inform_arduino_play.assert_not_called()
    mock_player.start_or_resume.assert_not_called()
    mock_player.stop.assert_not_called()

async def test_start_default_playback_no_default_playlist_set(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_cluster_manager_deactivate_playback,
    mock_inform_arduino_stop,
    mock_player,
    mock_session_commit # Not called in this specific branch of start_default_playback
):
    mock_cluster = create_mock_cluster(playlist1_id=None) # No default playlist
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster

    result = await PlaybackControlService.start_default_playback(db_session)

    assert result is True # Code returns True after deactivating
    mock_cluster_manager_deactivate_playback.assert_called_once_with(db_session, mock_cluster)
    mock_inform_arduino_stop.assert_called_once()
    mock_player.stop.assert_called_once()
    mock_session_commit.assert_not_called()


async def test_start_default_playback_success_should_switch(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_playlist_manager_get_first_song,
    mock_cluster_manager_activate_playlist,
    mock_inform_arduino_play,
    mock_player,
    mock_session_commit
):
    default_pid = 101
    first_song_id = 1
    # Cluster is playing a different playlist
    mock_cluster = create_mock_cluster(
        playlist1_id=default_pid, playlist2_id=102,
        is_playing=True, current_song_id=5, current_playlist_id=102
    )

    async def mock_activate_effect(session, cluster, playlist_id, song_id):
        cluster.current_playlist_id = playlist_id
        cluster.current_song_id = song_id
        cluster.is_playing = song_id is not None
    mock_cluster_manager_activate_playlist.side_effect = mock_activate_effect
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster
    mock_playlist_manager_get_first_song.return_value = first_song_id

    result = await PlaybackControlService.start_default_playback(db_session)

    assert result is True
    mock_playlist_manager_get_first_song.assert_called_once_with(db_session, default_pid)
    mock_cluster_manager_activate_playlist.assert_called_once_with(
        db_session, mock_cluster, playlist_id=default_pid, song_id=first_song_id
    )
    assert mock_cluster.current_song_id == first_song_id
    assert mock_cluster.is_playing is True
    mock_player.stop.assert_called_once() # because should_switch is true
    mock_inform_arduino_play.assert_called_once()
    mock_session_commit.assert_called_once()
    mock_player.start_or_resume.assert_called_once()

async def test_start_default_playback_success_should_resume(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_playlist_manager_get_first_song,
    mock_cluster_manager_activate_playlist,
    mock_inform_arduino_play,
    mock_player,
    mock_session_commit
):
    default_pid = 101
    current_sid = 5
    # Cluster is not playing, but current song and playlist are the default
    mock_cluster = create_mock_cluster(
        playlist1_id=default_pid,
        is_playing=False, current_song_id=current_sid, current_playlist_id=default_pid
    )
    async def mock_activate_effect(session, cluster, playlist_id, song_id):
        cluster.current_playlist_id = playlist_id
        cluster.current_song_id = song_id
        cluster.is_playing = song_id is not None
    mock_cluster_manager_activate_playlist.side_effect = mock_activate_effect
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster
    # get_first_song should not be called as should_switch is False

    result = await PlaybackControlService.start_default_playback(db_session)

    assert result is True
    mock_playlist_manager_get_first_song.assert_not_called()
    mock_cluster_manager_activate_playlist.assert_called_once_with(
        db_session, mock_cluster, playlist_id=default_pid, song_id=current_sid
    )
    assert mock_cluster.current_song_id == current_sid
    assert mock_cluster.is_playing is True
    mock_player.stop.assert_not_called() # because should_switch is false
    mock_inform_arduino_play.assert_called_once()
    mock_session_commit.assert_called_once()
    mock_player.start_or_resume.assert_called_once()

async def test_start_default_playback_playlist_is_empty(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_playlist_manager_get_first_song,
    mock_cluster_manager_activate_playlist,
    mock_inform_arduino_stop,
    mock_player,
    mock_session_commit # Not called if no song
):
    default_pid = 101
    mock_cluster = create_mock_cluster(playlist1_id=default_pid, is_playing=False)

    async def mock_activate_effect(session, cluster, playlist_id, song_id):
        cluster.current_playlist_id = playlist_id
        cluster.current_song_id = song_id
        cluster.is_playing = song_id is not None
    mock_cluster_manager_activate_playlist.side_effect = mock_activate_effect
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster
    mock_playlist_manager_get_first_song.return_value = None # Playlist is empty

    result = await PlaybackControlService.start_default_playback(db_session)

    assert result is False
    mock_playlist_manager_get_first_song.assert_called_once_with(db_session, default_pid)
    mock_cluster_manager_activate_playlist.assert_called_once_with(
        db_session, mock_cluster, playlist_id=default_pid, song_id=None
    )
    assert mock_cluster.current_song_id is None
    assert mock_cluster.is_playing is False
    mock_inform_arduino_stop.assert_called_once()
    mock_player.stop.assert_called_once()
    mock_session_commit.assert_not_called() # No song, no commit for playback state
    mock_player.start_or_resume.assert_not_called()


# --- Tests for start_alternative_playback ---
async def test_start_alternative_playback_no_alt_playlist_set(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_cluster_manager_deactivate_playback,
    mock_inform_arduino_stop,
    mock_player,
    mock_session_commit
):
    mock_cluster = create_mock_cluster(playlist2_id=None) # No alt playlist
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster

    result = await PlaybackControlService.start_alternative_playback(db_session)

    assert result is False # Code returns False in this case
    mock_cluster_manager_deactivate_playback.assert_called_once_with(db_session, mock_cluster)
    mock_inform_arduino_stop.assert_called_once()
    mock_player.stop.assert_called_once()
    mock_session_commit.assert_not_called()


async def test_start_alternative_playback_success_should_switch(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_playlist_manager_get_first_song,
    mock_cluster_manager_activate_playlist,
    mock_inform_arduino_play,
    mock_player,
    mock_session_commit
):
    alt_pid = 102
    first_song_id = 3
    # Cluster is playing the default playlist
    mock_cluster = create_mock_cluster(
        playlist1_id=101, playlist2_id=alt_pid,
        is_playing=True, current_song_id=1, current_playlist_id=101
    )
    async def mock_activate_effect(session, cluster, playlist_id, song_id):
        cluster.current_playlist_id = playlist_id
        cluster.current_song_id = song_id
        cluster.is_playing = song_id is not None
    mock_cluster_manager_activate_playlist.side_effect = mock_activate_effect
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster
    mock_playlist_manager_get_first_song.return_value = first_song_id

    result = await PlaybackControlService.start_alternative_playback(db_session)

    assert result is True
    mock_playlist_manager_get_first_song.assert_called_once_with(db_session, alt_pid)
    mock_cluster_manager_activate_playlist.assert_called_once_with(
        db_session, mock_cluster, playlist_id=alt_pid, song_id=first_song_id
    )
    assert mock_cluster.current_song_id == first_song_id
    assert mock_cluster.is_playing is True
    mock_player.stop.assert_called_once() # because should_switch is true
    mock_inform_arduino_play.assert_called_once()
    mock_session_commit.assert_called_once()
    mock_player.start_or_resume.assert_called_once()

async def test_start_alternative_playback_playlist_is_empty(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_playlist_manager_get_first_song,
    mock_cluster_manager_activate_playlist,
    mock_inform_arduino_stop,
    mock_player,
    mock_session_commit # Not called if no song
):
    alt_pid = 102
    mock_cluster = create_mock_cluster(playlist2_id=alt_pid, is_playing=False)

    async def mock_activate_effect(session, cluster, playlist_id, song_id):
        cluster.current_playlist_id = playlist_id
        cluster.current_song_id = song_id
        cluster.is_playing = song_id is not None
    mock_cluster_manager_activate_playlist.side_effect = mock_activate_effect
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster
    mock_playlist_manager_get_first_song.return_value = None # Playlist is empty

    result = await PlaybackControlService.start_alternative_playback(db_session)

    assert result is False
    mock_playlist_manager_get_first_song.assert_called_once_with(db_session, alt_pid)
    mock_cluster_manager_activate_playlist.assert_called_once_with(
        db_session, mock_cluster, playlist_id=alt_pid, song_id=None
    )
    assert mock_cluster.current_song_id is None
    assert mock_cluster.is_playing is False
    mock_inform_arduino_stop.assert_called_once()
    mock_player.stop.assert_called_once()
    mock_session_commit.assert_not_called()
    mock_player.start_or_resume.assert_not_called()


# --- Tests for stop_playback ---
async def test_stop_playback_when_playing(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_cluster_manager_pause_playback,
    mock_inform_arduino_stop,
    mock_player
):
    mock_cluster = create_mock_cluster(is_playing=True)
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster

    result = await PlaybackControlService.stop_playback(db_session)

    assert result is True
    mock_cluster_manager_pause_playback.assert_called_once_with(db_session, mock_cluster)
    mock_inform_arduino_stop.assert_called_once()
    mock_player.pause.assert_called_once()

async def test_stop_playback_when_already_stopped(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_cluster_manager_pause_playback,
    mock_inform_arduino_stop,
    mock_player
):
    mock_cluster = create_mock_cluster(is_playing=False)
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster

    result = await PlaybackControlService.stop_playback(db_session)

    assert result is True # Code now returns True even if already stopped
    mock_cluster_manager_pause_playback.assert_not_called()
    mock_inform_arduino_stop.assert_called_once()
    mock_player.pause.assert_called_once()


# --- Tests for skip_song ---
async def test_skip_song_no_cluster(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_inform_arduino_skip,
    mock_player
):
    mock_cluster_manager_get_from_statefile.return_value = None
    result = await PlaybackControlService.skip_song(db_session)
    assert result is False
    mock_inform_arduino_skip.assert_not_called()
    mock_player.start_or_resume.assert_not_called()
    mock_player.stop.assert_not_called()

async def test_skip_song_no_current_playlist_starts_default(
    db_session: AsyncSession, mocker,
    mock_cluster_manager_get_from_statefile
):
    mock_cluster = create_mock_cluster(current_playlist_id=None, current_song_id=None)
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster

    mock_start_default = mocker.patch(
        "main.services.playback_control_service.PlaybackControlService.start_default_playback",
        AsyncMock(return_value=True) # Assuming default start is successful
    )

    result = await PlaybackControlService.skip_song(db_session)

    assert result is True
    mock_start_default.assert_called_once_with(db_session)

async def test_skip_song_success(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_cluster_manager_set_next_song,
    mock_inform_arduino_skip,
    mock_player,
    mock_session_commit
):
    mock_cluster = create_mock_cluster(current_playlist_id=101, current_song_id=1, is_playing=True)
    # Song model might need more fields if ClusterManager.set_next_song_in_playlist returns full Song objects
    # For this test, only the presence of a return value matters for the if next_song: branch
    next_song_mock = MagicMock(spec=Song) # Using MagicMock to simulate a Song object
    next_song_mock.id = 2 # Or song_id, depending on your Song model

    mock_cluster_manager_get_from_statefile.return_value = mock_cluster
    mock_cluster_manager_set_next_song.return_value = next_song_mock

    result = await PlaybackControlService.skip_song(db_session)

    assert result is True
    mock_cluster_manager_set_next_song.assert_called_once_with(db_session)
    mock_session_commit.assert_called_once()
    mock_inform_arduino_skip.assert_called_once()
    mock_player.stop.assert_called_once()
    mock_player.start_or_resume.assert_called_once()

async def test_skip_song_no_next_song_stops_playback(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_cluster_manager_set_next_song,
    mock_inform_arduino_stop,
    mock_player,
    mock_session_commit # Not called if no next song
):
    mock_cluster = create_mock_cluster(current_playlist_id=101, current_song_id=1, is_playing=True)
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster
    mock_cluster_manager_set_next_song.return_value = None # No next song

    result = await PlaybackControlService.skip_song(db_session)

    assert result is False
    mock_cluster_manager_set_next_song.assert_called_once_with(db_session)
    mock_session_commit.assert_not_called()
    mock_inform_arduino_stop.assert_called_once()
    mock_player.stop.assert_called_once()
    mock_player.start_or_resume.assert_not_called()