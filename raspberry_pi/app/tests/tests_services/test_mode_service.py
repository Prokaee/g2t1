import pytest
from unittest.mock import AsyncMock, MagicMock, call # call hinzugefügt
from datetime import time, datetime
from zoneinfo import ZoneInfo
from typing import List, Optional

from sqlalchemy.ext.asyncio import AsyncSession

from main.services.mode_service import ModeService
from main.models import Room

pytestmark = pytest.mark.asyncio

# --- Fixtures für gemockte Abhängigkeiten ---

@pytest.fixture
def mock_room_manager_get_all_rooms(mocker):
    """Mocks RoomManager.get_all_rooms."""
    return mocker.patch("main.database.room_crud.RoomManager.get_all_rooms", AsyncMock())

@pytest.fixture
def mock_room_manager_get_room_by_sensor_id(mocker): # NEUE FIXTURE
    """Mocks RoomManager.get_room_by_sensor_station_id."""
    # Pfad anpassen, falls RoomManager anderswo importiert wird in mode_service.py
    return mocker.patch("main.database.room_crud.RoomManager.get_room_by_sensor_station_id", AsyncMock())

@pytest.fixture
def mock_datetime_now(mocker):
    """Mocks datetime.now() to control the current time in tests."""
    return mocker.patch("main.services.mode_service.datetime")


# --- Testfälle für ModeService.check_night_time (bestehende Tests bleiben) ---

async def test_check_night_time_no_rooms(
    db_session: AsyncSession,
    mock_room_manager_get_all_rooms,
    mock_datetime_now
):
    """
    Tests ModeService.check_night_time when RoomManager.get_all_rooms returns an empty list.
    Verifies that no errors occur and session.add is not called.
    """
    mock_room_manager_get_all_rooms.return_value = []
    mock_datetime_now.now.return_value.time.return_value = time(12, 0) 

    db_session.add = MagicMock()
    await ModeService.check_night_time(db_session)

    mock_room_manager_get_all_rooms.assert_called_once_with(db_session)
    db_session.add.assert_not_called()


async def test_check_night_time_room_not_night_mode_enabled(
    db_session: AsyncSession,
    mock_room_manager_get_all_rooms,
    mock_datetime_now
):
    """
    Tests ModeService.check_night_time with a room where nightModeEnabled is False.
    Verifies that the room's nightModeisNighttime and isMuted flags are not changed
    and session.add is not called for this room.
    """
    room1 = Room(id=1, name="Room1", nightModeEnabled=False, startTime=time(22,0), endTime=time(6,0), nightModeisNighttime=False, isMuted=False)
    mock_room_manager_get_all_rooms.return_value = [room1]
    mock_datetime_now.now.return_value.time.return_value = time(23, 0) 

    db_session.add = MagicMock()
    await ModeService.check_night_time(db_session)

    assert room1.nightModeisNighttime is False
    assert room1.isMuted is False # Sollte auch unverändert sein
    db_session.add.assert_not_called()


async def test_check_night_time_room_missing_times(
    db_session: AsyncSession,
    mock_room_manager_get_all_rooms,
    mock_datetime_now
):
    """
    Tests ModeService.check_night_time with rooms that have nightModeEnabled=True
    but are missing either startTime or endTime.
    Verifies these rooms are skipped and their flags are not changed.
    """
    room_no_start = Room(id=1, name="RoomNoStart", nightModeEnabled=True, startTime=None, endTime=time(6,0), nightModeisNighttime=False, isMuted=True)
    room_no_end = Room(id=2, name="RoomNoEnd", nightModeEnabled=True, startTime=time(22,0), endTime=None, nightModeisNighttime=True, isMuted=False)
    mock_room_manager_get_all_rooms.return_value = [room_no_start, room_no_end]
    mock_datetime_now.now.return_value.time.return_value = time(23, 0)

    db_session.add = MagicMock()
    await ModeService.check_night_time(db_session)

    assert room_no_start.nightModeisNighttime is False
    assert room_no_start.isMuted is True
    assert room_no_end.nightModeisNighttime is True
    assert room_no_end.isMuted is False
    db_session.add.assert_not_called()


