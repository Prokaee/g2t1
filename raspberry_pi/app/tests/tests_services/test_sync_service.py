import pytest
from unittest.mock import AsyncMock, call, MagicMock

from sqlalchemy.ext.asyncio import AsyncSession

from main.services.sync_service import SyncService
from main.communication.backend.schemas import RaspberryPiDTO, ClusterDTO, PlaylistDTO, RoomDTO
from main.models import Playlist, Song, Cluster

pytestmark = pytest.mark.asyncio

@pytest.fixture
def mock_fetch_pi_details(mocker):
    """Mocks the fetch_raspberry_pi_details function."""
    return mocker.patch("main.services.sync_service.fetch_raspberry_pi_details", AsyncMock())

@pytest.fixture
def mock_fetch_cluster(mocker):
    """Mocks the fetch_cluster function."""
    return mocker.patch("main.services.sync_service.fetch_cluster", AsyncMock())

@pytest.fixture
def mock_fetch_playlist1(mocker):
    """Mocks the fetch_playlist1 function."""
    return mocker.patch("main.services.sync_service.fetch_playlist1", AsyncMock())

@pytest.fixture
def mock_fetch_playlist2(mocker):
    """Mocks the fetch_playlist2 function."""
    return mocker.patch("main.services.sync_service.fetch_playlist2", AsyncMock())

@pytest.fixture
def mock_fetch_rooms(mocker):
    """Mocks the fetch_rooms function."""
    return mocker.patch("main.services.sync_service.fetch_rooms", AsyncMock())

@pytest.fixture
def mock_set_statefile_field(mocker):
    """Mocks the set_statefile_field function."""
    return mocker.patch("main.services.sync_service.set_statefile_field", AsyncMock(return_value=True))

@pytest.fixture
def mock_get_statefile_field(mocker):
    """Mocks the get_statefile_field function."""
    return mocker.patch("main.services.sync_service.get_statefile_field", AsyncMock())

@pytest.fixture
def mock_cluster_service_process(mocker):
    """Mocks ClusterService.process_cluster_update."""
    return mocker.patch("main.services.sync_service.ClusterService.process_cluster_update", AsyncMock())

@pytest.fixture
def mock_playlist_service_process(mocker):
    """Mocks PlaylistService.process_playlist_update_from_backend."""
    return mocker.patch("main.services.sync_service.PlaylistService.process_playlist_update_from_backend", AsyncMock())

@pytest.fixture
def mock_room_service_process(mocker):
    """Mocks RoomService.process_rooms_update_for_cluster."""
    return mocker.patch("main.services.sync_service.RoomService.process_rooms_update_for_cluster", AsyncMock(return_value=True))


async def test_perform_initial_synchronization_happy_path(
    db_session: AsyncSession,
    mock_fetch_pi_details, mock_set_statefile_field, mock_get_statefile_field,
    mock_fetch_cluster, mock_cluster_service_process,
    mock_fetch_playlist1, mock_fetch_playlist2, mock_playlist_service_process,
    mock_fetch_rooms, mock_room_service_process
):
    """
    Tests the successful execution of perform_initial_synchronization,
    verifying all fetch and process calls with expected data.
    """
    pi_dto = RaspberryPiDTO(id=1, generateId=200, cluster=50)
    cluster_dto = ClusterDTO(id=50, name="Test Cluster", playlist1_id=101, playlist2_id=102, is_playing=False, current_song_id=None, current_playlist_id=None)
    playlist1_dto = PlaylistDTO(id=101, title="Default Playlist", songs=[1,2])
    playlist2_dto = PlaylistDTO(id=102, title="Alternative Playlist", songs=[3,4])
    room1_dto = RoomDTO(id=201, name="Living Room", cluster=50, nightModeEnabled=False, startTime="22:00", endTime="06:00", ecoModeEnabled=False, timedPlaybackEnabled=False)
    rooms_list_dto = [room1_dto]

    mock_fetch_pi_details.return_value = pi_dto
    mock_get_statefile_field.return_value = pi_dto.cluster
    mock_fetch_cluster.return_value = cluster_dto
    mock_fetch_playlist1.return_value = playlist1_dto
    mock_fetch_playlist2.return_value = playlist2_dto
    mock_fetch_rooms.return_value = rooms_list_dto

    db_session.begin = MagicMock(return_value=AsyncMock()) # Mock the context manager

    await SyncService.perform_initial_synchronization(db_session)

    mock_fetch_pi_details.assert_called_once_with(db_session)
    mock_set_statefile_field.assert_called_once_with(db_session, "cluster_id", pi_dto.cluster)
    mock_get_statefile_field.assert_called_once_with(db_session, "cluster_id")
    mock_fetch_cluster.assert_called_once_with(db_session)
    mock_cluster_service_process.assert_called_once_with(db_session, cluster_dto)
    mock_fetch_playlist1.assert_called_once_with(db_session)
    mock_playlist_service_process.assert_any_call(db_session, playlist1_dto)
    mock_fetch_playlist2.assert_called_once_with(db_session)
    mock_playlist_service_process.assert_any_call(db_session, playlist2_dto)
    assert mock_playlist_service_process.call_count == 2
    mock_fetch_rooms.assert_called_once_with(db_session)
    mock_room_service_process.assert_called_once_with(db_session, cluster_dto.id, rooms_list_dto)
    db_session.begin.assert_called_once()


