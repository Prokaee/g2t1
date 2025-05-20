import pytest
from unittest.mock import AsyncMock, call, MagicMock, patch
from typing import List, Optional, Dict, Any

from sqlalchemy.ext.asyncio import AsyncSession

from main.services.playlist_service import PlaylistService
from main.models import Playlist, Song
from main.communication.backend.schemas import PlaylistDTO 

pytestmark = pytest.mark.asyncio


@pytest.fixture
def mock_playlist_manager_get_or_create(mocker):
    """Mocks PlaylistManager.get_or_create."""
    return mocker.patch("main.services.playlist_service.PlaylistManager.get_or_create", AsyncMock())

@pytest.fixture
def mock_playlist_manager_replace_songs(mocker):
    """Mocks PlaylistManager.replace_songs."""
    return mocker.patch("main.services.playlist_service.PlaylistManager.replace_songs", AsyncMock())

@pytest.fixture
def mock_fetch_or_create_song(mocker):
    """Mocks the global fetch_or_create_song function used by PlaylistService."""
    return mocker.patch("main.services.playlist_service.fetch_or_create_song", AsyncMock())

@pytest.fixture
def mock_delete_orphaned_songs(mocker):
    """Mocks PlaylistService.delete_orphaned_songs to avoid FS/DB complexity in these tests."""
    return mocker.patch("main.services.playlist_service.PlaylistService.delete_orphaned_songs", AsyncMock(return_value=0))

@pytest.fixture
def mock_delete_orphaned_files_only(mocker):
    """Mocks PlaylistService.delete_orphaned_files_only to avoid FS complexity."""
    return mocker.patch("main.services.playlist_service.PlaylistService.delete_orphaned_files_only", AsyncMock(return_value=0))


async def test_process_playlist_update_new_playlist_with_songs(
    db_session: AsyncSession,
    mock_playlist_manager_get_or_create,
    mock_fetch_or_create_song,
    mock_playlist_manager_replace_songs,
    mock_delete_orphaned_songs,
    mock_delete_orphaned_files_only
):
    """
    Tests processing a new playlist DTO with a list of song IDs.
    Verifies that PlaylistManager.get_or_create is called, songs are fetched/created,
    songs are associated with the playlist, and cleanup functions are called.
    """
    playlist_id = 101
    playlist_title = "New Rock Hits"
    song_ids_from_dto = [201, 202, 203]

    dto_from_backend = PlaylistDTO(
        id=playlist_id,
        title=playlist_title,
        Songs=song_ids_from_dto 
    )

    mock_playlist_orm = Playlist(id=playlist_id, title=playlist_title)
    mock_song_orm_1 = Song(song_id=201, song_name="Song A")
    mock_song_orm_2 = Song(song_id=202, song_name="Song B")
    mock_song_orm_3 = Song(song_id=203, song_name="Song C")

    mock_playlist_manager_get_or_create.return_value = mock_playlist_orm
    mock_fetch_or_create_song.side_effect = [mock_song_orm_1, mock_song_orm_2, mock_song_orm_3]

    # Act
    result_playlist = await PlaylistService.process_playlist_update_from_backend(db_session, dto_from_backend)

    # Assert
    assert result_playlist == mock_playlist_orm
    assert result_playlist.title == playlist_title 

    mock_playlist_manager_get_or_create.assert_called_once_with(
        db_session,
        playlist_id=playlist_id,
        defaults={"title": playlist_title} 
    )

    expected_fetch_calls = [
        call(db_session, 201),
        call(db_session, 202),
        call(db_session, 203),
    ]
    mock_fetch_or_create_song.assert_has_calls(expected_fetch_calls, any_order=False)
    assert mock_fetch_or_create_song.call_count == len(song_ids_from_dto)

    mock_playlist_manager_replace_songs.assert_called_once_with(
        db_session, playlist_id, [201, 202, 203]
    )

    mock_delete_orphaned_songs.assert_called_once_with(db_session)
    mock_delete_orphaned_files_only.assert_called_once_with(db_session)


