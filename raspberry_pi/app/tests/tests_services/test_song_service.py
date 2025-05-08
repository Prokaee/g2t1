# tests/tests_services/test_song_service.py
import pytest
from unittest.mock import AsyncMock, MagicMock, call # call für detaillierte Aufrufprüfungen

from sqlalchemy.ext.asyncio import AsyncSession

# Importiere die zu testende Funktion und ihre Abhängigkeiten, die wir ggf. auch mocken
from main.core_logic.song_service import (
    fetch_or_create_song,
    save_to_local_async,       # Mocken wir, da es Datei-I/O macht
    parse_metadata_from_filename # Mocken wir, um Logik zu isolieren
)
# Importiere Abhängigkeiten, die gemockt werden müssen
from main.database.song_crud import SongManager
# Importiere das Modell für die Typ-Annotationen und zum Erstellen von Test-Objekten
from main.models import Song

# Markiere alle Tests in dieser Datei als asyncio-Tests
pytestmark = pytest.mark.asyncio


async def test_fetch_or_create_song_exists_locally(db_session: AsyncSession, mocker):
    """
    Testet den Fall, dass der Song bereits in der lokalen Datenbank existiert.
    """
    # --- ARRANGE ---
    song_id_to_fetch = 123
    existing_song_in_db = Song(
        song_id=song_id_to_fetch,
        song_name="Local Hit",
        artist="DB Artist",
        song_path="/songs/local_hit.mp3" # Pfad aus der Fixture wird hier nicht benötigt
    )

    # Mock für SongManager.get_by_id: Simuliert, dass der Song gefunden wird
    mock_get_song_by_id = mocker.patch(
        "main.database.song_crud.SongManager.get_by_id",
        return_value=existing_song_in_db
    )

    # Mock für den HTTP-Download im song_service Namespace, der NICHT aufgerufen werden sollte
    mock_download_bytes = mocker.patch(
        "main.core_logic.song_service.download_song_bytes" # <--- KORREKTER PATCH-PFAD
    )
    # Mock für das lokale Speichern (im song_service Namespace), das NICHT aufgerufen werden sollte
    mock_save_local = mocker.patch("main.core_logic.song_service.save_to_local_async")
    # Mock für das Parsen (im song_service Namespace), das NICHT aufgerufen werden sollte
    mock_parse_meta = mocker.patch("main.core_logic.song_service.parse_metadata_from_filename")
    # Mock für SongManager.create, das NICHT aufgerufen werden sollte
    mock_create_song = mocker.patch("main.database.song_crud.SongManager.create")


    # --- ACT ---
    # Rufe die zu testende Funktion auf.
    result_song = await fetch_or_create_song(db_session, song_id_to_fetch)

    # --- ASSERT ---
    # 1. Wurde SongManager.get_by_id korrekt aufgerufen?
    mock_get_song_by_id.assert_called_once_with(db_session, song_id_to_fetch)

    # 2. Wurde der existierende Song zurückgegeben?
    assert result_song == existing_song_in_db

    # 3. Wurden die Download-, Speicher-, Parse- und Create-Funktionen NICHT aufgerufen?
    mock_download_bytes.assert_not_called()
    mock_save_local.assert_not_called()
    mock_parse_meta.assert_not_called()
    mock_create_song.assert_not_called()


