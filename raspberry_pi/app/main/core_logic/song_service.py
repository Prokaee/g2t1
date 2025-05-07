# main/services/song_service.py
import os
import aiofiles
import aiofiles.os
from sqlalchemy.ext.asyncio import AsyncSession

from main.communication.backend.http_client import download_song_bytes, build_base_url
from main.database.song_crud import SongManager
from main.models.Playlist import Playlist
from main.models.Song import Song

# Verzeichnis, in das Songs gespeichert werden
SONG_DIRECTORY = "/songs"


async def fetch_or_create_song(
    session: AsyncSession,
    song_id: int,
    playlist_id: int,
) -> Song:
    # 1) Prüfe, ob der Song bereits in der DB existiert
    existing: Song | None = await SongManager.get_by_id(session, song_id)
    if existing:
        # 1a) Playlist-Zuordnung ergänzen, falls nötig
        await attach_to_playlist(session, existing, playlist_id)
        return existing

    # 2) Lade Bytes & Dateiname per HTTP
    base_url, _ = await build_base_url(session)
    url = f"{base_url}/download/song/{song_id}"
    data, filename = await download_song_bytes(url)

    # 3) Speichere Datei asynchron lokal
    filepath = await save_to_local_async(data, filename)

    # 4) Metadaten aus Dateiname parsen
    title, artist, seconds = parse_metadata_from_filename(filename)

    # 5) Neuen Song in der DB anlegen
    song = await SongManager.create(
        session,
        song_id=song_id,
        song_name=title,
        artist=artist,
        seconds=seconds,
        song_path=filepath,
        playlist_id=None,
        playlist_position=song_id,
    )
    # 6) In Playlist verknüpfen
    await attach_to_playlist(session, song, playlist_id)
    return song


async def attach_to_playlist(
    session: AsyncSession,
    song: Song,
    playlist_id: int
):
    """
    Hängt den Song an die Playlist an, wenn die Beziehung noch nicht besteht.
    """
    if all(pl.id != playlist_id for pl in song.playlists):
        pl = await session.get(Playlist, playlist_id)
        song.playlists.append(pl)
        await session.commit()


async def save_to_local_async(data: bytes, filename: str) -> str:
    """
    Erstellt SONG_DIRECTORY asynchron und schreibt die Datei non-blocking.
    """
    # Verzeichnis asynchron anlegen
    await aiofiles.os.makedirs(SONG_DIRECTORY, exist_ok=True)
    path = os.path.join(SONG_DIRECTORY, filename)
    # Prüfe per stat, ob Datei existiert
    try:
        await aiofiles.os.stat(path)
    except FileNotFoundError:
        async with aiofiles.open(path, "wb") as f:
            await f.write(data)
    return path


def parse_metadata_from_filename(filename: str) -> tuple[str, str, int | None]:
    """
    Extrahiert Titel, Künstler und Länge (Sekunden) aus dem Dateinamen.
    Format: "Titel - Künstler - 123.mp3"
    """
    title = filename[:-4]  # .mp3 weglassen
    artist = "Unknown"
    seconds: int | None = None
    if " - " in title:
        parts = title.split(" - ")
        if len(parts) == 3:
            title, artist_str, sec_str = parts
            artist = artist_str.strip()
            try:
                seconds = int(sec_str.strip())
            except ValueError:
                pass
    return title, artist, seconds
