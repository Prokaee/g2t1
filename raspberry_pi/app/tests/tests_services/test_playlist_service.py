# tests/tests_services/test_playlist_service.py
import pytest
from unittest.mock import AsyncMock, MagicMock, call 

from sqlalchemy.ext.asyncio import AsyncSession

# Importiere die zu testenden Klassen/Funktionen
from main.core_logic.playlist_service import PlaylistService
# Importiere die Funktion, die vom PlaylistService aufgerufen und gemockt wird
# (Importieren für Typ-Hinweise etc., aber Patch zielt auf den Ort des Aufrufs)
# from main.core_logic.song_service import fetch_or_create_song 

# Importiere deine Modelle für die Erstellung von Mock-Daten und Typ-Annotationen
from main.models import Playlist, Song

# Markiere alle Tests in dieser Datei als asyncio-Tests
pytestmark = pytest.mark.asyncio


async def test_process_new_playlist_with_new_songs(db_session: AsyncSession, mocker):
    """
    Testet das Erstellen einer neuen Playlist mit neuen Songs.
    Verwendet den "Replace All"-Ansatz.
    """
    # --- ARRANGE ---
    playlist_id_from_backend = 101
    playlist_title = "Rock Classics"
    song1_id = 201
    song2_id = 202

    notification_data = {
        "playlist_id": playlist_id_from_backend,
        "title": playlist_title,
        "songs": [ 
            {"song_id": song1_id, "position": 1},
            {"song_id": song2_id, "position": 2},
        ],
    }

    # Mock für PlaylistManager.get_or_create:
    mock_playlist_being_processed = Playlist(id=playlist_id_from_backend, title=playlist_title)
    mock_playlist_being_processed.songs = [] 

    mock_get_or_create_playlist = mocker.patch(
        "main.database.playlist_crud.PlaylistManager.get_or_create",
        return_value=mock_playlist_being_processed
    )

    # Mock für song_service.fetch_or_create_song:
    mock_song_obj1 = Song(song_id=song1_id, song_name="Highway to Code", artist="Dev/AC")
    mock_song_obj2 = Song(song_id=song2_id, song_name="Stairway to Debugging", artist="Led Coder")

    # Patch fetch_or_create_song dort, wo PlaylistService es aufruft!
    mock_fetch_song_func = mocker.patch(
        "main.core_logic.playlist_service.fetch_or_create_song", # <--- Korrekter Patch-Pfad
        side_effect=[mock_song_obj1, mock_song_obj2]
    )
    
    # Mock session.refresh (wird im Service aufgerufen)
    mocker.patch.object(db_session, 'refresh', AsyncMock())
    
    # KEIN Mock für build_base_url hier!


    # --- ACT ---
    await PlaylistService.process_playlist_update_from_backend(db_session, notification_data)

    # --- ASSERT ---
    mock_get_or_create_playlist.assert_called_once_with(
        db_session,
        playlist_id=playlist_id_from_backend,
        defaults={"title": playlist_title}
    )

    # Prüfe, ob der Mock für fetch_or_create_song aufgerufen wurde
    assert mock_fetch_song_func.call_count == 2
    expected_fetch_song_calls = [
        call(db_session, song1_id), 
        call(db_session, song2_id),
    ]
    mock_fetch_song_func.assert_has_calls(expected_fetch_song_calls, any_order=False)

    # Prüfe das Ergebnis der Zuweisung im Service
    assert len(mock_playlist_being_processed.songs) == 2
    assert mock_playlist_being_processed.songs[0] == mock_song_obj1
    assert mock_playlist_being_processed.songs[1] == mock_song_obj2


