import pytest
from unittest.mock import AsyncMock, call, MagicMock
from typing import Optional, Dict, Any

from sqlalchemy.ext.asyncio import AsyncSession

from main.services.room_service import RoomService
from main.communication.backend.schemas import RoomDTO
from main.models import Room 
from sqlalchemy.exc import IntegrityError 

pytestmark = pytest.mark.asyncio


@pytest.fixture
def mock_room_manager_upsert_room(mocker):
    """
    Provides a mock for the RoomManager.upsert_room static method.
    This method is called by the RoomService to create or update individual rooms.
    """
    return mocker.patch("main.services.room_service.RoomManager.upsert_room", AsyncMock())

@pytest.fixture
def mock_room_manager_delete_stale_rooms(mocker):
    """
    Provides a mock for the RoomManager.delete_stale_rooms static method.
    This method is called by the RoomService to remove rooms no longer present
    in the backend's list for a cluster. It's mocked to return 0 deleted rooms by default.
    """
    return mocker.patch("main.services.room_service.RoomManager.delete_stale_rooms", AsyncMock(return_value=0)) 


async def test_process_rooms_update_success_new_and_stale_rooms(
    db_session: AsyncSession, 
    mock_room_manager_upsert_room,
    mock_room_manager_delete_stale_rooms
):
    """
    Tests the successful synchronization of rooms for a cluster.
    This scenario includes upserting rooms provided in the DTO list and
    simulating the deletion of one stale room not present in the incoming list.
    Verifies that upsert and delete operations are called correctly.
    """
    target_cluster_id = 10
    
    dto1 = RoomDTO(id=101, name="Living Room", cluster=target_cluster_id, nightModeEnabled=False, startTime="22:00", endTime="06:00", ecoModeEnabled=False, timedPlaybackEnabled=False)
    dto2 = RoomDTO(id=102, name="Kitchen", cluster=target_cluster_id, nightModeEnabled=True, startTime="23:00", endTime="07:00", ecoModeEnabled=True, ecoModeCooldown=1800000, timedPlaybackEnabled=True, timedPlaybackStart="08:00")
    incoming_dtos = [dto1, dto2]

    mock_room_manager_delete_stale_rooms.return_value = 1 

    result = await RoomService.process_rooms_update_for_cluster(db_session, target_cluster_id, incoming_dtos)

    assert result is True

    expected_upsert_calls = [
        call(db_session, dto1, target_cluster_id),
        call(db_session, dto2, target_cluster_id),
    ]
    mock_room_manager_upsert_room.assert_has_calls(expected_upsert_calls, any_order=False) 
    assert mock_room_manager_upsert_room.call_count == 2

    expected_processed_ids = {101, 102}
    mock_room_manager_delete_stale_rooms.assert_called_once_with(
        db_session, target_cluster_id, expected_processed_ids
    )

async def test_process_rooms_update_no_incoming_rooms_deletes_all_for_cluster(
    db_session: AsyncSession,
    mock_room_manager_upsert_room, 
    mock_room_manager_delete_stale_rooms
):
    """
    Tests the scenario where an empty list of RoomDTOs is received from the backend.
    It verifies that no upsert operations are attempted and that the delete operation
    is called to remove all existing local rooms for the specified cluster.
    """
    target_cluster_id = 20
    incoming_dtos = [] 

    mock_room_manager_delete_stale_rooms.return_value = 3 

    result = await RoomService.process_rooms_update_for_cluster(db_session, target_cluster_id, incoming_dtos)

    assert result is True
    mock_room_manager_upsert_room.assert_not_called()
    
    mock_room_manager_delete_stale_rooms.assert_called_once_with(
        db_session, target_cluster_id, set() 
    )

async def test_process_rooms_update_upsert_fails_with_integrity_error(
    db_session: AsyncSession,
    mock_room_manager_upsert_room,
    mock_room_manager_delete_stale_rooms 
):
    """
    Tests the error handling when an `IntegrityError` occurs during one of the
    room upsert operations (e.g., due to a unique constraint violation).
    The service should stop processing further rooms and return False,
    without attempting to delete stale rooms.
    """
    target_cluster_id = 30
    dto1 = RoomDTO(id=301, name="Valid Room", cluster=target_cluster_id, nightModeEnabled=False, startTime="22:00", endTime="06:00", ecoModeEnabled=False, timedPlaybackEnabled=False)
    dto2_fails = RoomDTO(id=302, name="Failing Room", cluster=target_cluster_id, nightModeEnabled=False, startTime="22:00", endTime="06:00", ecoModeEnabled=False, timedPlaybackEnabled=False) 
    incoming_dtos = [dto1, dto2_fails]

    mock_room_manager_upsert_room.side_effect = [
        AsyncMock(), 
        IntegrityError("Mocked IntegrityError", params=None, orig=None) 
    ]

    result = await RoomService.process_rooms_update_for_cluster(db_session, target_cluster_id, incoming_dtos)

    assert result is False
    
    assert mock_room_manager_upsert_room.call_count == 2
    mock_room_manager_upsert_room.assert_any_call(db_session, dto1, target_cluster_id)
    mock_room_manager_upsert_room.assert_any_call(db_session, dto2_fails, target_cluster_id)
    
    mock_room_manager_delete_stale_rooms.assert_not_called() 

async def test_process_rooms_update_delete_stale_fails(
    db_session: AsyncSession,
    mock_room_manager_upsert_room,
    mock_room_manager_delete_stale_rooms
):
    """
    Tests the error handling when the `delete_stale_rooms` operation fails.
    Even if upserts were successful, the overall synchronization should be
    marked as failed by returning False.
    """
    target_cluster_id = 40
    dto1 = RoomDTO(id=401, name="Room To Keep", cluster=target_cluster_id, nightModeEnabled=False, startTime="22:00", endTime="06:00", ecoModeEnabled=False, timedPlaybackEnabled=False)
    incoming_dtos = [dto1]

    mock_room_manager_delete_stale_rooms.side_effect = Exception("Mocked DB error during delete")

    result = await RoomService.process_rooms_update_for_cluster(db_session, target_cluster_id, incoming_dtos)

    assert result is False
    mock_room_manager_upsert_room.assert_called_once_with(db_session, dto1, target_cluster_id)
    expected_processed_ids = {401}
    mock_room_manager_delete_stale_rooms.assert_called_once_with(
        db_session, target_cluster_id, expected_processed_ids
    )

async def test_process_rooms_update_invalid_cluster_id_type(db_session: AsyncSession):
    """
    Tests that the service returns False early if an invalid type is provided
    for `target_cluster_id` (e.g., a string instead of an integer).
    """
    invalid_cluster_id = "not_an_int" 
    incoming_dtos = []

    result = await RoomService.process_rooms_update_for_cluster(db_session, invalid_cluster_id, incoming_dtos)

    assert result is False