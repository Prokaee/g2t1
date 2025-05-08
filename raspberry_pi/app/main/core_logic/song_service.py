import os
import aiofiles
import aiofiles.os
from sqlalchemy.ext.asyncio import AsyncSession

from main.communication.backend_http_client import download_song_bytes, build_base_url
from main.database.song_crud import SongManager
from main.models.Playlist import Playlist
from main.models.Song import Song
from main.logger import logger

# Verzeichnis, in das Songs gespeichert werden
SONG_DIRECTORY = "/songs"


async def fetch_or_create_song(
    session: AsyncSession,
    song_id: int,
    target_playlist: Playlist # Pass the actual Playlist DB object
) -> Song:
    # 1) Check DB
    existing_song: Song | None = await SongManager.get_by_id(session, song_id)
    if existing_song:
        await attach_to_playlist(session, existing_song, target_playlist)
        return existing_song

    # 2) Download
    base_url, _ = await build_base_url(session) # build_base_url likely from http_client.py
    url = f"{base_url}/download/song/{song_id}" # Ensure build_base_url is correct
    data, filename = await download_song_bytes(url) # from http_client.py

    # 3) Save file
    filepath = await save_to_local_async(data, filename) # Ensure SONG_DIRECTORY is configured

    # 4) Parse metadata
    title, artist, seconds = parse_metadata_from_filename(filename)

    # 5) Create Song object (does not commit)
    new_song = await SongManager.create(
        session,
        song_id=song_id, song_name=title, artist=artist, seconds=seconds,
        song_path=filepath,
        # playlist_id=None, # Consider if Song.playlist_id is still needed (see model notes)
        # playlist_position=song_id # Consider if Song.playlist_position is still needed
    )

    # 6) Attach to the target playlist (does not commit)
    await attach_to_playlist(session, new_song, target_playlist)
    return new_song


async def attach_to_playlist(
    session: AsyncSession,
    song: Song,
    playlist: Playlist
):
    """Attaches song to playlist if not already associated. Does NOT commit."""
    if playlist and song not in playlist.songs: # Assuming playlist.songs is loaded
        playlist.songs.append(song)
        # await session.commit()  # <--- REMOVE THIS
        logger.info(f"Staged association of song {song.song_id} with playlist {playlist.id}")
    elif not playlist:
        logger.warning(f"Attempted to attach song {song.song_id} to a non-existent playlist object.")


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