async def test_process_playlist_update_remove_and_add_songs(db_session: AsyncSession, mocker):
    """
    Testet die Aktualisierung einer Playlist: Ein Song wird entfernt, einer bleibt, einer kommt neu hinzu.
    Verwendet den "Replace All"-Ansatz.
    """
    # --- ARRANGE ---
    playlist_id_from_backend = 102
    playlist_title = "Mixed Feelings Playlist"

    existing_song_to_be_removed = Song(song_id=301, song_name="Yesterday's Code")
    existing_song_to_be_kept = Song(song_id=302, song_name="Refactored Dreams")
    new_song_to_be_added = Song(song_id=303, song_name="Future Bugs")

    mock_playlist_being_processed = Playlist(id=playlist_id_from_backend, title=playlist_title)
    mock_playlist_being_processed.songs = [existing_song_to_be_removed, existing_song_to_be_kept] # Alter Zustand

    mocker.patch(
        "main.database.playlist_crud.PlaylistManager.get_or_create",
        return_value=mock_playlist_being_processed
    )
    mocker.patch.object(db_session, 'refresh', AsyncMock()) 

    notification_data = {
        "playlist_id": playlist_id_from_backend,
        "title": playlist_title,
        "songs": [ # Neuer Zustand vom Backend
            {"song_id": new_song_to_be_added.song_id, "position": 1},
            {"song_id": existing_song_to_be_kept.song_id, "position": 2},
        ],
    }

    # Mock fetch_or_create_song dort, wo PlaylistService es aufruft!
    mock_fetch_song_func = mocker.patch(
        "main.core_logic.playlist_service.fetch_or_create_song", # <--- Korrekter Patch-Pfad
        side_effect=[new_song_to_be_added, existing_song_to_be_kept] 
    )
    
    # KEIN Mock für build_base_url hier!

    # --- ACT ---
    await PlaylistService.process_playlist_update_from_backend(db_session, notification_data)

    # --- ASSERT ---
    assert mock_fetch_song_func.call_count == 2
    expected_fetch_song_calls = [
        call(db_session, new_song_to_be_added.song_id),
        call(db_session, existing_song_to_be_kept.song_id),
    ]
    mock_fetch_song_func.assert_has_calls(expected_fetch_song_calls, any_order=False)

    # Prüfe den neuen Zustand der Playlist-Songs
    assert len(mock_playlist_being_processed.songs) == 2
    assert mock_playlist_being_processed.songs[0] == new_song_to_be_added
    assert mock_playlist_being_processed.songs[1] == existing_song_to_be_kept
    assert existing_song_to_be_removed not in mock_playlist_being_processed.songs


async def test_process_empty_song_list_clears_playlist(db_session: AsyncSession, mocker):
    """
    Testet, ob eine leere Song-Liste vom Backend die Playlist leert.
    """
    # --- ARRANGE ---
    playlist_id_from_backend = 103
    playlist_title = "Silence is Golden"

    existing_song1 = Song(song_id=401, song_name="Noise1")
    existing_song2 = Song(song_id=402, song_name="Noise2")

    mock_playlist_being_processed = Playlist(id=playlist_id_from_backend, title=playlist_title)
    mock_playlist_being_processed.songs = [existing_song1, existing_song2] # Playlist ist nicht leer

    mocker.patch(
        "main.database.playlist_crud.PlaylistManager.get_or_create",
        return_value=mock_playlist_being_processed
    )
    mocker.patch.object(db_session, 'refresh', AsyncMock())

    notification_data = {
        "playlist_id": playlist_id_from_backend,
        "title": playlist_title,
        "songs": [], # Leere Liste!
    }

    # Mock fetch_or_create_song dort, wo PlaylistService es aufruft!
    mock_fetch_song_func = mocker.patch(
        "main.core_logic.playlist_service.fetch_or_create_song" # <--- Korrekter Patch-Pfad
    )
    
    # KEIN Mock für build_base_url hier!

    # --- ACT ---
    await PlaylistService.process_playlist_update_from_backend(db_session, notification_data)

    # --- ASSERT ---
    mock_fetch_song_func.assert_not_called() 
    assert len(mock_playlist_being_processed.songs) == 0
    assert not mock_playlist_being_processed.songs 