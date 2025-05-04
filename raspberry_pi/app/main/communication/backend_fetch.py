import os
import httpx
import asyncio
from fastapi import HTTPException
from sqlalchemy.ext.asyncio import AsyncSession
from main.database.database_helpers import get_webapp_port_generated_id
from main.logger import setup_logger
from sqlalchemy.future import select
from main.models.Song import Song  # dein Song-Modell
from main.logger import logger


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


async def download_song_if_missing_and_fetch_song(session: AsyncSession, song_id: int, playlist_id: int, playlist_position: int) -> dict:
    """
    Prüft DB nach song_id. Lädt Song nur herunter, wenn nicht lokal vorhanden.
    Speichert neue Songs in der DB. Gibt Song-Metadaten zurück.
    """

    # Prüfen, ob der Song bereits in der DB existiert
    result = await session.execute(select(Song).where(Song.song_id == song_id))
    song_in_db = result.scalar_one_or_none()

    if song_in_db:
        logger.info(f"Song ID {song_id} bereits in DB gefunden.")
        return {
            "song_id": song_in_db.song_id,
            "song_name": song_in_db.song_name,
            "artist": song_in_db.artist,
            "seconds": song_in_db.seconds,
            "song_path": song_in_db.song_path,
            "playlist_id": playlist_id,
            "playlist_position": playlist_position
        }

    # Falls nicht vorhanden, dann downloaden
    base_url, _ = await build_base_url(session)
    url = f"{base_url}/download/song/{song_id}"

    os.makedirs(SONG_DIRECTORY, exist_ok=True)

    async with httpx.AsyncClient(timeout=5.0) as client:
        response = await client.get(url)
        response.raise_for_status()

        song_bytes = response.content
        content_disposition = response.headers.get("Content-Disposition", "")

        if "filename=" in content_disposition:
            filename = content_disposition.split("filename=")[1].strip("\"")
        else:
            raise HTTPException(status_code=500, detail="Filename missing in response headers")

        local_path = os.path.join(SONG_DIRECTORY, filename)

        # Nur speichern, wenn Datei noch nicht existiert
        if not os.path.exists(local_path):
            with open(local_path, "wb") as f:
                f.write(song_bytes)
            logger.info(f"Downloaded and saved song to {local_path}")
        else:
            logger.info(f"Song file already exists locally: {filename}")

        # Metadaten aus Dateiname parsen
        title = filename.replace(".mp3", "")
        artist = "Unknown"
        seconds = None

        if " - " in title:
            parts = title.split(" - ")
            if len(parts) == 3:
                title, artist, seconds_str = parts
                artist = artist.strip()
                try:
                    seconds = int(seconds_str.strip())
                except ValueError:
                    seconds = None

        # Neuen Song in DB eintragen
        new_song = Song(
            song_id=song_id,
            song_name=title,
            artist=artist,
            seconds=seconds,
            song_path=local_path,
            playlist_id=playlist_id,
            playlist_position=playlist_position
        )

        session.add(new_song)
        await session.commit()
        logger.info(f"Song ID {song_id} neu in DB gespeichert.")

        return {
            "song_id": song_id,
            "song_name": title,
            "artist": artist,
            "seconds": seconds,
            "song_path": local_path,
            "playlist_id": playlist_id,
            "playlist_position": playlist_position
        }
