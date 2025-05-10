# tests/tests_db_model_relations/test_database_helpers.py
"""Unit tests for database helper functions in main.database.database_helpers."""

import pytest
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Optional 
from unittest.mock import AsyncMock, call

from main.database.database_helpers import (
    get_statefile,
    get_statefile_field,
    get_webapp_port_generated_id,
    set_statefile_field,
    get_next_song_in_playlist,
    get_cluster_playlist_id # NEUER IMPORT
)
# Importiere alle Modelle, die wir für Testdaten brauchen
from main.models import StateFile, Song, Playlist, Cluster # Cluster hinzugefügt

pytestmark = pytest.mark.asyncio


async def test_get_statefile_exists(db_session: AsyncSession):
    """Test `get_statefile` when StateFile (ID 1) exists (created by conftest.py fixture)."""
    state = await get_statefile(db_session)
    assert state is not None
    assert state.id == 1
    assert state.web_server_address == "127.0.0.1"
    assert state.web_server_port == 8000
    assert state.webapp_assigned_device_id == "test-pi-fixture-123"


async def test_get_statefile_field_exists(db_session: AsyncSession):
    """Test `get_statefile_field` for existing fields."""
    address = await get_statefile_field(db_session, "web_server_address")
    port = await get_statefile_field(db_session, "web_server_port")
    device_id = await get_statefile_field(db_session, "webapp_assigned_device_id")

    assert address == "127.0.0.1"
    assert port == 8000
    assert device_id == "test-pi-fixture-123"


async def test_get_webapp_port_generated_id_success(db_session: AsyncSession):
    """Test `get_webapp_port_generated_id` when StateFile exists."""
    address, port, dev_id = await get_webapp_port_generated_id(db_session)
    assert address == "127.0.0.1"
    assert port == 8000
    assert dev_id == "test-pi-fixture-123"


async def test_set_statefile_field_success(db_session: AsyncSession):
    """Test `set_statefile_field` successfully stages an update (helper does not commit)."""
    new_address = "192.168.0.100"
    state_before = await db_session.get(StateFile, 1)
    assert state_before is not None
    original_address = state_before.web_server_address # Speichere den Originalwert

    success = await set_statefile_field(db_session, "web_server_address", new_address)
    assert success is True

    # Verify change is in session but not yet committed (if possible, or just commit and check)
    # For simplicity, we'll commit here in the test to verify the DB state.
    await db_session.commit()

    updated_state = await db_session.get(StateFile, 1) # Re-fetch after commit
    assert updated_state.web_server_address == new_address

    # Optional: Set back to original for other tests, though rollback should handle it
    # await set_statefile_field(db_session, "web_server_address", original_address)
    # await db_session.commit()


async def test_set_statefile_field_invalid_field(db_session: AsyncSession):
    """Test `set_statefile_field` returns False for a non-existent field."""
    success = await set_statefile_field(db_session, "this_field_does_not_exist", "some_value")
    assert success is False


# --- Tests für get_cluster_playlist_id ---

async def test_get_cluster_playlist_id_no_statefile_or_cluster_id(db_session: AsyncSession, mocker):
    """Test get_cluster_playlist_id when StateFile or its cluster_id is missing."""
    # Szenario 1: StateFile existiert nicht (überschreibe Fixture-Verhalten für diesen Test)
    mocker.patch("main.database.database_helpers.get_statefile", return_value=None)
    playlist_id = await get_cluster_playlist_id(db_session, 1)
    assert playlist_id is None

    # Szenario 2: StateFile existiert, aber cluster_id ist None
    mock_state_no_cluster = StateFile(id=1, cluster_id=None)
    mocker.patch("main.database.database_helpers.get_statefile", return_value=mock_state_no_cluster)
    playlist_id = await get_cluster_playlist_id(db_session, 1)
    assert playlist_id is None


async def test_get_cluster_playlist_id_cluster_not_found(db_session: AsyncSession, mocker):
    """Test get_cluster_playlist_id when the Cluster ID from StateFile does not exist."""
    # StateFile hat eine cluster_id
    mock_state_with_cluster_id = StateFile(id=1, cluster_id=999) # 999 existiert nicht
    mocker.patch("main.database.database_helpers.get_statefile", return_value=mock_state_with_cluster_id)
    
    # session.get(Cluster, 999) soll None zurückgeben
    mocker.patch.object(db_session, 'get', AsyncMock(return_value=None))
    
    playlist_id = await get_cluster_playlist_id(db_session, 1)
    assert playlist_id is None
    db_session.get.assert_called_once_with(Cluster, 999) # Prüfe, ob versucht wurde, den Cluster zu laden


