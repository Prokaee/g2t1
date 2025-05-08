# tests/tests_services/test_playlist_service.py
"""
Test suite for the PlaylistService class.

Focuses on testing the `process_playlist_update_from_backend` method,
which synchronizes the local database representation of a playlist
with data received from the backend, using the 'Replace All' strategy
for managing the songs within the playlist.
"""

import pytest
from unittest.mock import AsyncMock, MagicMock, call

from sqlalchemy.ext.asyncio import AsyncSession

from main.core_logic.playlist_service import PlaylistService
from main.models import Playlist, Song

pytestmark = pytest.mark.asyncio


async def test_process_new_playlist_with_new_songs(db_session: AsyncSession, mocker):
    """
    Test `process_playlist_update_from_backend` for a new playlist.

    Scenario:
    - The backend notifies about a playlist ID that does not exist locally.
    - The notification includes a list of new songs.

    Expected behavior:
    - `PlaylistManager.get_or_create` should be called to create the new playlist.
    - `fetch_or_create_song` should be called for each song in the notification.
    - The `songs` attribute of the returned (mocked) playlist object should be
      populated with the (mocked) song objects in the correct order.
    - `session.refresh` should be mocked as it's called within the service.
    """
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

    mock_playlist_being_processed = Playlist(id=playlist_id_from_backend, title=playlist_title)
    mock_playlist_being_processed.songs = []

    mock_get_or_create_playlist = mocker.patch(
        "main.database.playlist_crud.PlaylistManager.get_or_create",
        return_value=mock_playlist_being_processed
    )

    mock_song_obj1 = Song(song_id=song1_id, song_name="Highway to Code", artist="Dev/AC")
    mock_song_obj2 = Song(song_id=song2_id, song_name="Stairway to Debugging", artist="Led Coder")

    mock_fetch_song_func = mocker.patch(
        "main.core_logic.playlist_service.fetch_or_create_song",
        side_effect=[mock_song_obj1, mock_song_obj2]
    )

    mocker.patch.object(db_session, 'refresh', AsyncMock())

    await PlaylistService.process_playlist_update_from_backend(db_session, notification_data)

    mock_get_or_create_playlist.assert_called_once_with(
        db_session,
        playlist_id=playlist_id_from_backend,
        defaults={"title": playlist_title}
    )

    assert mock_fetch_song_func.call_count == 2
    expected_fetch_song_calls = [
        call(db_session, song1_id),
        call(db_session, song2_id),
    ]
    mock_fetch_song_func.assert_has_calls(expected_fetch_song_calls, any_order=False)

    assert len(mock_playlist_being_processed.songs) == 2
    assert mock_playlist_being_processed.songs[0] == mock_song_obj1
    assert mock_playlist_being_processed.songs[1] == mock_song_obj2


async def test_process_playlist_update_remove_and_add_songs(db_session: AsyncSession, mocker):
    """
    Test `process_playlist_update_from_backend` for an existing playlist update.

    Scenario:
    - An existing playlist is updated.
    - The backend notification contains a list of songs where one existing song
      is removed, one existing song is kept, and one new song is added.

    Expected behavior:
    - `PlaylistManager.get_or_create` should return the existing playlist mock.
    - `fetch_or_create_song` should be called only for the songs present in the
      notification data (the new one and the kept one).
    - The `songs` attribute of the playlist object should be updated to reflect
      the new list of songs exactly as provided in the notification, replacing
      the old list. The removed song should no longer be associated.
    - `session.refresh` should be mocked.
    """
    playlist_id_from_backend = 102
    playlist_title = "Mixed Feelings Playlist"

    existing_song_to_be_removed = Song(song_id=301, song_name="Yesterday's Code")
    existing_song_to_be_kept = Song(song_id=302, song_name="Refactored Dreams")
    new_song_to_be_added = Song(song_id=303, song_name="Future Bugs")

    mock_playlist_being_processed = Playlist(id=playlist_id_from_backend, title=playlist_title)
    # Simulate the state before the update
    mock_playlist_being_processed.songs = [existing_song_to_be_removed, existing_song_to_be_kept]

    mocker.patch(
        "main.database.playlist_crud.PlaylistManager.get_or_create",
        return_value=mock_playlist_being_processed
    )
    mocker.patch.object(db_session, 'refresh', AsyncMock())

    # Backend sends the new desired state
    notification_data = {
        "playlist_id": playlist_id_from_backend,
        "title": playlist_title,
        "songs": [
            {"song_id": new_song_to_be_added.song_id, "position": 1},
            {"song_id": existing_song_to_be_kept.song_id, "position": 2},
        ],
    }

    mock_fetch_song_func = mocker.patch(
        "main.core_logic.playlist_service.fetch_or_create_song",
        side_effect=[new_song_to_be_added, existing_song_to_be_kept]
    )

    await PlaylistService.process_playlist_update_from_backend(db_session, notification_data)

    assert mock_fetch_song_func.call_count == 2
    expected_fetch_song_calls = [
        call(db_session, new_song_to_be_added.song_id),
        call(db_session, existing_song_to_be_kept.song_id),
    ]
    mock_fetch_song_func.assert_has_calls(expected_fetch_song_calls, any_order=False)

    # Verify the playlist's song list was replaced correctly
    assert len(mock_playlist_being_processed.songs) == 2
    assert mock_playlist_being_processed.songs[0] == new_song_to_be_added
    assert mock_playlist_being_processed.songs[1] == existing_song_to_be_kept
    assert existing_song_to_be_removed not in mock_playlist_being_processed.songs


async def test_process_empty_song_list_clears_playlist(db_session: AsyncSession, mocker):
    """
    Test `process_playlist_update_from_backend` with an empty song list.

    Scenario:
    - An existing playlist with songs receives an update notification
    containing an empty list of songs.

    Expected behavior:
    - `PlaylistManager.get_or_create` should return the existing playlist mock.
    - `fetch_or_create_song` should NOT be called at all.
    - The `songs` attribute of the playlist object should be updated to an
    empty list, effectively clearing the playlist associations.
    - `session.refresh` should be mocked.
    """
    playlist_id_from_backend = 103
    playlist_title = "Silence is Golden"

    existing_song1 = Song(song_id=401, song_name="Noise1")
    existing_song2 = Song(song_id=402, song_name="Noise2")

    mock_playlist_being_processed = Playlist(id=playlist_id_from_backend, title=playlist_title)
    # Simulate playlist initially having songs
    mock_playlist_being_processed.songs = [existing_song1, existing_song2]

    mocker.patch(
        "main.database.playlist_crud.PlaylistManager.get_or_create",
        return_value=mock_playlist_being_processed
    )
    mocker.patch.object(db_session, 'refresh', AsyncMock())

    # Backend sends an empty song list
    notification_data = {
        "playlist_id": playlist_id_from_backend,
        "title": playlist_title,
        "songs": [],
    }

    mock_fetch_song_func = mocker.patch("main.core_logic.playlist_service.fetch_or_create_song")

    await PlaylistService.process_playlist_update_from_backend(db_session, notification_data)

    mock_fetch_song_func.assert_not_called()
    assert len(mock_playlist_being_processed.songs) == 0
    assert not mock_playlist_being_processed.songs