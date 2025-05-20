import pytest
from unittest.mock import AsyncMock, MagicMock, call, patch
import os
from pathlib import Path
from typing import Optional, Tuple

from sqlalchemy.ext.asyncio import AsyncSession

from main.services.song_service import (
    fetch_or_create_song,
    SONG_DIRECTORY 
)
from main.models import Song 

pytestmark = pytest.mark.asyncio


@pytest.fixture
def mock_song_manager_get_by_id(mocker):
    """
    Provides a mock for the SongManager.get_by_id static method.
    This is used by fetch_or_create_song to check for existing songs.
    """
    return mocker.patch("main.services.song_service.SongManager.get_by_id", AsyncMock())

@pytest.fixture
def mock_song_manager_create(mocker):
    """
    Provides a mock for the SongManager.create static method.
    This is used by fetch_or_create_song to create new song records.
    """
    return mocker.patch("main.services.song_service.SongManager.create", AsyncMock())

@pytest.fixture
def mock_build_base_url(mocker):
    """
    Provides a mock for the build_base_url function.
    This function is used by fetch_or_create_song to construct download URLs.
    """
    return mocker.patch("main.services.song_service.build_base_url", AsyncMock())

@pytest.fixture
def mock_download_song_bytes(mocker):
    """
    Provides a mock for the download_song_bytes function.
    This function is used by fetch_or_create_song to download song file data.
    """
    return mocker.patch("main.services.song_service.download_song_bytes", AsyncMock())

@pytest.fixture
def mock_save_to_local_async(mocker):
    """
    Provides a mock for the save_to_local_async function.
    This function is used by fetch_or_create_song to save downloaded song files.
    """
    return mocker.patch("main.services.song_service.save_to_local_async", AsyncMock())

@pytest.fixture
def mock_parse_metadata_from_filename(mocker):
    """
    Provides a mock for the parse_metadata_from_filename function.
    This function is used by fetch_or_create_song to extract metadata from filenames.
    """
    return mocker.patch("main.services.song_service.parse_metadata_from_filename")


async def test_fetch_or_create_song_exists_locally(
    db_session: AsyncSession, 
    mock_song_manager_get_by_id,
    mock_build_base_url 
):
    """
    Tests the scenario where the song to be fetched already exists locally in the database.
    It verifies that the existing song is returned and no download or creation attempts are made.
    """
    song_id_to_fetch = 1
    existing_song_obj = Song(song_id=song_id_to_fetch, song_name="Local Hit", artist="DB Band", seconds=200, song_path="/songs/local_hit.mp3")
    mock_song_manager_get_by_id.return_value = existing_song_obj

    result_song = await fetch_or_create_song(db_session, song_id_to_fetch)

    assert result_song == existing_song_obj
    mock_song_manager_get_by_id.assert_called_once_with(db_session, song_id_to_fetch)
    mock_build_base_url.assert_not_called() 


async def test_fetch_or_create_song_new_song_download_and_create_success(
    db_session: AsyncSession,
    mock_song_manager_get_by_id,
    mock_build_base_url,
    mock_download_song_bytes,
    mock_save_to_local_async,
    mock_parse_metadata_from_filename,
    mock_song_manager_create
):
    """
    Tests the complete successful workflow for a new song that is not found locally.
    This includes:
    - Confirming the song is not in the local DB.
    - Building the base URL for download.
    - Downloading the song bytes and filename.
    - Saving the song file locally.
    - Parsing metadata from the filename.
    - Creating a new song record in the database.
    It verifies that all dependent functions are called correctly and the new song object is returned.
    """
    song_id_to_fetch = 2
    mock_song_manager_get_by_id.return_value = None 

    mock_build_base_url.return_value = ("http://mockbackend.com/api/device/raspberry-pi", "rpi_gen_id_123")
    downloaded_bytes_content = b"some audio data"
    downloaded_filename = "Awesome Song - Great Artist - 210.mp3"
    mock_download_song_bytes.return_value = (downloaded_bytes_content, downloaded_filename)
    
    expected_save_path = str(SONG_DIRECTORY / downloaded_filename)
    mock_save_to_local_async.return_value = expected_save_path
    
    parsed_meta_title = "Awesome Song"
    parsed_meta_artist = "Great Artist"
    parsed_meta_seconds = 210
    mock_parse_metadata_from_filename.return_value = (parsed_meta_title, parsed_meta_artist, parsed_meta_seconds)
    
    created_song_obj = Song(
        song_id=song_id_to_fetch, song_name=parsed_meta_title, artist=parsed_meta_artist,
        seconds=parsed_meta_seconds, song_path=expected_save_path
    )
    mock_song_manager_create.return_value = created_song_obj

    result_song = await fetch_or_create_song(db_session, song_id_to_fetch)

    assert result_song == created_song_obj
    mock_song_manager_get_by_id.assert_called_once_with(db_session, song_id_to_fetch)
    mock_build_base_url.assert_called_once_with(db_session)
    expected_download_url = f"http://mockbackend.com/api/device/raspberry-pi/download/song/{song_id_to_fetch}"
    mock_download_song_bytes.assert_called_once_with(expected_download_url)
    mock_save_to_local_async.assert_called_once_with(downloaded_bytes_content, downloaded_filename)
    mock_parse_metadata_from_filename.assert_called_once_with(downloaded_filename)
    mock_song_manager_create.assert_called_once_with(
        db_session,
        song_id=song_id_to_fetch,
        song_name=parsed_meta_title,
        artist=parsed_meta_artist,
        seconds=parsed_meta_seconds,
        song_path=expected_save_path
    )