@pytest.mark.parametrize("current_time_str, start_time_str, end_time_str, initial_night_flag, initial_mute_flag, expected_night_flag, expected_mute_flag, should_add_be_called", [
    ("10:00:00", "08:00:00", "17:00:00", False, False, True, True, True),   # Enters night window, becomes night, gets muted
    ("18:00:00", "08:00:00", "17:00:00", True, True, False, False, True),   # Exits night window, becomes day, gets unmuted
    ("12:00:00", "08:00:00", "17:00:00", True, True, True, True, False),    # Stays in night window, mute state unchanged
    ("07:00:00", "08:00:00", "17:00:00", False, False, False, False, False),# Stays out of night window, mute state unchanged
    ("23:00:00", "22:00:00", "06:00:00", False, False, True, True, True),   # Spanning midnight: Enters night (before midnight)
    ("03:00:00", "22:00:00", "06:00:00", False, False, True, True, True),   # Spanning midnight: Enters night (after midnight)
    ("07:00:00", "22:00:00", "06:00:00", True, True, False, False, True),   # Spanning midnight: Exits night
])
async def test_check_night_time_various_time_and_mute_scenarios(
    db_session: AsyncSession, mock_room_manager_get_all_rooms, mock_datetime_now,
    current_time_str, start_time_str, end_time_str, initial_night_flag, initial_mute_flag,
    expected_night_flag, expected_mute_flag, should_add_be_called
):
    """
    Tests ModeService.check_night_time with various time scenarios, checking
    both `nightModeisNighttime` and `isMuted` flags.
    """
    current_t = time.fromisoformat(current_time_str)
    start_t = time.fromisoformat(start_time_str)
    end_t = time.fromisoformat(end_time_str)

    room = Room(id=1, name="TestRoom", nightModeEnabled=True, 
                startTime=start_t, endTime=end_t, 
                nightModeisNighttime=initial_night_flag, isMuted=initial_mute_flag)
    
    mock_room_manager_get_all_rooms.return_value = [room]
    mock_datetime_now.now.return_value.time.return_value = current_t

    db_session.add = MagicMock()
    await ModeService.check_night_time(db_session)

    assert room.nightModeisNighttime == expected_night_flag
    assert room.isMuted == expected_mute_flag # Überprüfe auch isMuted
    if should_add_be_called:
        db_session.add.assert_called_once_with(room)
    else:
        db_session.add.assert_not_called()


# --- Testfälle für ModeService.handle_eco_mode_sensor ---

async def test_handle_eco_mode_sensor_room_not_found(db_session: AsyncSession, mock_room_manager_get_room_by_sensor_id):
    """Tests that no action is taken if the room for the sensor is not found."""
    mock_room_manager_get_room_by_sensor_id.return_value = None
    db_session.add = MagicMock()
    await ModeService.handle_eco_mode_sensor(db_session, sensor_station_id=1, is_active=True)
    db_session.add.assert_not_called()

async def test_handle_eco_mode_sensor_eco_disabled(db_session: AsyncSession, mock_room_manager_get_room_by_sensor_id):
    """Tests that no action is taken if ecoMode is disabled for the room."""
    mock_room = Room(id=1, ecoModeEnabled=False, isMuted=False)
    mock_room_manager_get_room_by_sensor_id.return_value = mock_room
    db_session.add = MagicMock()
    await ModeService.handle_eco_mode_sensor(db_session, sensor_station_id=1, is_active=True)
    assert mock_room.isMuted is False # Should not change
    db_session.add.assert_not_called()

