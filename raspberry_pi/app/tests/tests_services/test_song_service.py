# tests/tests_services/test_song_service.py
"""Tests for the song service logic, particularly fetch_or_create_song."""

import pytest
from unittest.mock import AsyncMock, MagicMock, call

from sqlalchemy.ext.asyncio import AsyncSession

from main.core_logic.song_service import fetch_or_create_song
from main.database.song_crud import SongManager
from main.models import Song

pytestmark = pytest.mark.asyncio


async def test_fetch_or_create_song_exists_locally(db_session: AsyncSession, mocker):
    """Test fetch_or_create_song when the song already exists locally."""
    song_id_to_fetch = 123
    existing_song_in_db = Song(
        song_id=song_id_to_fetch,
        song_name="Local Hit",
        artist="DB Artist",
        song_path="/songs/local_hit.mp3"
    )

    mock_get_song_by_id = mocker.patch(
        "main.database.song_crud.SongManager.get_by_id",
        return_value=existing_song_in_db
    )

    mock_download_bytes = mocker.patch("main.core_logic.song_service.download_song_bytes")
    mock_save_local = mocker.patch("main.core_logic.song_service.save_to_local_async")
    mock_parse_meta = mocker.patch("main.core_logic.song_service.parse_metadata_from_filename")
    mock_create_song = mocker.patch("main.database.song_crud.SongManager.create")

    result_song = await fetch_or_create_song(db_session, song_id_to_fetch)

    mock_get_song_by_id.assert_called_once_with(db_session, song_id_to_fetch)
    assert result_song == existing_song_in_db
    mock_download_bytes.assert_not_called()
    mock_save_local.assert_not_called()
    mock_parse_meta.assert_not_called()
    mock_create_song.assert_not_called()


async def test_fetch_or_create_song_needs_download_and_creation(db_session: AsyncSession, mocker):
    """Test fetch_or_create_song when song must be downloaded and created."""
    song_id_to_fetch = 456
    downloaded_song_bytes = b"mp3_audio_data_simulated"
    downloaded_filename = "New Hit - Super Artist - 180.mp3"
    expected_parsed_title = "New Hit"
    expected_parsed_artist = "Super Artist"
    expected_parsed_seconds = 180
    expected_save_path = "/tmp/pytest-of-user/pytest-current/test_needs_download0/songs_test_data/New Hit - Super Artist - 180.mp3" # Example path

    mocker.patch(
        "main.database.song_crud.SongManager.get_by_id",
        return_value=None
    )

    mock_download_bytes_func = mocker.patch(
        "main.core_logic.song_service.download_song_bytes",
        return_value=(downloaded_song_bytes, downloaded_filename)
    )

    mock_save_local_func = mocker.patch(
        "main.core_logic.song_service.save_to_local_async",
        return_value=expected_save_path
    )

    mock_parse_meta_func = mocker.patch(
        "main.core_logic.song_service.parse_metadata_from_filename",
        return_value=(expected_parsed_title, expected_parsed_artist, expected_parsed_seconds)
    )

    expected_new_song_obj = Song(
        song_id=song_id_to_fetch, song_name=expected_parsed_title, artist=expected_parsed_artist,
        seconds=expected_parsed_seconds, song_path=expected_save_path
    )
    mock_create_song_func = mocker.patch(
        "main.database.song_crud.SongManager.create",
        return_value=expected_new_song_obj
    )

    mocker.patch(
        "main.core_logic.song_service.build_base_url",
        return_value=("http://dummy-url.com/api", "dummy_id")
    )

    result_song = await fetch_or_create_song(db_session, song_id_to_fetch)

    mock_download_bytes_func.assert_called_once()
    mock_save_local_func.assert_called_once_with(downloaded_song_bytes, downloaded_filename)
    mock_parse_meta_func.assert_called_once_with(downloaded_filename)
    mock_create_song_func.assert_called_once_with(
        db_session, song_id=song_id_to_fetch, song_name=expected_parsed_title,
        artist=expected_parsed_artist, seconds=expected_parsed_seconds, song_path=expected_save_path
    )
    assert result_song == expected_new_song_obj


async def test_fetch_or_create_song_download_fails(db_session: AsyncSession, mocker):
    """Test fetch_or_create_song when the song download fails."""
    song_id_to_fetch = 789

    mocker.patch("main.database.song_crud.SongManager.get_by_id", return_value=None)

    mock_download_bytes_func = mocker.patch(
        "main.core_logic.song_service.download_song_bytes",
        return_value=(None, None)
    )

    mocker.patch(
        "main.core_logic.song_service.build_base_url",
        return_value=("http://dummy-url.com/api", "dummy_id")
    )

    mock_save_local_func = mocker.patch("main.core_logic.song_service.save_to_local_async")
    mock_create_song_func = mocker.patch("main.database.song_crud.SongManager.create")

    result_song = await fetch_or_create_song(db_session, song_id_to_fetch)

    mock_download_bytes_func.assert_called_once()
    mock_save_local_func.assert_not_called()
    mock_create_song_func.assert_not_called()
    assert result_song is None