async def test_fetch_or_create_song_base_url_fails(
    db_session: AsyncSession,
    mock_song_manager_get_by_id,
    mock_build_base_url,
    mock_download_song_bytes 
):
    """
    Tests the behavior of fetch_or_create_song when the base URL for backend
    communication cannot be constructed (e.g., due to missing configuration).
    Expected behavior: The function should return None and not attempt to download.
    """
    song_id_to_fetch = 3
    mock_song_manager_get_by_id.return_value = None
    mock_build_base_url.return_value = (None, "some_gen_id") 

    result_song = await fetch_or_create_song(db_session, song_id_to_fetch)

    assert result_song is None
    mock_song_manager_get_by_id.assert_called_once_with(db_session, song_id_to_fetch)
    mock_build_base_url.assert_called_once_with(db_session)
    mock_download_song_bytes.assert_not_called()


async def test_fetch_or_create_song_download_fails(
    db_session: AsyncSession,
    mock_song_manager_get_by_id,
    mock_build_base_url,
    mock_download_song_bytes,
    mock_save_to_local_async 
):
    """
    Tests the behavior of fetch_or_create_song when the song download operation
    (download_song_bytes) fails and returns None.
    Expected behavior: The function should return None and not proceed to save or create.
    """
    song_id_to_fetch = 4
    mock_song_manager_get_by_id.return_value = None
    mock_build_base_url.return_value = ("http://mockbackend.com/api", "gen_id") 
    mock_download_song_bytes.return_value = None 

    result_song = await fetch_or_create_song(db_session, song_id_to_fetch)

    assert result_song is None
    mock_download_song_bytes.assert_called_once()
    mock_save_to_local_async.assert_not_called()


async def test_fetch_or_create_song_download_invalid_filename(
    db_session: AsyncSession,
    mock_song_manager_get_by_id,
    mock_build_base_url,
    mock_download_song_bytes,
    mock_save_to_local_async 
):
    """
    Tests the behavior of fetch_or_create_song when song download returns
    bytes but an invalid (None) filename.
    Expected behavior: The function should return None and not proceed to save.
    """
    song_id_to_fetch = 5
    mock_song_manager_get_by_id.return_value = None
    mock_build_base_url.return_value = ("http://mockbackend.com/api", "gen_id")
    mock_download_song_bytes.return_value = (b"some_bytes", None) 

    result_song = await fetch_or_create_song(db_session, song_id_to_fetch)

    assert result_song is None
    mock_download_song_bytes.assert_called_once()
    mock_save_to_local_async.assert_not_called()


async def test_fetch_or_create_song_db_create_fails(
    db_session: AsyncSession,
    mock_song_manager_get_by_id,
    mock_build_base_url,
    mock_download_song_bytes,
    mock_save_to_local_async,
    mock_parse_metadata_from_filename,
    mock_song_manager_create 
):
    """
    Tests the behavior of fetch_or_create_song when the database creation
    step (SongManager.create) fails and returns None, even if download,
    save, and parse were successful.
    Expected behavior: The function should return None.
    """
    song_id_to_fetch = 6
    mock_song_manager_get_by_id.return_value = None
    mock_build_base_url.return_value = ("http://mockbackend.com/api", "gen_id")
    mock_download_song_bytes.return_value = (b"data", "filename.mp3")
    mock_save_to_local_async.return_value = str(SONG_DIRECTORY / "filename.mp3")
    mock_parse_metadata_from_filename.return_value = ("Title", "Artist", 180)
    mock_song_manager_create.return_value = None 

    result_song = await fetch_or_create_song(db_session, song_id_to_fetch)

    assert result_song is None
    mock_song_manager_create.assert_called_once() 