async def test_process_playlist_update_empty_song_list(
    db_session: AsyncSession,
    mock_playlist_manager_get_or_create,
    mock_fetch_or_create_song, 
    mock_playlist_manager_replace_songs,
    mock_delete_orphaned_songs,
    mock_delete_orphaned_files_only
):
    """
    Tests processing a playlist DTO with an empty list of songs.
    Ensures existing songs for the playlist are cleared.
    """
    playlist_id = 102
    playlist_title = "Silent Playlist"
    
    dto_from_backend = PlaylistDTO(
        id=playlist_id,
        title=playlist_title,
        Songs=[]
    )
    mock_playlist_orm = Playlist(id=playlist_id, title=playlist_title)
    mock_playlist_manager_get_or_create.return_value = mock_playlist_orm

    result_playlist = await PlaylistService.process_playlist_update_from_backend(db_session, dto_from_backend)

    assert result_playlist == mock_playlist_orm
    mock_playlist_manager_get_or_create.assert_called_once_with(
        db_session, playlist_id=playlist_id, defaults={"title": playlist_title}
    )
    mock_fetch_or_create_song.assert_not_called()
    mock_playlist_manager_replace_songs.assert_called_once_with(
        db_session, playlist_id, []
    )
    mock_delete_orphaned_songs.assert_called_once_with(db_session)
    mock_delete_orphaned_files_only.assert_called_once_with(db_session)


async def test_process_playlist_update_fetch_song_fails(
    db_session: AsyncSession,
    mock_playlist_manager_get_or_create,
    mock_fetch_or_create_song,
    mock_playlist_manager_replace_songs,
    mock_delete_orphaned_songs,
    mock_delete_orphaned_files_only
):
    """
    Tests processing when some songs in the DTO cannot be fetched/created.
    The playlist should still be updated with the successfully fetched songs.
    """
    # Arrange
    playlist_id = 103
    playlist_title = "Partial Playlist"
    song_ids_from_dto = [301, 302, 303] 

    dto_from_backend = PlaylistDTO(id=playlist_id, title=playlist_title, Songs=song_ids_from_dto)
    mock_playlist_orm = Playlist(id=playlist_id, title=playlist_title)
    mock_song_orm_1 = Song(song_id=301, song_name="Song X")
    mock_song_orm_3 = Song(song_id=303, song_name="Song Z")

    mock_playlist_manager_get_or_create.return_value = mock_playlist_orm
    mock_fetch_or_create_song.side_effect = [mock_song_orm_1, None, mock_song_orm_3]

    result_playlist = await PlaylistService.process_playlist_update_from_backend(db_session, dto_from_backend)

    assert result_playlist == mock_playlist_orm
    mock_playlist_manager_get_or_create.assert_called_once_with(
        db_session, playlist_id=playlist_id, defaults={"title": playlist_title}
    )
    assert mock_fetch_or_create_song.call_count == 3
    mock_playlist_manager_replace_songs.assert_called_once_with(
        db_session, playlist_id, [301, 303] 
    )
    mock_delete_orphaned_songs.assert_called_once_with(db_session)
    mock_delete_orphaned_files_only.assert_called_once_with(db_session)

async def test_process_playlist_update_get_or_create_fails(
    db_session: AsyncSession,
    mock_playlist_manager_get_or_create
):
    """
    Tests that the function returns None if PlaylistManager.get_or_create fails.
    """
    playlist_id = 104
    playlist_title = "Failing Playlist"
    dto_from_backend = PlaylistDTO(id=playlist_id, title=playlist_title, Songs=[])
    
    mock_playlist_manager_get_or_create.return_value = None

    result = await PlaylistService.process_playlist_update_from_backend(db_session, dto_from_backend)
    assert result is None
    mock_playlist_manager_get_or_create.assert_called_once_with(
        db_session, playlist_id=playlist_id, defaults={"title": playlist_title}
    )