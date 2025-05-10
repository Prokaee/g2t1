
import httpx
from main.communication.schemas import RoomDTO, PlaylistDTO, ClusterDTO, RaspberryPiDTO
from sqlalchemy.ext.asyncio import AsyncSession
from main.database.database_helpers import get_webapp_port_generated_id
from main.logger import setup_logger
from sqlalchemy.future import select
from main.models.Song import Song 
from typing import Tuple, Optional
from main.logger import setup_logger


logger = setup_logger(__name__)


async def build_base_url(session: AsyncSession) -> Tuple[Optional[str], Optional[str]]:
    webapp_address, webapp_port, generated_id = await get_webapp_port_generated_id(session)
    if not webapp_address or not webapp_port:
        return None, generated_id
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
        r.raise_for_status() 


        cd = r.headers.get("Content-Disposition", "")
        if "filename=" not in cd:
            logger.warning(f"Content-Disposition Header missing or 'filename=' not found for URL: {url}")
            filename = f"unknown_song_{url.split('/')[-1]}.mp3" 
        else:
            filename = cd.split("filename=")[1].strip('"')
        
        return r.content, filename


async def fetch_raspberry_pi_details(session: AsyncSession) -> RaspberryPiDTO:
    base_url, raspberry_id = await build_base_url(session)
    raw_raspberry_pi = await fetch_json(f"{base_url}/{raspberry_id}")
    return RaspberryPiDTO.parse_obj(raw_raspberry_pi)


async def fetch_cluster(session: AsyncSession) -> ClusterDTO:
    base_url, raspberry_id = await build_base_url(session)
    raw_cluster = await fetch_json(f"{base_url}/{raspberry_id}/cluster")
    return ClusterDTO.parse_obj(raw_cluster)


async def fetch_playlist1(session: AsyncSession) -> PlaylistDTO:
    base_url, raspberry_id = await build_base_url(session)
    raw_playlist = await fetch_json(f"{base_url}/{raspberry_id}/playlist1")
    return PlaylistDTO.parse_obj(raw_playlist)


async def fetch_playlist2(session: AsyncSession) -> PlaylistDTO:
    base_url, raspberry_id = await build_base_url(session)
    raw_playlist = await fetch_json(f"{base_url}/{raspberry_id}/playlist2")
    return PlaylistDTO.parse_obj(raw_playlist)


async def fetch_rooms(session: AsyncSession) -> list[RoomDTO]:
    base_url, raspberry_id = await build_base_url(session)
    raw_list = await fetch_json(f"{base_url}/{raspberry_id}/rooms")
    return [RoomDTO.parse_obj(item) for item in raw_list]