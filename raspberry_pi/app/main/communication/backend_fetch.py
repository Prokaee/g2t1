import httpx
import os
from main.database.database_helpers import get_webapp_port_generated_id
from sqlalchemy.ext.asyncio import AsyncSession
from main.logger import setup_logger

logger = setup_logger()

SONG_DIRECTORY = "main/songs"

async def build_base_url(session: AsyncSession) -> str:
    webapp_address , webapp_port, generated_id= await get_webapp_port_generated_id(session)
    return f"{webapp_address}:{webapp_port}/device/raspberry-pi", generated_id


async def fetch_json(endpoint: str) -> dict:
    async with httpx.AsyncClient(timeout=5.0) as client:
        response = await client.get(endpoint)
        response.raise_for_status()
        return response.json()


async def fetch_binary(endpoint: str) -> bytes:
    logger.debug(f"Fetching binary data from {endpoint}")
    async with httpx.AsyncClient(timeout=5.0) as client:
        response = await client.get(endpoint)
        response.raise_for_status()
        return response.content

async def fetch_raspberry_pi_details(session: AsyncSession) -> dict:
    base_url, raspberry_id = await build_base_url(session)
    return await fetch_json(f"{base_url}/{raspberry_id}")


async def fetch_cluster(session: AsyncSession) -> dict:
    base_url, raspberry_id = await build_base_url(session)
    return await fetch_json(f"{base_url}/{raspberry_id}/cluster")


async def fetch_playlist1(session: AsyncSession) -> dict:
    base_url, raspberry_id = await build_base_url(session)
    return await fetch_json(f"{base_url}/{raspberry_id}/playlist1")


async def fetch_playlist2(session: AsyncSession) -> dict:
    base_url, raspberry_id = await build_base_url(session)
    return await fetch_json(f"{base_url}/{raspberry_id}/playlist2")


async def fetch_rooms(session: AsyncSession) -> list:
    base_url, raspberry_id = await build_base_url(session)
    return await fetch_json(f"{base_url}/{raspberry_id}/rooms")


async def download_song_and_save(session: AsyncSession, song_id: int, playlist_id: int) -> dict:
    """
    Download the song, save it locally, extract metadata, and return it as a dictionary.
    """
    base_url, _ = await build_base_url(session)
    url = f"{base_url}/download/song/{song_id}"

    os.makedirs(SONG_DIRECTORY, exist_ok=True)

    async with httpx.AsyncClient(timeout=5.0) as client:
        response = await client.get(url)
        response.raise_for_status()

        song_bytes = response.content
        content_disposition = response.headers.get("Content-Disposition", "")

        # Extract filename
        filename = ""
        if "filename=" in content_disposition:
            filename = content_disposition.split("filename=")[1].strip("\"")

        # Parse filename
        if " - " in filename:
            parts = filename.replace(".mp3", "").split(" - ")
            if len(parts) == 3:
                title, artist, seconds_str = parts
                artist = artist.strip()
                seconds = int(seconds_str.strip())
            else:
                title = parts[0]
                artist = "Unknown"
                seconds = None
        else:
            title = filename.replace(".mp3", "").strip()
            artist = "Unknown"
            seconds = None

        # Save song locally
        local_path = os.path.join(SONG_DIRECTORY, filename)
        with open(local_path, "wb") as f:
            f.write(song_bytes)

        logger.info(f"Saved song '{title}' by {artist} to {local_path}")

        return {
            "song_id": song_id,
            "song_name": title,
            "artist": artist,
            "seconds": seconds,
            "song_path": local_path,
            "playlist_id": playlist_id,
            "playlist_position": song_id,  #TODO maybe change this to the actual position in the playlist
        }