async def test_perform_initial_synchronization_fetch_pi_details_fails_raises_attributeerror(
    db_session: AsyncSession,
    mock_fetch_pi_details,
    mock_set_statefile_field,
    mock_get_statefile_field,
    mock_fetch_cluster
):
    """
    Tests that SyncService raises AttributeError if fetch_raspberry_pi_details
    returns None, due to accessing an attribute on a None object.
    """
    mock_fetch_pi_details.return_value = None
    db_session.begin = MagicMock(return_value=AsyncMock())

    with pytest.raises(AttributeError, match="'NoneType' object has no attribute 'cluster'"):
        await SyncService.perform_initial_synchronization(db_session)

    mock_fetch_pi_details.assert_called_once_with(db_session)
    mock_set_statefile_field.assert_not_called()
    mock_get_statefile_field.assert_not_called()
    mock_fetch_cluster.assert_not_called()
    db_session.begin.assert_called_once()


async def test_perform_initial_synchronization_no_cluster_id_then_fetch_cluster_none_raises_attributeerror(
    db_session: AsyncSession,
    mock_fetch_pi_details,
    mock_set_statefile_field,
    mock_get_statefile_field,
    mock_fetch_cluster,
    mock_cluster_service_process
):
    """
    Tests that if StateFile has no cluster_id, and subsequently fetch_cluster
    returns None, SyncService raises AttributeError when trying to access
    cluster_dto.id.
    """
    pi_dto = RaspberryPiDTO(id=1, generateId=200, cluster=None)
    mock_fetch_pi_details.return_value = pi_dto
    mock_get_statefile_field.return_value = None 
    mock_fetch_cluster.return_value = None # fetch_cluster returns None

    db_session.begin = MagicMock(return_value=AsyncMock())

    with pytest.raises(AttributeError, match="'NoneType' object has no attribute 'id'"):
        await SyncService.perform_initial_synchronization(db_session)

    mock_fetch_pi_details.assert_called_once_with(db_session)
    mock_set_statefile_field.assert_called_once_with(db_session, "cluster_id", None)
    mock_get_statefile_field.assert_called_once_with(db_session, "cluster_id")
    mock_fetch_cluster.assert_called_once_with(db_session) # It is called
    mock_cluster_service_process.assert_not_called() # Not reached due to AttributeError
    db_session.begin.assert_called_once()


async def test_perform_initial_synchronization_continues_on_individual_fetch_failures(
    db_session: AsyncSession,
    mock_fetch_pi_details, mock_set_statefile_field, mock_get_statefile_field,
    mock_fetch_cluster, mock_cluster_service_process,
    mock_fetch_playlist1, mock_fetch_playlist2, mock_playlist_service_process,
    mock_fetch_rooms, mock_room_service_process
):
    """
    Tests that the synchronization process continues with other data types
    even if fetching one type (e.g., Playlist1 or Rooms) returns None.
    """
    pi_dto = RaspberryPiDTO(id=1, generateId=200, cluster=50)
    cluster_dto = ClusterDTO(id=50, name="Test Cluster", playlist1_id=101, playlist2_id=102, is_playing=False, current_song_id=None, current_playlist_id=None)
    playlist2_dto = PlaylistDTO(id=102, title="Alternative Playlist", songs=[3,4])

    mock_fetch_pi_details.return_value = pi_dto
    mock_get_statefile_field.return_value = pi_dto.cluster
    mock_fetch_cluster.return_value = cluster_dto
    mock_fetch_playlist1.return_value = None 
    mock_fetch_playlist2.return_value = playlist2_dto
    mock_fetch_rooms.return_value = None 

    db_session.begin = MagicMock(return_value=AsyncMock())

    await SyncService.perform_initial_synchronization(db_session)

    mock_fetch_pi_details.assert_called_once()
    mock_set_statefile_field.assert_called_once()
    mock_get_statefile_field.assert_called_once()
    mock_fetch_cluster.assert_called_once()
    mock_cluster_service_process.assert_called_once_with(db_session, cluster_dto)
    mock_fetch_playlist1.assert_called_once()
    mock_fetch_playlist2.assert_called_once()
    mock_playlist_service_process.assert_called_once_with(db_session, playlist2_dto) # Only called for playlist2
    mock_fetch_rooms.assert_called_once()
    mock_room_service_process.assert_not_called() 
    db_session.begin.assert_called_once()