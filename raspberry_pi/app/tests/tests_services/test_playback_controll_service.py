# app/tests/tests_services/test_playback_control_service.py
import pytest
from unittest.mock import AsyncMock, call, MagicMock, patch
from typing import Optional, Dict, Any

from sqlalchemy.ext.asyncio import AsyncSession

from main.services.playback_control_service import PlaybackControlService
from main.models import Song, Cluster
from main.communication.backend.schemas import PlaybackResponseDTO # Assuming this is where PlaybackResponseDTO is

pytestmark = pytest.mark.asyncio


@pytest.fixture
def mock_cluster_manager_get_from_statefile(mocker):
    """
    Mocks the static method ClusterManager.get_cluster_from_statefile.
    This method is expected to be called by the PlaybackControlService to
    retrieve the current cluster based on StateFile information.
    """
    return mocker.patch("main.services.playback_control_service.ClusterManager.get_cluster_from_statefile", AsyncMock())

@pytest.fixture
def mock_cluster_manager_activate_playlist(mocker):
    """
    Mocks the static method ClusterManager.activate_playlist_with_song.
    This method is used by the service to set the active playlist and song
    on a cluster object.
    """
    return mocker.patch("main.services.playback_control_service.ClusterManager.activate_playlist_with_song", AsyncMock(return_value=None))

@pytest.fixture
def mock_cluster_manager_deactivate_playback(mocker):
    """
    Mocks the static method ClusterManager.deactivate_playback.
    This method is used to set the cluster's playback state to inactive.
    """
    return mocker.patch("main.services.playback_control_service.ClusterManager.deactivate_playback", AsyncMock(return_value=None))

@pytest.fixture
def mock_cluster_manager_pause_playback(mocker):
    """
    Mocks the static method ClusterManager.pause_playback.
    This method is used to pause playback on a cluster (set is_playing to False).
    """
    return mocker.patch("main.services.playback_control_service.ClusterManager.pause_playback", AsyncMock(return_value=None))

@pytest.fixture
def mock_cluster_manager_get_next_song(mocker):
    """
    Mocks the static method ClusterManager.get_next_song_in_playlist.
    This method is responsible for determining and returning the next song.
    """
    return mocker.patch("main.services.playback_control_service.ClusterManager.get_next_song_in_playlist", AsyncMock())

@pytest.fixture
def mock_playlist_manager_get_first_song(mocker):
    """
    Mocks the static method PlaylistManager.get_first_song_in_playlist.
    This method is used to get the first song ID of a given playlist.
    """
    return mocker.patch("main.services.playback_control_service.PlaylistManager.get_first_song_in_playlist", AsyncMock())


@pytest.fixture
def mock_inform_arduino_play(mocker):
    """
    Mocks the _inform_arduino_play helper function to track calls.
    """
    return mocker.patch("main.services.playback_control_service._inform_arduino_play", AsyncMock())

@pytest.fixture
def mock_inform_arduino_stop(mocker):
    """
    Mocks the _inform_arduino_stop helper function to track calls.
    """
    return mocker.patch("main.services.playback_control_service._inform_arduino_stop", AsyncMock())

@pytest.fixture
def mock_inform_arduino_skip(mocker):
    """
    Mocks the _inform_arduino_skip helper function to track calls.
    """
    return mocker.patch("main.services.playback_control_service._inform_arduino_skip", AsyncMock())


async def test_start_default_playback_no_cluster_found(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_inform_arduino_play
):
    """
    Tests PlaybackControlService.start_default_playback when no cluster
    is associated with the current state (get_cluster_from_statefile returns None).
    Expected behavior: Returns False, no playback action signaled.
    """
    mock_cluster_manager_get_from_statefile.return_value = None

    result = await PlaybackControlService.start_default_playback(db_session)

    assert result is False
    mock_cluster_manager_get_from_statefile.assert_called_once_with(db_session)
    mock_inform_arduino_play.assert_not_called()


