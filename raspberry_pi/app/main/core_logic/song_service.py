import os
import aiofiles
import aiofiles.os
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Optional, Tuple

from main.communication.backend_http_client import download_song_bytes, build_base_url
from main.database.song_crud import SongManager
from main.models import Song
from main.logger import setup_logger

logger = setup_logger(__name__)

# TODO: Make SONG_DIRECTORY configurable instead of hardcoding
SONG_DIRECTORY = "/songs" 

async def save_to_local_async(data: bytes, filename: str) -> str:
    """
    Asynchronously save byte data to a local file in the SONG_DIRECTORY.

    Creates the directory if it doesn't exist. Avoids overwriting if the
    file already exists (simple check via stat).

    Args:
        data: The byte content of the song file.
        filename: The desired filename for the song.

    Returns:
        The full path to the saved file.
    """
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
    """
    Extract Title, Artist, and Duration (seconds) from a filename.

    Assumes a format like "Title - Artist - Seconds.ext". Falls back gracefully
    if parts are missing or the seconds part is not a valid integer.

    Args:
        filename: The filename to parse (e.g., "Cool Song - Great Band - 210.mp3").

    Returns:
        A tuple containing (title, artist, seconds). Seconds is None if parsing fails.
    """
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
            logger.warning(f"Could not parse seconds from '{parts[-1]}' in filename '{filename}'. Attempting Artist and Title.")
            if len(parts) >= 2:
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

    Checks the local database first. If the song doesn't exist, it attempts
    to download the song file from the backend, save it locally, parse metadata
    from the filename, and create a corresponding entry in the local database.
    This function does NOT commit the session.

    Args:
        session: The SQLAlchemy async session.
        song_id: The ID of the song to fetch or create.

    Returns:
        The existing or newly created Song object, or None if download/creation fails.
    """
    existing_song: Optional[Song] = await SongManager.get_by_id(session, song_id)
    if existing_song:
        logger.debug(f"Song {song_id} found locally in DB.")
        return existing_song

    logger.info(f"Song {song_id} not found locally. Starting download and creation.")

    base_pi_api_url, _ = await build_base_url(session)
    if not base_pi_api_url:
        logger.error(f"Could not determine base URL for downloading song {song_id}.")
        return None

    song_download_url = f"{base_pi_api_url}/download/song/{song_id}"
    logger.debug(f"Attempting song download from URL: {song_download_url}")

    try:
        song_bytes, filename = await download_song_bytes(song_download_url)
    except Exception as e:
        logger.error(f"Error calling download_song_bytes for URL {song_download_url}: {e}", exc_info=True)
        return None

    if not song_bytes or not filename:
        logger.error(f"Download failed or missing data/filename for song {song_id} from {song_download_url}.")
        return None

    filepath = await save_to_local_async(song_bytes, filename)
    parsed_title, parsed_artist, parsed_seconds = parse_metadata_from_filename(filename)

    # SongManager.create only stages the object, does not commit.
    new_song = await SongManager.create(
        session,
        song_id=song_id,
        song_name=parsed_title,
        artist=parsed_artist,
        seconds=parsed_seconds,
        song_path=filepath,
    )
    logger.info(f"New song {song_id} ('{parsed_title}') staged for DB creation.")
    return new_song