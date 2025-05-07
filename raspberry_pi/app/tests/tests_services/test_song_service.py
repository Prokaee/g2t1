import os
import pytest
import aiofiles

from main.core_logic.song_service import (
    fetch_or_create_song,
    attach_to_playlist,
    save_to_local_async,
    parse_metadata_from_filename,
)
from main.models.Song import Song
from main.models.Playlist import Playlist
from main.database.song_crud import SongManager

# ────────────────────────────────────────────────────────────────────────────────
# 1) parse_metadata_from_filename (synchron)
# ────────────────────────────────────────────────────────────────────────────────
@pytest.mark.parametrize(
    "filename, expected",
    [
        ("Title - Artist - 123.mp3", ("Title", "Artist", 123)),
        ("JustTitle.mp3", ("JustTitle", "Unknown", None)),
        ("One - Two - notint.mp3", ("One", "Two", None)),
    ],
)
def test_parse_metadata_from_filename(filename, expected):
    result = parse_metadata_from_filename(filename)
    assert result == expected


# ────────────────────────────────────────────────────────────────────────────────
# 2) save_to_local_async (asynchron)
# ────────────────────────────────────────────────────────────────────────────────
@pytest.mark.asyncio
async def test_save_to_local_async_creates_and_writes(tmp_path):
    # tmp_path wird von conftest als SONG_DIRECTORY gepatcht
    test_data = b"hello"
    test_filename = "sample.bin"

    # 1. Aufruf: Verzeichnis + Datei anlegen
    saved_path = await save_to_local_async(test_data, test_filename)
    assert os.path.isfile(saved_path), "Datei sollte existieren"

    async with aiofiles.open(saved_path, "rb") as reader:
        content = await reader.read()
    assert content == test_data, "Dateiinhalt muss stimmen"

    # 2. Aufruf mit anderem Daten-Payload darf nicht überschreiben
    saved_path2 = await save_to_local_async(b"other", test_filename)
    async with aiofiles.open(saved_path2, "rb") as reader:
        content2 = await reader.read()
    assert content2 == test_data, "Bestehende Datei darf nicht überschrieben werden"


# ────────────────────────────────────────────────────────────────────────────────
# 3) attach_to_playlist (asynchron)
# ────────────────────────────────────────────────────────────────────────────────
@pytest.mark.asyncio
async def test_attach_to_playlist_appends_only_once():
    commit_calls = []

    class FakeSession:
        async def get(self, model, pk):
            # Nur Playlist-Model ist erlaubt
            assert model is Playlist
            playlist = Playlist()
            playlist.id = pk
            return playlist

        async def commit(self):
            commit_calls.append(True)

    session = FakeSession()
    song = Song()
    song.playlists = []

    # erster Attach
    await attach_to_playlist(session, song, playlist_id=7)
    assert len(song.playlists) == 1
    assert song.playlists[0].id == 7
    assert len(commit_calls) == 1

    # zweiter Attach: keine Duplikate
    await attach_to_playlist(session, song, playlist_id=7)
    assert len(commit_calls) == 1


# ────────────────────────────────────────────────────────────────────────────────
# 4) fetch_or_create_song für bereits bestehenden Song (asynchron)
# ────────────────────────────────────────────────────────────────────────────────
@pytest.mark.asyncio
async def test_fetch_or_create_song_returns_existing(monkeypatch):
    existing_song = Song()
    existing_song.song_id = 42
    existing_song.playlists = []

    async def fake_get_by_id(sess, sid):
        assert sid == 42
        return existing_song

    monkeypatch.setattr(SongManager, "get_by_id", fake_get_by_id)

    attach_args = {}
    async def fake_attach(sess, song, pid):
        attach_args["called_with"] = (song, pid)

    monkeypatch.setattr(
        "main.core_logic.song_service.attach_to_playlist",
        fake_attach
    )

    result = await fetch_or_create_song(
        session=None,
        song_id=42,
        playlist_id=99
    )
    # Rückgabe & Attach prüfen
    assert result is existing_song
    assert attach_args["called_with"] == (existing_song, 99)


# ────────────────────────────────────────────────────────────────────────────────
# 5) fetch_or_create_song für neuen Song (asynchron)
# ────────────────────────────────────────────────────────────────────────────────
@pytest.mark.asyncio
async def test_fetch_or_create_song_downloads_and_creates(tmp_path, monkeypatch):
    # 5.1) Kein Eintrag in der DB
    async def fake_get_by_id(sess, sid):
        return None
    monkeypatch.setattr(SongManager, "get_by_id", fake_get_by_id)

    # 5.2) HTTP-Stub: build_base_url + download_song_bytes
    async def fake_base_url(sess):
        return ("http://fake", None)
    monkeypatch.setattr(
        "main.core_logic.song_service.build_base_url",
        fake_base_url
    )

    async def fake_download(url):
        assert url.endswith("/download/song/13")
        return b"DATA", "Sample - Artist - 11.mp3"
    monkeypatch.setattr(
        "main.core_logic.song_service.download_song_bytes",
        fake_download
    )

    # 5.3) Patch save_to_local_async → schreibt in tmp_path
    async def fake_save(data, fname):
        path = tmp_path / fname
        path.write_bytes(data)
        return str(path)
    monkeypatch.setattr(
        "main.core_logic.song_service.save_to_local_async",
        fake_save
    )

    # 5.4) Stub SongManager.create und Sammeln der Args
    created_kwargs = {}
    async def fake_create(sess, **kwargs):
        created_kwargs.update(kwargs)
        new_song = Song()
        for key, val in kwargs.items():
            setattr(new_song, key, val)
        new_song.playlists = []
        return new_song
    monkeypatch.setattr(SongManager, "create", fake_create)

    # 5.5) Stub attach_to_playlist
    attach_called = {}
    async def fake_attach(sess, song_obj, pid):
        attach_called["args"] = (song_obj, pid)
    monkeypatch.setattr(
        "main.core_logic.song_service.attach_to_playlist",
        fake_attach
    )

    # 5.6) Aufruf der Funktion
    result_song = await fetch_or_create_song(
        session=None,
        song_id=13,
        playlist_id=77
    )

    # ── Assertions ──
    assert created_kwargs["song_id"] == 13
    assert created_kwargs["song_name"] == "Sample"
    assert created_kwargs["artist"] == "Artist"
    assert created_kwargs["seconds"] == 11
    assert created_kwargs["playlist_position"] == 13

    # Datei wurde angelegt
    file_path = tmp_path / "Sample - Artist - 11.mp3"
    assert file_path.exists()
    assert file_path.read_bytes() == b"DATA"

    # attach_to_playlist wurde korrekt gerufen
    assert attach_called["args"][1] == 77