async def test_start_default_playback_cluster_has_no_playlist1_id(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_cluster_manager_deactivate_playback,
    mock_inform_arduino_stop
):
    """
    Tests PlaybackControlService.start_default_playback when the retrieved cluster
    does not have a default playlist (playlist1_id is None).
    Expected behavior: Returns False, deactivates playback, signals Arduino to stop.
    """
    mock_cluster = Cluster(id=50, name="TestCluster", playlist1_id=None, is_playing=False)
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster

    result = await PlaybackControlService.start_default_playback(db_session)

    assert result is False
    mock_cluster_manager_get_from_statefile.assert_called_once_with(db_session)
    mock_cluster_manager_deactivate_playback.assert_called_once_with(db_session, mock_cluster)
    mock_inform_arduino_stop.assert_called_once()


async def test_start_default_playback_success_should_switch(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_playlist_manager_get_first_song,
    mock_cluster_manager_activate_playlist,
    mock_inform_arduino_play
):
    """
    Tests PlaybackControlService.start_default_playback when playback needs to
    switch to the default playlist (e.g., different playlist was active or nothing was playing).
    Expected behavior: Returns True, activates default playlist with its first song,
    signals Arduino to play.
    """
    cluster_id_val = 50
    default_pid = 101
    first_song_id_in_playlist = 1
    
    mock_cluster = Cluster(
        id=cluster_id_val, name="TestCluster",
        playlist1_id=default_pid, playlist2_id=102,
        is_playing=False, current_song_id=None, current_playlist_id=102 
    )
    
    async def mock_activate_effect(session, cluster, playlist_id, song_id):
        cluster.current_playlist_id = playlist_id
        cluster.current_song_id = song_id
        cluster.is_playing = song_id is not None
        return cluster 

    mock_cluster_manager_get_from_statefile.return_value = mock_cluster
    mock_playlist_manager_get_first_song.return_value = first_song_id_in_playlist
    mock_cluster_manager_activate_playlist.side_effect = mock_activate_effect


    result = await PlaybackControlService.start_default_playback(db_session)

    assert result is True
    mock_playlist_manager_get_first_song.assert_called_once_with(db_session, default_pid)
    mock_cluster_manager_activate_playlist.assert_called_once_with(
        db_session, mock_cluster, playlist_id=default_pid, song_id=first_song_id_in_playlist
    )
    assert mock_cluster.current_song_id == first_song_id_in_playlist
    assert mock_cluster.is_playing is True
    mock_inform_arduino_play.assert_called_once_with(first_song_id_in_playlist)


async def test_start_default_playback_success_should_resume(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_playlist_manager_get_first_song, 
    mock_cluster_manager_activate_playlist,
    mock_inform_arduino_play
):
    """
    Tests PlaybackControlService.start_default_playback when the default playlist
    is already the current one and playback should resume or continue.
    Expected behavior: Returns True, activates the current song of the default playlist,
    signals Arduino to play.
    """
    cluster_id_val = 50
    default_pid = 101
    current_song_id_in_cluster = 5
    
    mock_cluster = Cluster(
        id=cluster_id_val, name="TestCluster",
        playlist1_id=default_pid,
        is_playing=False, 
        current_song_id=current_song_id_in_cluster,
        current_playlist_id=default_pid
    )
    async def mock_activate_effect(session, cluster, playlist_id, song_id):
        cluster.current_playlist_id = playlist_id
        cluster.current_song_id = song_id
        cluster.is_playing = song_id is not None
        return cluster

    mock_cluster_manager_get_from_statefile.return_value = mock_cluster
    mock_cluster_manager_activate_playlist.side_effect = mock_activate_effect

    result = await PlaybackControlService.start_default_playback(db_session)

    assert result is True
    mock_playlist_manager_get_first_song.assert_not_called() 
    mock_cluster_manager_activate_playlist.assert_called_once_with(
        db_session, mock_cluster, playlist_id=default_pid, song_id=current_song_id_in_cluster
    )
    assert mock_cluster.current_song_id == current_song_id_in_cluster
    assert mock_cluster.is_playing is True
    mock_inform_arduino_play.assert_called_once_with(current_song_id_in_cluster)


