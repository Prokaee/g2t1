# main/core_logic/song_service.py (oder wo fetch_or_create_song definiert ist)

import os # Für os.path.join
import aiofiles # Für asynchrones File I/O
import aiofiles.os # Für aiofiles.os.makedirs, aiofiles.os.stat
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Optional, Tuple # Tuple hinzugefügt

from main.communication.backend_http_client import download_song_bytes, build_base_url # ANNAHME: Diese Funktion existiert und ist korrekt importiert
from main.database.song_crud import SongManager
from main.models import Playlist, Song # Playlist hier ggf. nicht mehr nötig, wenn target_playlist entfernt wird
from main.logger import setup_logger

logger = setup_logger()

# Stelle sicher, dass SONG_DIRECTORY hier oder global zugänglich definiert ist
SONG_DIRECTORY = "/songs" # Oder besser aus einer Konfigurationsdatei

# Hilfsfunktionen, die du schon hattest und hier gebraucht werden:
async def save_to_local_async(data: bytes, filename: str) -> str:
    await aiofiles.os.makedirs(SONG_DIRECTORY, exist_ok=True)
    path = os.path.join(SONG_DIRECTORY, filename)
    # Nur schreiben, wenn Datei nicht existiert, um Überschreiben zu vermeiden, falls derselbe Song parallel verarbeitet wird
    # (Obwohl die übergeordnete Logik das verhindern sollte, ist es hier eine zusätzliche Sicherheit)
    try:
        await aiofiles.os.stat(path)
        logger.debug(f"Datei {path} existiert bereits. Überspringe Schreiben.")
    except FileNotFoundError:
        async with aiofiles.open(path, "wb") as f:
            await f.write(data)
        logger.info(f"Song-Daten in {path} gespeichert.")
    return path

def parse_metadata_from_filename(filename: str) -> Tuple[str, str, Optional[int]]:
    # Deine bestehende Implementierung hier...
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
            logger.warning(f"Konnte Sekunden nicht aus '{parts[-1]}' in Dateinamen '{filename}' parsen. Versuche Künstler und Titel.")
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
    existing_song: Optional[Song] = await SongManager.get_by_id(session, song_id)
    if existing_song:
        logger.debug(f"Song {song_id} bereits lokal in DB vorhanden.")
        return existing_song

    logger.info(f"Song {song_id} nicht lokal gefunden. Starte Download und Erstellung.")

    # --- HIER DIE ÄNDERUNG ---
    # 1. Baue die Download-URL zusammen
    #    build_base_url gibt (base_part_of_url, pi_generated_id) zurück.
    #    Der pi_generated_id wird hier nicht direkt für die Song-Download-URL benötigt,
    #    da die API /download/song/{id} ohne Pi-ID ist.
    base_pi_api_url, _ = await build_base_url(session) # Ruft build_base_url aus backend_fetch.py
    if not base_pi_api_url:
        logger.error(f"Konnte Basis-URL für Download von Song {song_id} nicht ermitteln.")
        return None
    
    # Die Song-Download-URL ist relativ zur Webapp-Basis, nicht zur Pi-spezifischen URL.
    # Annahme: base_pi_api_url ist sowas wie "http://host:port/device/raspberry-pi"
    # Wir müssen daraus die echte Basis-URL der Webapp ableiten oder eine separate Funktion dafür haben.
    # Für den Moment gehen wir davon aus, dass build_base_url die URL liefert, die wir für /download/song brauchen,
    # oder wir passen es an.
    # Gemäß API-Doku: GET /download/song/{id} unter dem Suffix http://:/device/raspberry-pi
    # Also ist die URL: {base_pi_api_url}/download/song/{song_id}
    
    song_download_url = f"{base_pi_api_url}/download/song/{song_id}"
    logger.debug(f"Versuche Song-Download von URL: {song_download_url}")

    # 2. Rufe die korrigierte download_song_bytes Funktion mit der URL auf
    try:
        # download_song_bytes erwartet nur die URL
        song_bytes, filename = await download_song_bytes(song_download_url) 
    except Exception as e: # Fange Fehler vom Download ab
        logger.error(f"Fehler beim Aufruf von download_song_bytes für URL {song_download_url}: {e}", exc_info=True)
        return None
    # --- ENDE DER ÄNDERUNG ---

    if not song_bytes or not filename:
        logger.error(f"Download für Song {song_id} von {song_download_url} fehlgeschlagen oder keine Daten/Dateinamen erhalten.")
        return None

    filepath = await save_to_local_async(song_bytes, filename)
    parsed_title, parsed_artist, parsed_seconds = parse_metadata_from_filename(filename)

    new_song = await SongManager.create(
        session,
        song_id=song_id,
        song_name=parsed_title,
        artist=parsed_artist,
        seconds=parsed_seconds,
        song_path=filepath,
    )
    logger.info(f"Neuer Song {song_id} ('{parsed_title}') für DB-Erstellung vorbereitet.")
    return new_song