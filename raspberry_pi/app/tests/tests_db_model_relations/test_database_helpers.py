import pytest
from sqlalchemy.ext.asyncio import AsyncSession

from main.database.database_helpers import (
    get_statefile,
    get_statefile_field,
    get_webapp_port_generated_id,
    set_statefile_field,
    get_next_song_in_playlist
)
from main.models import StateFile, Song 

pytestmark = pytest.mark.asyncio


async def test_get_statefile_exists(db_session: AsyncSession):
    """
    Test `get_statefile` when a StateFile with ID 1 exists.
    Assumes `db_session` fixture (via conftest.py) has pre-populated StateFile.
    """
    state = await get_statefile(db_session)
    assert state is not None
    assert state.id == 1
    assert state.web_server_address == "127.0.0.1"
    assert state.web_server_port == 8000
    assert state.webapp_assigned_device_id == "test-pi-fixture-123"


async def test_get_statefile_field_exists(db_session: AsyncSession):
    """
    Test `get_statefile_field` for retrieving existing fields from StateFile.
    Assumes `db_session` fixture has pre-populated StateFile.
    """
    address = await get_statefile_field(db_session, "web_server_address")
    port = await get_statefile_field(db_session, "web_server_port")
    device_id = await get_statefile_field(db_session, "webapp_assigned_device_id")

    assert address == "127.0.0.1"
    assert port == 8000
    assert device_id == "test-pi-fixture-123"


async def test_get_webapp_port_generated_id_success(db_session: AsyncSession):
    """
    Test `get_webapp_port_generated_id` when StateFile exists and contains data.
    Assumes `db_session` fixture has pre-populated StateFile.
    """
    address, port, dev_id = await get_webapp_port_generated_id(db_session)
    assert address == "127.0.0.1"
    assert port == 8000
    assert dev_id == "test-pi-fixture-123"


async def test_set_statefile_field_success(db_session: AsyncSession):
    """
    Test `set_statefile_field` successfully stages an update for an existing field.
    The helper function itself should not commit.
    """
    new_address = "192.168.0.100"
    state_before = await db_session.get(StateFile, 1)
    assert state_before is not None # Ensure StateFile exists from fixture
    assert state_before.web_server_address == "127.0.0.1"

    success = await set_statefile_field(db_session, "web_server_address", new_address)
    assert success is True

    # To verify the change, we must commit the session within the test,
    # as the helper function does not commit.
    await db_session.commit()

    # Re-fetch or refresh to see the committed change
    # db_session.expire(state_before) # Or expire the specific instance
    updated_state = await db_session.get(StateFile, 1)
    assert updated_state.web_server_address == new_address


async def test_set_statefile_field_invalid_field(db_session: AsyncSession):
    """
    Test `set_statefile_field` when attempting to set a non-existent field.
    The function should detect this (if `hasattr` check is implemented) and return False.
    """
    success = await set_statefile_field(db_session, "this_field_does_not_exist", "some_value")
    assert success is False # Assumes set_statefile_field checks hasattr and returns False


async def test_get_next_song_no_current_song_or_playlist(db_session: AsyncSession):
    """
    Test `get_next_song_in_playlist` when current song or playlist IDs are not set.
    It should return None if crucial IDs are missing in StateFile.
    """
    state = await db_session.get(StateFile, 1)
    assert state is not None
    state.currently_running_song_id = None
    state.currently_running_playlist_id = None
    db_session.add(state) # Ensure change is staged
    await db_session.commit() # Commit change to StateFile for this test

    next_song = await get_next_song_in_playlist(db_session)
    assert next_song is None


async def test_get_next_song_simple_progression(db_session: AsyncSession):
    """
    Test `get_next_song_in_playlist` for basic song progression and wrap-around.
    Relies on `song_id` for ordering as per current implementation.
    `set_statefile_field` (called internally) is assumed to commit for StateFile updates.
    """
    playlist_id_for_test = 10
    song1 = Song(song_id=101, song_name="Song Alpha", playlist_id=playlist_id_for_test)
    song2 = Song(song_id=102, song_name="Song Beta", playlist_id=playlist_id_for_test)
    song3 = Song(song_id=103, song_name="Song Gamma", playlist_id=playlist_id_for_test)
    db_session.add_all([song1, song2, song3])

    state = await db_session.get(StateFile, 1)
    assert state is not None
    state.currently_running_playlist_id = playlist_id_for_test
    state.currently_running_song_id = song1.song_id
    db_session.add(state)
    await db_session.commit()

    # First call: S1 -> S2
    next_s = await get_next_song_in_playlist(db_session)
    assert next_s is not None
    assert next_s.song_id == song2.song_id
    state_after_1 = await db_session.get(StateFile, 1) # Re-fetch state to see update
    assert state_after_1.currently_running_song_id == song2.song_id

    # Second call: S2 -> S3
    next_s = await get_next_song_in_playlist(db_session)
    assert next_s is not None
    assert next_s.song_id == song3.song_id
    state_after_2 = await db_session.get(StateFile, 1)
    assert state_after_2.currently_running_song_id == song3.song_id

    # Third call: S3 -> S1 (wrap around)
    next_s = await get_next_song_in_playlist(db_session)
    assert next_s is not None
    assert next_s.song_id == song1.song_id
    state_after_3 = await db_session.get(StateFile, 1)
    assert state_after_3.currently_running_song_id == song1.song_id