# main/communication/backend_http_client.py

import httpx
import asyncio
from typing import Optional, List, Type, TypeVar, Tuple

from pydantic import BaseModel, ValidationError
from sqlalchemy.ext.asyncio import AsyncSession

from main.communication.backend.schemas import (
    RaspberryPiDTO, ClusterDTO, PlaylistDTO, RoomDTO
)
from main.database.statefile_crud import get_webapp_port_generated_id
from main.logger import setup_logger

logger = setup_logger(__name__)

T = TypeVar('T', bound=BaseModel)

async def build_base_url(session: AsyncSession) -> Tuple[Optional[str], Optional[str]]:
    address, port, gen_id = await get_webapp_port_generated_id(session)
    if not address or not port:
        logger.warning("build_base_url: missing address or port")
        return None, gen_id
    return f"{address}:{port}/device/raspberry-pi", gen_id


async def fetch_json(endpoint: str, timeout: float = 5.0) -> Optional[dict]:
    try:
        async with httpx.AsyncClient(timeout=timeout) as client:
            resp = await client.get(endpoint)
            resp.raise_for_status()
            return resp.json()
    except httpx.HTTPStatusError as e:
        logger.warning(f"HTTP {e.response.status_code} at {endpoint}")
    except httpx.RequestError as e:
        logger.warning(f"Request error at {endpoint}: {e}")
    except Exception as e:
        logger.error(f"Unexpected error fetching {endpoint}: {e}", exc_info=True)
    return None


async def _fetch_dto(session: AsyncSession,path: str,dto_cls: Type[T]) -> Optional[T]:
    base, gen_id = await build_base_url(session)
    if not base or not gen_id:
        return None
    url = f"{base}/{gen_id}{path}"
    logger.debug(f"GET {url} -> {dto_cls.__name__}")
    raw = await fetch_json(url)
    logger.info(f"Raw: {raw}")
    if raw is None:
        return None
    try:
        return dto_cls.parse_obj(raw)
    except ValidationError as e:
        logger.warning(f"Parse {dto_cls.__name__} failed: {e}\nRaw: {raw}")
        return None


async def _fetch_list(session: AsyncSession,path: str,dto_cls: Type[T]) -> Optional[List[T]]:
    base, gen_id = await build_base_url(session)
    if not base or not gen_id:
        return None
    url = f"{base}/{gen_id}{path}"
    logger.debug(f"GET {url} -> List[{dto_cls.__name__}]")
    
    raw_list = await fetch_json(url)
    logger.info(f"Raw list: {raw_list}")
    if not isinstance(raw_list, list):
        logger.warning(f"Expected list for {url}, got {type(raw_list)}")
        return None
    result: List[T] = []
    for item in raw_list:
        try:
            result.append(dto_cls.parse_obj(item))
        except ValidationError as e:
            logger.warning(f"Skipping invalid {dto_cls.__name__} entry: {e}\nItem: {item}")
    return result


# Public API

async def fetch_raspberry_pi_details(
    session: AsyncSession
) -> Optional[RaspberryPiDTO]:
    return await _fetch_dto(session, "", RaspberryPiDTO)


async def fetch_cluster(
    session: AsyncSession
) -> Optional[ClusterDTO]:
    return await _fetch_dto(session, "/cluster", ClusterDTO)


async def fetch_playlist1(
    session: AsyncSession
) -> Optional[PlaylistDTO]:
    return await _fetch_dto(session, "/playlist1", PlaylistDTO)


async def fetch_playlist2(
    session: AsyncSession
) -> Optional[PlaylistDTO]:
    return await _fetch_dto(session, "/playlist2", PlaylistDTO)


async def fetch_rooms(
    session: AsyncSession
) -> Optional[List[RoomDTO]]:
    return await _fetch_list(session, "/rooms", RoomDTO)


async def download_song_bytes(
    url: str
) -> Optional[Tuple[bytes, str]]:
    try:
        async with httpx.AsyncClient(timeout=60.0) as client:
            resp = await client.get(url)
            # resp.raise_for_status() #TODO UNCOMMENT FOR IF WE HAVE ACTUAL SONG DATA
            cd = resp.headers.get("Content-Disposition", "")
            filename = (cd.split("filename=")[1].strip('"') 
                        if "filename=" in cd else 
                        f"unknown_{url.split('/')[-1]}")
            return resp.content, filename
    except Exception as e:
        logger.error(f"download_song_bytes failed: {e}", exc_info=True)
        return None