async def test_start_default_playback_playlist_is_empty(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_playlist_manager_get_first_song,
    mock_cluster_manager_activate_playlist,
    mock_inform_arduino_stop
):
    """
    Tests PlaybackControlService.start_default_playback when the default playlist
    is configured but contains no songs.
    Expected behavior: Returns False, activates the playlist (with no song),
    signals Arduino to stop.
    """
    cluster_id_val = 50
    default_pid = 101
    mock_cluster = Cluster(id=cluster_id_val, name="TestCluster", playlist1_id=default_pid, is_playing=False)
    
    async def mock_activate_effect(session, cluster, playlist_id, song_id):
        cluster.current_playlist_id = playlist_id
        cluster.current_song_id = song_id 
        cluster.is_playing = song_id is not None
        return cluster

    mock_cluster_manager_get_from_statefile.return_value = mock_cluster
    mock_playlist_manager_get_first_song.return_value = None 
    mock_cluster_manager_activate_playlist.side_effect = mock_activate_effect


    result = await PlaybackControlService.start_default_playback(db_session)

    assert result is False
    mock_playlist_manager_get_first_song.assert_called_once_with(db_session, default_pid)
    mock_cluster_manager_activate_playlist.assert_called_once_with(
        db_session, mock_cluster, playlist_id=default_pid, song_id=None
    )
    assert mock_cluster.current_song_id is None
    assert mock_cluster.is_playing is False
    mock_inform_arduino_stop.assert_called_once()


async def test_start_alternative_playback_success(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_playlist_manager_get_first_song,
    mock_cluster_manager_activate_playlist,
    mock_inform_arduino_play
):
    """
    Tests PlaybackControlService.start_alternative_playback successfully starts
    the alternative playlist. This is a representative success case.
    Expected behavior: Returns True, activates alternative playlist with its first song,
    signals Arduino to play.
    """
    cluster_id_val = 50
    alt_pid = 102
    first_song_id_in_playlist = 3
    mock_cluster = Cluster(
        id=cluster_id_val, name="TestCluster",
        playlist1_id=101, playlist2_id=alt_pid,
        is_playing=False, current_song_id=None, current_playlist_id=101
    )
    async def mock_activate_effect(session, cluster, playlist_id, song_id):
        cluster.current_playlist_id = playlist_id
        cluster.current_song_id = song_id
        cluster.is_playing = song_id is not None
        return cluster

    mock_cluster_manager_get_from_statefile.return_value = mock_cluster
    mock_playlist_manager_get_first_song.return_value = first_song_id_in_playlist
    mock_cluster_manager_activate_playlist.side_effect = mock_activate_effect

    result = await PlaybackControlService.start_alternative_playback(db_session)

    assert result is True
    mock_playlist_manager_get_first_song.assert_called_once_with(db_session, alt_pid)
    mock_cluster_manager_activate_playlist.assert_called_once_with(
        db_session, mock_cluster, playlist_id=alt_pid, song_id=first_song_id_in_playlist
    )
    assert mock_cluster.current_song_id == first_song_id_in_playlist
    assert mock_cluster.is_playing is True
    mock_inform_arduino_play.assert_called_once_with(first_song_id_in_playlist)


async def test_stop_playback_when_playing(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_cluster_manager_pause_playback,
    mock_inform_arduino_stop
):
    """
    Tests PlaybackControlService.stop_playback when the cluster is currently playing.
    Expected behavior: Returns True, pauses playback on the cluster, signals Arduino to stop.
    """
    mock_cluster = Cluster(id=50, name="TestCluster", is_playing=True)
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster

    result = await PlaybackControlService.stop_playback(db_session)

    assert result is True
    mock_cluster_manager_pause_playback.assert_called_once_with(db_session, mock_cluster)
    mock_inform_arduino_stop.assert_called_once()


