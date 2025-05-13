
import os
import aiofiles
import aiofiles.os
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Optional, Tuple

# Importe aus deinem Projekt
from main.communication.backend_http_client import download_song_bytes, build_base_url
from main.database.song_crud import SongManager
from main.models import Song
from main.logger import setup_logger

logger = setup_logger(__name__)

from pathlib import Path

# Statt "/songs" verwendest Du jetzt ein Verzeichnis neben Deinem Code:
BASE_DIR = Path(__file__).resolve().parent.parent.parent  # bis zur app/ Wurzel
SONG_DIRECTORY = BASE_DIR / "songs"

async def save_to_local_async(data: bytes, filename: str) -> str:
    """Asynchronously save byte data to a local file."""
    await aiofiles.os.makedirs(SONG_DIRECTORY, exist_ok=True)
    path = os.path.join(SONG_DIRECTORY, filename)
    try:
        await aiofiles.os.stat(path)
        logger.debug(f"File {path} already exists. Skipping write.")
    except FileNotFoundError:
        async with aiofiles.open(path, "wb") as f:
            await f.write(data)
        logger.info(f"Song data saved to {path}.")
    return path

def parse_metadata_from_filename(filename: str) -> Tuple[str, str, Optional[int]]:
    """Extract Title, Artist, and Duration (seconds) from a filename."""
    name_without_ext, _ = os.path.splitext(filename)
    title = name_without_ext
    artist = "Unknown Artist"
    seconds: Optional[int] = None
    parts = name_without_ext.split(" - ")
    if len(parts) >= 3:
        try:
            seconds = int(parts[-1].strip())
            artist = parts[-2].strip()
            title = " - ".join(parts[:-2]).strip()
        except ValueError:
            if len(parts) >= 2: # Fallback
                artist = parts[-1].strip()
                title = " - ".join(parts[:-1]).strip()
    elif len(parts) == 2:
        artist = parts[-1].strip()
        title = parts[0].strip()
    if not title: title = "Unknown Title"
    return title, artist, seconds

async def fetch_or_create_song(
    session: AsyncSession,
    song_id: int,
) -> Optional[Song]:
    """
    Ensure a Song object exists locally for the given song_id.
    Downloads if not present. Does NOT commit.
    """
    existing_song = await SongManager.get_by_id(session, song_id)
    if existing_song:
        logger.debug(f"Song {song_id} found locally in DB.")
        return existing_song

    logger.info(f"Song {song_id} not found locally. Attempting download.")
    base_api_url, _ = await build_base_url(session)
    if not base_api_url:
        logger.error(f"Cannot download song {song_id}: Base URL for backend not configured.")
        return None

    song_download_url = f"{base_api_url}/download/song/{song_id}"
    logger.debug(f"Downloading song from URL: {song_download_url}")

    download_result = await download_song_bytes(song_download_url) # Returns Optional[Tuple[bytes, str]]
    if not download_result:
        logger.error(f"Download failed for song {song_id} from {song_download_url}.")
        return None
    
    song_bytes, filename = download_result
    if not filename: # Redundante Prüfung, aber sicher
        logger.error(f"Download for song {song_id} with bytes: [{song_bytes}]  and filename [{filename}] returned invalid data/filename.")
        return None

    filepath = await save_to_local_async(song_bytes, filename)
    parsed_title, parsed_artist, parsed_seconds = parse_metadata_from_filename(filename)

    new_song = await SongManager.create(
        session,
        song_id=song_id, song_name=parsed_title, artist=parsed_artist,
        seconds=parsed_seconds, song_path=filepath,
    )
    if new_song:
        logger.info(f"New song {song_id} ('{parsed_title}') staged for DB creation.")
    else:
        logger.error(f"Failed to stage new song {song_id} ('{parsed_title}') for DB creation via SongManager.")
    return new_song

