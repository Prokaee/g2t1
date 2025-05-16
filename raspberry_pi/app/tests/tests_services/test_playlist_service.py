import pytest
import pytest_asyncio
from unittest.mock import AsyncMock, patch

from main.core_logic.playlist_service import PlaylistService
from main.communication.backend.schemas import PlaylistDTO, SongItemDTO
from main.models import Playlist, Song

@pytest_asyncio.fixture
async def fake_session():
    # Ein Dummy-Objekt, das nur .begin() und .add() kennt
    class DummySession:
        def __init__(self):
            self.committed = False
        async def begin(self):
            class Ctx:
                async def __aenter__(inner_self):
                    return self
                async def __aexit__(inner_self, exc_type, exc, tb):
                    self.committed = True
            return Ctx()
    return DummySession()

@pytest.mark.asyncio
async def test_process_empty_playlist(monkeypatch, fake_session):
    # DTO mit leerer Songs-Liste
    dto = PlaylistDTO(id=1, title="Test", visibility="PUBLIC", songs=[])

    # Mock get_or_create auf ein leeres Playlist-Objekt
    fake_playlist = Playlist(id=1, title="Test", visibility="PUBLIC")
    monkeypatch.setattr(
        "main.core_logic.playlist_service.PlaylistManager.get_or_create",
        AsyncMock(return_value=fake_playlist)
    )
    # fetch_or_create_song wird nie aufgerufen, da songs=[]
    monkeypatch.setattr(
        "main.core_logic.playlist_service.fetch_or_create_song",
        AsyncMock()
    )

    result = await PlaylistService.process_playlist_update_from_backend(fake_session, dto)

    # Prüfung des Ergebnisses
    assert result is fake_playlist
    assert result.songs == []  # Replace-All: leere Liste

@pytest.mark.asyncio
async def test_process_with_songs(monkeypatch, fake_session):
    # DTO mit zwei SongItemDTOs
    dto = PlaylistDTO(
        id=2,
        title="Hits",
        visibility="PUBLIC",
        songs=[SongItemDTO(song_id=10), SongItemDTO(song_id=20)]
    )

    fake_playlist = Playlist(id=2, title="Hits", visibility="PUBLIC")
    monkeypatch.setattr(
        "main.core_logic.playlist_service.PlaylistManager.get_or_create",
        AsyncMock(return_value=fake_playlist)
    )

    # Erzeuge je ein Song-Objekt
    song10 = Song(song_id=10, song_name="A", artist="X", seconds=100)
    song20 = Song(song_id=20, song_name="B", artist="Y", seconds=200)
    fetch_mock = AsyncMock(side_effect=[song10, song20])
    monkeypatch.setattr(
        "main.core_logic.playlist_service.fetch_or_create_song",
        fetch_mock
    )

    result = await PlaylistService.process_playlist_update_from_backend(fake_session, dto)

    assert result.songs == [song10, song20]
    assert fetch_mock.call_count == 2
