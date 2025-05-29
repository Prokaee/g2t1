import pytest
from unittest.mock import AsyncMock, call

from sqlalchemy.ext.asyncio import AsyncSession

from main.services.cluster_service import ClusterService
from main.communication.backend.schemas import ClusterDTO
from main.models import Cluster

pytestmark = pytest.mark.asyncio

@pytest.fixture
def mock_cluster_manager_upsert(mocker):
    """
    Provides a mock for the ClusterManager.upsert static method.
    This method is called by the ClusterService to perform the database upsert.
    """
    return mocker.patch("main.services.cluster_service.ClusterManager.upsert", AsyncMock())

@pytest.fixture
def mock_set_statefile_field(mocker):
    """
    Provides a mock for the set_statefile_field function.
    This function is called by the ClusterService to update the StateFile.
    """
    return mocker.patch("main.services.cluster_service.set_statefile_field", AsyncMock(return_value=True))


async def test_process_cluster_update_success_with_name(
    db_session: AsyncSession,
    mock_cluster_manager_upsert,
    mock_set_statefile_field
):
    """
    Tests successful processing of a ClusterDTO update when a name is provided.
    Verifies that ClusterManager.upsert is called with the correct data,
    and set_statefile_field is called to update the cluster_id in the StateFile.
    """
    cluster_id = 10
    cluster_name = "Main Living Room Cluster"
    cluster_dto = ClusterDTO(
        id=cluster_id,
        name=cluster_name,
        playlist1_id=101, 
        playlist2_id=102,
        is_playing=False, 
        current_song_id=None,
        current_playlist_id=None
    )

    mock_returned_cluster = Cluster(id=cluster_id, name=cluster_name, playlist1_id=101, playlist2_id=102)
    mock_cluster_manager_upsert.return_value = mock_returned_cluster

    result_cluster = await ClusterService.process_cluster_update(db_session, cluster_dto)

    assert result_cluster == mock_returned_cluster
    
    expected_upsert_data = cluster_dto.dict(by_alias=False)
    mock_cluster_manager_upsert.assert_called_once_with(db_session, expected_upsert_data)

    mock_set_statefile_field.assert_called_once_with(db_session, "cluster_id", cluster_id)


async def test_process_cluster_update_success_default_name(
    db_session: AsyncSession,
    mock_cluster_manager_upsert,
    mock_set_statefile_field
):
    """
    Tests successful processing when ClusterDTO has an empty name,
    expecting a default name to be generated and used by the service.
    """
    cluster_id = 20
    cluster_dto = ClusterDTO(
        id=cluster_id,
        name="", 
        playlist1_id=201,      
        playlist2_id=None,     
        is_playing=True,       
        current_song_id=55,    
        current_playlist_id=201
    )

    mock_returned_cluster = Cluster(id=cluster_id, name=f"Cluster {cluster_id}", playlist1_id=201)
    mock_cluster_manager_upsert.return_value = mock_returned_cluster

    result_cluster = await ClusterService.process_cluster_update(db_session, cluster_dto)

    assert result_cluster == mock_returned_cluster
    
    expected_upsert_data = cluster_dto.dict(by_alias=False)
    expected_upsert_data["name"] = f"Cluster {cluster_id}" 
    mock_cluster_manager_upsert.assert_called_once_with(db_session, expected_upsert_data)

    mock_set_statefile_field.assert_called_once_with(db_session, "cluster_id", cluster_id)


async def test_process_cluster_update_upsert_returns_none_raises_attribute_error(
    db_session: AsyncSession,
    mock_cluster_manager_upsert,
    mock_set_statefile_field 
):
    """
    Tests that if ClusterManager.upsert returns None, the service raises an
    AttributeError when trying to access 'id' on the None object.
    This test verifies the current behavior of the service if not explicitly
    checking for a None return from upsert before attribute access.
    """
    cluster_id = 30
    cluster_dto = ClusterDTO(id=cluster_id, name="Failing Cluster", playlist1_id=None, playlist2_id=None, is_playing=False, current_song_id=None, current_playlist_id=None)
    
    mock_cluster_manager_upsert.return_value = None 

    with pytest.raises(AttributeError, match="'NoneType' object has no attribute 'id'"):
        await ClusterService.process_cluster_update(db_session, cluster_dto)
    
    expected_upsert_data = cluster_dto.dict(by_alias=False)
    mock_cluster_manager_upsert.assert_called_once_with(db_session, expected_upsert_data)
    mock_set_statefile_field.assert_not_called() 


async def test_process_cluster_update_handles_cluster_none_from_upsert_also_raises_attribute_error(
    db_session: AsyncSession,
    mock_cluster_manager_upsert,
    mock_set_statefile_field
):
    """
    This test is similar to test_process_cluster_update_upsert_fails and confirms
    that an AttributeError is raised if ClusterManager.upsert returns None,
    as the service attempts to access an attribute on a None object.
    """
    cluster_id = 40
    cluster_dto = ClusterDTO(id=cluster_id, name="Cluster Test", playlist1_id=None, playlist2_id=None, is_playing=False, current_song_id=None, current_playlist_id=None)
    mock_cluster_manager_upsert.return_value = None 

    with pytest.raises(AttributeError, match="'NoneType' object has no attribute 'id'"):
        await ClusterService.process_cluster_update(db_session, cluster_dto)
    
    mock_set_statefile_field.assert_not_called()

    