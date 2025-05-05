# main/communication/backend/download_manager.py
import os
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select
from main.communication.backend.http_client import build_base_url, download_song_bytes
from main.communication.backend.file_utils import ensure_song_dir, save_file, parse_metadata_from_filename, SONG_DIRECTORY
from main.database.song_crud import SongManager
from main.models.Playlist import Playlist

async def download_if_missing_and_save_song(
    session: AsyncSession,
    song_id: int,
    playlist_id: int,
) -> dict:
    # 1) Prüfe, ob Song schon existiert
    existing = await SongManager.get_by_id(session, song_id)
    if existing:
        # Falls noch keine Zuordnung zur Playlist besteht, ergänzen
        if all(pl.playlist_id != playlist_id for pl in existing.playlists):
            playlist = await session.get(Playlist, playlist_id)
            existing.playlists.append(playlist)
            await session.commit()
        return existing
    # 2) HTTP-Download
    base_url, _ = await build_base_url(session)
    url = f"{base_url}/download/song/{song_id}"
    data, filename = await download_song_bytes(url)

    # 3) Lokales Speichern
    ensure_song_dir()
    local_path = os.path.join(SONG_DIRECTORY, filename)
    if not os.path.exists(local_path):
        save_file(local_path, data)

    # 4) Metadaten aus Dateiname
    title, artist, seconds = parse_metadata_from_filename(filename)

    # 5) Neuer Song in DB anlegen (position wird als song_id gesetzt)
    song = await SongManager.create(
        session,
        song_id=song_id,
        song_name=title,
        artist=artist,
        seconds=seconds,
        song_path=local_path,
        playlist_id=None,
        playlist_position=song_id  # Pseudozufällige ID als Position
    )

    # 6) Many-to-Many-Verknüpfung speichern
    playlist = await session.get(Playlist, playlist_id)
    song.playlists.append(playlist)
    await session.commit()

    return song