import httpx
from main.logger import logger
from main.database.database_helpers import get_webapp_port_generated_id
from sqlalchemy.ext.asyncio import AsyncSession

BASE_SUFFIX = "/device/raspberry-pi"


async def build_base_url(session: AsyncSession) -> str:
    webapp_adress , webapp_port, generated_id= await get_webapp_port_generated_id(session)
    return f"{webapp_adress}:{webapp_port}", generated_id


async def fetch_json(session: AsyncSession, endpoint: str) -> dict:
    base_url, _ = await build_base_url(session)
    url = f"{base_url}{endpoint}"
    logger.debug(f"Fetching JSON from {url}")

    async with httpx.AsyncClient(timeout=5.0) as client:
        response = await client.get(url)
        response.raise_for_status()
        return response.json()


async def fetch_binary(session: AsyncSession, endpoint: str) -> bytes:
    base_url, _ = await build_base_url(session)
    url = f"{base_url}{endpoint}"
    logger.debug(f"Fetching binary data from {url}")

    async with httpx.AsyncClient(timeout=5.0) as client:
        response = await client.get(url)
        response.raise_for_status()
        return response.content



async def fetch_raspberry_pi_details(session: AsyncSession) -> dict:
    base_url, raspberry_id = await build_base_url(session)
    return await fetch_json(session, f"{base_url}/{BASE_SUFFIX}/{raspberry_id}")


async def fetch_cluster(session: AsyncSession) -> dict:
    base_url, raspberry_id = await build_base_url(session)
    return await fetch_json(session, f"{base_url}/{BASE_SUFFIX}/{raspberry_id}/cluster")


async def fetch_playlist1(session: AsyncSession) -> dict:
    base_url, raspberry_id = await build_base_url(session)
    return await fetch_json(session, f"{base_url}/{BASE_SUFFIX}/{raspberry_id}/playlist1")


async def fetch_playlist2(session: AsyncSession) -> dict:
    base_url, raspberry_id = await build_base_url(session)
    return await fetch_json(session, f"{base_url}/{BASE_SUFFIX}/{raspberry_id}/playlist2")


async def fetch_rooms(session: AsyncSession) -> list:
    base_url, raspberry_id = await build_base_url(session)
    return await fetch_json(session, f"{base_url}/{BASE_SUFFIX}/{raspberry_id}/rooms")


async def download_song(session: AsyncSession, song_id: int) -> bytes:
    return await fetch_binary(session, f"{BASE_SUFFIX}/download/song/{song_id}")