async def test_handle_eco_mode_sensor_night_mode_overrides(db_session: AsyncSession, mock_room_manager_get_room_by_sensor_id):
    """Tests that no action is taken by eco mode if night mode is active and it's nighttime."""
    mock_room = Room(id=1, ecoModeEnabled=True, nightModeEnabled=True, nightModeisNighttime=True, isMuted=True)
    mock_room_manager_get_room_by_sensor_id.return_value = mock_room
    db_session.add = MagicMock()
    await ModeService.handle_eco_mode_sensor(db_session, sensor_station_id=1, is_active=True) # Sensor aktiv
    assert mock_room.isMuted is True # Should remain muted due to night mode
    db_session.add.assert_not_called()

@pytest.mark.parametrize("is_sensor_active, initial_mute_state, expected_mute_state, night_is_active_time", [
    (True, True, False, False),  # Sensor active, was muted -> unmuted
    (False, False, True, False), # Sensor inactive, was unmuted -> muted
    (True, False, False, False), # Sensor active, was unmuted -> stays unmuted (no session.add)
    (False, True, True, False),  # Sensor inactive, was muted -> stays muted (no session.add)
    (True, True, False, True),   # Sensor active, night mode enabled but not night time -> unmuted
])
async def test_handle_eco_mode_sensor_updates_mute_state(
    db_session: AsyncSession, mock_room_manager_get_room_by_sensor_id,
    is_sensor_active, initial_mute_state, expected_mute_state, night_is_active_time
):
    """Tests various scenarios of eco mode sensor activity updating the mute state."""
    mock_room = Room(
        id=1, ecoModeEnabled=True, 
        nightModeEnabled=night_is_active_time, # Simuliere, ob Nachtmodus generell an ist
        nightModeisNighttime=False, # Wichtig: Für diesen Test ist es NICHT Nachtzeit
        isMuted=initial_mute_state
    )
    mock_room_manager_get_room_by_sensor_id.return_value = mock_room
    db_session.add = MagicMock()

    await ModeService.handle_eco_mode_sensor(db_session, sensor_station_id=1, is_active=is_sensor_active)

    assert mock_room.isMuted == expected_mute_state
    if initial_mute_state != expected_mute_state: # session.add nur wenn Änderung
        db_session.add.assert_called_once_with(mock_room)
    else:
        db_session.add.assert_not_called()


# --- Testfälle für ModeService.handle_night_mode_button ---

async def test_handle_night_mode_button_room_not_found(db_session: AsyncSession, mock_room_manager_get_room_by_sensor_id):
    """Tests that no action is taken if the room for the sensor is not found."""
    mock_room_manager_get_room_by_sensor_id.return_value = None
    db_session.add = MagicMock()
    await ModeService.handle_night_mode_button(db_session, sensor_station_id=1, is_active=True)
    db_session.add.assert_not_called()

@pytest.mark.parametrize("button_is_active, initial_night_enabled, expected_night_enabled", [
    (True, False, True),  # Button pressed to activate night mode
    (False, True, False), # Button pressed to deactivate night mode
    (True, True, True),   # Button pressed, already active (no change, no session.add)
    (False, False, False),# Button pressed, already inactive (no change, no session.add)
])
async def test_handle_night_mode_button_toggles_state(
    db_session: AsyncSession, mock_room_manager_get_room_by_sensor_id,
    button_is_active, initial_night_enabled, expected_night_enabled
):
    """Tests that the night mode button correctly toggles the room's nightModeEnabled state."""
    mock_room = Room(id=1, name="NightModeButtonRoom", nightModeEnabled=initial_night_enabled)
    mock_room_manager_get_room_by_sensor_id.return_value = mock_room
    db_session.add = MagicMock()

    await ModeService.handle_night_mode_button(db_session, sensor_station_id=1, is_active=button_is_active)

    assert mock_room.nightModeEnabled == expected_night_enabled
    if initial_night_enabled != expected_night_enabled:
        db_session.add.assert_called_once_with(mock_room)
    else:
        db_session.add.assert_not_called()
    