async def test_get_cluster_playlist_id_success(db_session: AsyncSession, mocker):
    """Test get_cluster_playlist_id successfully retrieves playlist1_id and playlist2_id."""
    state_cluster_id = 50
    p1_id = 101
    p2_id = 102

    mock_state = StateFile(id=1, cluster_id=state_cluster_id)
    mock_cluster = Cluster(id=state_cluster_id, playlist1_id=p1_id, playlist2_id=p2_id)

    # Mock get_statefile
    mocker.patch("main.database.database_helpers.get_statefile", return_value=mock_state)
    
    # Mock session.get, um den mock_cluster zurückzugeben, wenn Cluster geladen wird
    async def mock_session_get(model_class, pk_id):
        if model_class == Cluster and pk_id == state_cluster_id:
            return mock_cluster
        return None # Für andere session.get Aufrufe
    mocker.patch.object(db_session, 'get', side_effect=mock_session_get)

    # Test für Playlist 1
    playlist1_id_result = await get_cluster_playlist_id(db_session, 1)
    assert playlist1_id_result == p1_id

    # Test für Playlist 2
    playlist2_id_result = await get_cluster_playlist_id(db_session, 2)
    assert playlist2_id_result == p2_id

    # Test für ungültige Nummer
    invalid_result = await get_cluster_playlist_id(db_session, 3)
    assert invalid_result is None


# --- Tests für get_next_song_in_playlist (Annahmen anpassen) ---

async def test_get_next_song_no_current_playlist_id_in_state(db_session: AsyncSession):
    """Test get_next_song if no 'currently_running_playlist_id' is set in StateFile."""
    state = await db_session.get(StateFile, 1)
    assert state is not None
    state.currently_running_playlist_id = None # Stelle sicher, dass es None ist
    db_session.add(state)
    await db_session.commit() # Commit, damit der Helper den Wert liest

    next_song = await get_next_song_in_playlist(db_session)
    assert next_song is None


async def test_get_next_song_empty_playlist(db_session: AsyncSession):
    """Test get_next_song if the current playlist is set but contains no songs."""
    playlist_id_for_test = 10
    
    # Erstelle eine leere Playlist (nur zu Demozwecken, normal nicht nötig, da Queries None liefern)
    empty_playlist = Playlist(id=playlist_id_for_test, title="Empty Testlist")
    db_session.add(empty_playlist)

    state = await db_session.get(StateFile, 1)
    assert state is not None
    state.currently_running_playlist_id = playlist_id_for_test
    state.currently_running_song_id = None # Start einer leeren Playlist
    db_session.add(state)
    await db_session.commit()

    next_song = await get_next_song_in_playlist(db_session)
    assert next_song is None
    
    # Überprüfe, ob der StateFile korrekt auf "kein Song" gesetzt wurde
    state_after = await db_session.get(StateFile, 1)
    assert state_after.currently_running_song_id is None


async def test_get_next_song_progression_and_wrap_around(db_session: AsyncSession):
    """
    Test song progression and wrap-around logic of get_next_song_in_playlist.
    Relies on song_id for ordering.
    Assumes get_next_song_in_playlist stages StateFile.currently_running_song_id update.
    """
    playlist_id_for_test = 10
    # Erstelle Songs, die zur selben playlist_id gehören (für die vereinfachte Query)
    song1 = Song(song_id=101, song_name="S1", playlist_id=playlist_id_for_test)
    song2 = Song(song_id=102, song_name="S2", playlist_id=playlist_id_for_test)
    song3 = Song(song_id=103, song_name="S3", playlist_id=playlist_id_for_test)
    db_session.add_all([song1, song2, song3])

    state = await db_session.get(StateFile, 1)
    assert state is not None
    state.currently_running_playlist_id = playlist_id_for_test
    state.currently_running_song_id = song1.song_id # Start mit Song 1
    db_session.add(state)
    await db_session.commit() # Setup committen

    # ACT & ASSERT 1: S1 -> S2
    async with db_session.begin_nested(): # Eigene Transaktion für den Helper-Aufruf + Prüfung
        next_s_obj = await get_next_song_in_playlist(db_session)
        # get_next_song_in_playlist hat set_statefile_field aufgerufen, was nicht committet.
        # Der äußere Test-Commit (falls vorhanden) oder der session.begin() des Aufrufers ist dafür zuständig.
        # Hier prüfen wir den Rückgabewert und den gestageten Zustand.
        assert next_s_obj is not None
        assert next_s_obj.song_id == song2.song_id
        

    # Um es einfacher zu testen, committen wir nach jedem Aufruf und laden neu.
    await db_session.commit() # Commit nach dem ersten get_next_song
    state_after_1 = await db_session.get(StateFile, 1)
    assert state_after_1.currently_running_song_id == song2.song_id


    # ACT & ASSERT 2: S2 -> S3
    next_s_obj = await get_next_song_in_playlist(db_session)
    assert next_s_obj is not None
    assert next_s_obj.song_id == song3.song_id
    await db_session.commit()
    state_after_2 = await db_session.get(StateFile, 1)
    assert state_after_2.currently_running_song_id == song3.song_id

    # ACT & ASSERT 3: S3 -> S1 (wrap around)
    next_s_obj = await get_next_song_in_playlist(db_session)
    assert next_s_obj is not None
    assert next_s_obj.song_id == song1.song_id
    await db_session.commit()
    state_after_3 = await db_session.get(StateFile, 1)
    assert state_after_3.currently_running_song_id == song1.song_id