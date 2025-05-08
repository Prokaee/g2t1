#backend_http_client.py

import os
import httpx
import asyncio
from fastapi import HTTPException
from sqlalchemy.ext.asyncio import AsyncSession
from main.database.database_helpers import get_webapp_port_generated_id
from main.logger import setup_logger
from sqlalchemy.future import select
from main.models.Song import Song 
from typing import Tuple
from main.logger import setup_logger

logger = setup_logger()

SONG_DIRECTORY = "main/songs"

async def build_base_url(session: AsyncSession) -> str:
    webapp_address, webapp_port, generated_id = await get_webapp_port_generated_id(session)
    if not webapp_address or not webapp_port:
        logger.warning("build_base_url: webapp_address oder webapp_port nicht in StateFile gefunden.")
        return None, generated_id # Gib zumindest die ID zurück, falls vorhanden
    
    # Füge das Protokoll hinzu! Annahme: http
    base_url_with_protocol = f"http://{webapp_address}:{webapp_port}/device/raspberry-pi"
    return base_url_with_protocol, generated_id


async def fetch_json(endpoint: str) -> dict:
    async with httpx.AsyncClient(timeout=5.0) as client:
        response = await client.get(endpoint)
        response.raise_for_status()
        return response.json()

async def download_song_bytes(url: str) -> Tuple[bytes, str]:
    """
    Lädt Song-Bytes von der gegebenen URL herunter.
    Extrahiert den Dateinamen aus dem Content-Disposition Header.
    """
    async with httpx.AsyncClient(timeout=60.0) as client: # Timeout für Downloads auf 60 idk vllt höher
        r = await client.get(url)
        r.raise_for_status() # Löst Fehler aus für 4xx/5xx Status Codes


        cd = r.headers.get("Content-Disposition", "")
        if "filename=" not in cd:
            logger.warning(f"Content-Disposition Header missing or 'filename=' not found for URL: {url}")
            filename = f"unknown_song_{url.split('/')[-1]}.mp3" # Beispielhafter Default
            # raise HTTPException(500, "Filename missing in Content-Disposition") # Alternative
        else:
            filename = cd.split("filename=")[1].strip('"')
        
        return r.content, filename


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