async def test_stop_playback_when_already_stopped(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_cluster_manager_pause_playback, 
    mock_inform_arduino_stop 
):
    """
    Tests PlaybackControlService.stop_playback when the cluster is already not playing.
    Expected behavior: Returns False, no action taken on cluster or Arduino.
    """
    mock_cluster = Cluster(id=50, name="TestCluster", is_playing=False)
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster

    result = await PlaybackControlService.stop_playback(db_session)

    assert result is False 
    mock_cluster_manager_pause_playback.assert_not_called()
    mock_inform_arduino_stop.assert_not_called()


async def test_skip_song_no_cluster(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_inform_arduino_skip 
):
    """
    Tests PlaybackControlService.skip_song when no cluster is found.
    Expected behavior: Returns False, no skip action signaled.
    """
    mock_cluster_manager_get_from_statefile.return_value = None
    result = await PlaybackControlService.skip_song(db_session)
    assert result is False
    mock_inform_arduino_skip.assert_not_called()


async def test_skip_song_no_current_playlist_starts_default(
    db_session: AsyncSession, mocker,
    mock_cluster_manager_get_from_statefile
):
    """
    Tests PlaybackControlService.skip_song when no current playlist or song is active.
    Expected behavior: Calls start_default_playback and returns its result.
    """
    mock_cluster = Cluster(id=50, name="TestCluster", current_playlist_id=None, current_song_id=None)
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster
    
    mock_start_default = mocker.patch("main.services.playback_control_service.PlaybackControlService.start_default_playback", AsyncMock(return_value=True))

    result = await PlaybackControlService.skip_song(db_session)

    assert result is True 
    mock_start_default.assert_called_once_with(db_session)


async def test_skip_song_success(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_cluster_manager_get_next_song,
    mock_inform_arduino_skip
):
    """
    Tests PlaybackControlService.skip_song successfully finds and signals
    skipping to the next song.
    Expected behavior: Returns True, signals Arduino to skip to the next song.
    """
    mock_cluster = Cluster(id=50, name="TestCluster", current_playlist_id=101, current_song_id=1)
    next_song_obj = Song(song_id=2, song_name="Next Song")
    
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster
    mock_cluster_manager_get_next_song.return_value = next_song_obj

    result = await PlaybackControlService.skip_song(db_session)

    assert result is True
    mock_cluster_manager_get_next_song.assert_called_once_with(db_session)
    mock_inform_arduino_skip.assert_called_once_with(next_song_obj.song_id)


async def test_skip_song_no_next_song_stops_playback(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile,
    mock_cluster_manager_get_next_song,
    mock_inform_arduino_stop
):
    """
    Tests PlaybackControlService.skip_song when no next song is available in the playlist.
    Expected behavior: Returns False, signals Arduino to stop.
    """
    mock_cluster = Cluster(id=50, name="TestCluster", current_playlist_id=101, current_song_id=1)
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster
    mock_cluster_manager_get_next_song.return_value = None 

    result = await PlaybackControlService.skip_song(db_session)

    assert result is False
    mock_inform_arduino_stop.assert_called_once()

async def test_get_playback_info_success(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile
):
    """
    Tests PlaybackControlService.get_playback_info returns the correct DTO
    when a cluster with playback state is found.
    """
    mock_cluster = Cluster(
        id=50, name="TestCluster", is_playing=True,
        current_song_id=123, current_playlist_id=101
    )
    mock_cluster_manager_get_from_statefile.return_value = mock_cluster

    result_dto = await PlaybackControlService.get_playback_info(db_session)

    assert result_dto is not None
    assert result_dto.cluster_id == 50 # Check against alias if DTO uses it for construction
    assert result_dto.is_playing is True
    assert result_dto.current_song_id == 123
    assert result_dto.current_playlist_id == 101

async def test_get_playback_info_no_cluster(
    db_session: AsyncSession,
    mock_cluster_manager_get_from_statefile
):
    """
    Tests PlaybackControlService.get_playback_info returns None when no
    cluster is found via the statefile.
    """
    mock_cluster_manager_get_from_statefile.return_value = None
    result_dto = await PlaybackControlService.get_playback_info(db_session)
    assert result_dto is None