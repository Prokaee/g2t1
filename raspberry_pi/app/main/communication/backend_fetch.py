import os
import httpx
import asyncio
from fastapi import HTTPException
from sqlalchemy.ext.asyncio import AsyncSession
from main.database.database_helpers import get_webapp_port_generated_id
from main.core_logic.song_service import download_if_missing_and_fetch
from main.logger import setup_logger
from sqlalchemy.future import select
from main.models.Song import Song 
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


async def fetch_song(session: AsyncSession, song_id: int, playlist_id: int, playlist_position: int):
    """
    Prüft DB nach song_id. Lädt Song nur herunter, wenn nicht lokal vorhanden.
    Speichert neue Songs in der DB. Gibt Song-Metadaten zurück.
    """
    await download_if_missing_and_fetch(
        session,
        song_id=song_id,
        playlist_id=playlist_id,
    )
    return
