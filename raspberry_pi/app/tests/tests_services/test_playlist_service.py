import pytest
import asyncio
from unittest.mock import AsyncMock, MagicMock, patch
from sqlalchemy.ext.asyncio import AsyncSession
from main.services.playlist_service import PlaylistService
from main.communication.backend.schemas import PlaylistDTO
from main.models import Song


@pytest.mark.asyncio
async def test_delete_orphaned_playlists(mocker):
    session = AsyncMock(spec=AsyncSession)

    cluster_mock = MagicMock(playlist1_id=1, playlist2_id=2)
    mocker.patch("main.services.playlist_service.ClusterManager.get_cluster_from_statefile", return_value=cluster_mock)

    result_mock = MagicMock()
    result_mock.all = MagicMock(return_value=[(1,), (2,), (3,)])  # playlist 3 is orphaned
    session.execute = AsyncMock(return_value=result_mock)

    playlist_mock = MagicMock()
    mocker.patch("main.services.playlist_service.PlaylistManager.get_by_id", return_value=playlist_mock)

    deleted = await PlaylistService.delete_orphaned_playlists(session)

    assert deleted == 1
    session.delete.assert_awaited_once_with(playlist_mock)


@pytest.mark.asyncio
async def test_process_playlist_update_from_backend(mocker):
    session = AsyncMock(spec=AsyncSession)

    playlist_dto = PlaylistDTO(id=1, title="Test", songs=[1001, 1002])

    playlist_obj = MagicMock(id=1)
    mocker.patch("main.services.playlist_service.PlaylistManager.get_or_create", return_value=playlist_obj)

    song1 = MagicMock(song_id=1001)
    song2 = MagicMock(song_id=1002)
    mocker.patch("main.services.playlist_service.fetch_or_create_song", side_effect=[song1, song2])

    mocker.patch("main.services.playlist_service.PlaylistManager.replace_songs", new_callable=AsyncMock)

    mocker.patch("main.services.playlist_service.PlaylistService.delete_orphaned_playlists", return_value=1)
    mocker.patch("main.services.playlist_service.PlaylistService.delete_orphaned_songs", return_value=2)
    mocker.patch("main.services.playlist_service.PlaylistService.delete_orphaned_files_only", return_value=3)

    ble_mock = mocker.patch("main.services.playlist_service.BleManager.ble_update_data")

    result = await PlaylistService.process_playlist_update_from_backend(session, playlist_dto)

    assert result == playlist_obj
    ble_mock.assert_called_once()