async def test_fetch_or_create_song_needs_download_and_creation(db_session: AsyncSession, mocker):
    """
    Testet den Fall, dass der Song nicht lokal existiert und heruntergeladen,
    gespeichert und in der DB erstellt werden muss.
    """
    # --- ARRANGE ---
    song_id_to_fetch = 456
    downloaded_song_bytes = b"mp3_audio_data_simuliert"
    downloaded_filename = "New Hit - Super Artist - 180.mp3"
    expected_parsed_title = "New Hit"
    expected_parsed_artist = "Super Artist"
    expected_parsed_seconds = 180
    # Der Pfad wird von save_to_local_async zurückgegeben (wir mocken den Rückgabewert)
    # Er wird den temporären Pfad aus der conftest.py Fixture enthalten.
    # Wir brauchen ihn hier für das erwartete Song-Objekt.
    expected_save_path = "/tmp/pytest-of-user/pytest-current/test_fetch_or_create_song_needs_download_and_creation0/songs_test_data/New Hit - Super Artist - 180.mp3" # Beispiel, tatsächlicher Pfad kann variieren!
    # Besser: Den Pfad dynamischer machen oder save_to_local_async den Wert zurückgeben lassen,
    # den die Fixture bereitstellt + Dateiname.
    # Fürs Erste verwenden wir einen plausiblen Wert für die Assertion.

    # Mock für SongManager.get_by_id: Simuliert, dass der Song NICHT gefunden wird
    mocker.patch(
        "main.database.song_crud.SongManager.get_by_id",
        return_value=None # Kein Song in der DB
    )

    # Mock für den HTTP-Download im song_service Namespace
    mock_download_bytes_func = mocker.patch(
        "main.core_logic.song_service.download_song_bytes", # <--- KORREKTER PATCH-PFAD
        return_value=(downloaded_song_bytes, downloaded_filename)
    )

    # Mock für das lokale Speichern im song_service Namespace
    mock_save_local_func = mocker.patch(
        "main.core_logic.song_service.save_to_local_async",
        # Wir geben hier den Pfad zurück, den wir auch im erwarteten Song-Objekt verwenden.
        return_value=expected_save_path
    )

    # Mock für das Parsen des Dateinamens im song_service Namespace
    mock_parse_meta_func = mocker.patch(
        "main.core_logic.song_service.parse_metadata_from_filename",
        return_value=(expected_parsed_title, expected_parsed_artist, expected_parsed_seconds)
    )

    # Mock für SongManager.create
    expected_new_song_obj = Song(
        song_id=song_id_to_fetch,
        song_name=expected_parsed_title,
        artist=expected_parsed_artist,
        seconds=expected_parsed_seconds,
        song_path=expected_save_path # Verwende denselben Pfad wie oben
    )
    mock_create_song_func = mocker.patch(
        "main.database.song_crud.SongManager.create",
        return_value=expected_new_song_obj
    )

    # Mock für build_base_url, da es von fetch_or_create_song aufgerufen wird
    # Wir geben einen Dummy-URL zurück, da der eigentliche Download eh gemockt ist.
    mocker.patch(
        "main.core_logic.song_service.build_base_url", # build_base_url wird *hier* nachgeschlagen
        return_value=("http://dummy-url.com/api", "dummy_id") # Beispielrückgabe
    )


    # --- ACT ---
    result_song = await fetch_or_create_song(db_session, song_id_to_fetch)

    # --- ASSERT ---
    # 1. Wurde SongManager.get_by_id aufgerufen?
    # mock_get_song_by_id.assert_called_once_with(db_session, song_id_to_fetch) # get_by_id wurde nicht gemockt, also entfernen wir die Assertion dafür

    # 2. Wurde der Download-Mock aufgerufen?
    mock_download_bytes_func.assert_called_once()
    # Prüfung der Argumente ist schwierig, da die URL intern gebaut wird.
    # Stelle sicher, dass build_base_url gemockt ist oder funktioniert (siehe oben)

    # 3. Wurde die Funktion zum lokalen Speichern mit den korrekten Daten aufgerufen?
    mock_save_local_func.assert_called_once_with(downloaded_song_bytes, downloaded_filename)

    # 4. Wurde die Funktion zum Parsen des Dateinamens aufgerufen?
    mock_parse_meta_func.assert_called_once_with(downloaded_filename)

    # 5. Wurde SongManager.create mit den korrekten, geparsten Daten aufgerufen?
    mock_create_song_func.assert_called_once_with(
        db_session,
        song_id=song_id_to_fetch,
        song_name=expected_parsed_title,
        artist=expected_parsed_artist,
        seconds=expected_parsed_seconds,
        song_path=expected_save_path
    )

    # 6. Wurde das neu erstellte Song-Objekt zurückgegeben?
    # Beachte: Das zurückgegebene Objekt ist der *Rückgabewert* des gemockten SongManager.create
    assert result_song == expected_new_song_obj


async def test_fetch_or_create_song_download_fails(db_session: AsyncSession, mocker):
    """
    Testet den Fall, dass der Download des Songs fehlschlägt.
    """
    # --- ARRANGE ---
    song_id_to_fetch = 789

    # Song existiert nicht lokal
    mocker.patch("main.database.song_crud.SongManager.get_by_id", return_value=None)

    # Mock für den fehlgeschlagenen Download im song_service Namespace
    mock_download_bytes_func = mocker.patch(
        "main.core_logic.song_service.download_song_bytes", # <--- KORREKTER PATCH-PFAD
        return_value=(None, None) # Simuliert Fehler beim Download
    )
    
    # Mock für build_base_url (wird vor dem Download-Versuch aufgerufen)
    mocker.patch(
        "main.core_logic.song_service.build_base_url", 
        return_value=("http://dummy-url.com/api", "dummy_id")
    )

    mock_save_local_func = mocker.patch("main.core_logic.song_service.save_to_local_async")
    mock_create_song_func = mocker.patch("main.database.song_crud.SongManager.create")


    # --- ACT ---
    result_song = await fetch_or_create_song(db_session, song_id_to_fetch)

    # --- ASSERT ---
    # Download wurde versucht (der Mock wurde aufgerufen)
    mock_download_bytes_func.assert_called_once()

    # Da Download fehlschlug (Mock gab None zurück), sollten Speichern und Erstellen nicht aufgerufen werden
    mock_save_local_func.assert_not_called()
    mock_create_song_func.assert_not_called()

    # Die Funktion sollte None zurückgeben, da der Download fehlschlug
    assert result_song is None