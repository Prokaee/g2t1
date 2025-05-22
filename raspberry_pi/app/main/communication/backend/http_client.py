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
    """
    Constructs the base URL for API calls to this Raspberry Pi's device endpoints on the backend.

    This function retrieves the web application's address, port, and this device's
    generated ID from the database. It then combines them to form a base URL
    like "http://<address>:<port>/device/raspberry-pi".

    Args:
        session: The SQLAlchemy async session for database access.

    Returns:
        A tuple containing the constructed base URL (str) and the generated ID (str)
        if address and port are found. Otherwise, returns (None, generated_id).
    """
    address, port, gen_id = await get_webapp_port_generated_id(session)
    if not address or not port:
        logger.warning("build_base_url: missing address or port")
        return None, gen_id
    return f"{address}:{port}/device/raspberry-pi", gen_id


async def fetch_json(endpoint: str, timeout: float = 5.0) -> Optional[dict]:
    """
    Fetches JSON data from a given endpoint.

    Args:
        endpoint: The URL to fetch JSON data from.
        timeout: The timeout in seconds for the HTTP request.

    Returns:
        A dictionary parsed from the JSON response if successful,
        otherwise None if an HTTP error, request error, or parsing error occurs.
    """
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
    """
    Private helper to fetch JSON from a backend endpoint and parse it into a DTO.

    The final URL is constructed using the base URL for this Raspberry Pi,
    its generated ID, and the provided path segment.

    Args:
        session: The SQLAlchemy async session.
        path: The specific path segment for the DTO (e.g., "/cluster", "/playlist1").
              For fetching RaspberryPiDTO itself, path can be an empty string.
        dto_cls: The Pydantic DTO class to parse the JSON response into.

    Returns:
        An instance of dto_cls if fetching and parsing are successful, otherwise None.
    """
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
    """
    Private helper to fetch a list of JSON objects from a backend endpoint
    and parse each into a DTO.

    The final URL is constructed similarly to _fetch_dto.

    Args:
        session: The SQLAlchemy async session.
        path: The specific path segment for the list of DTOs (e.g., "/rooms").
        dto_cls: The Pydantic DTO class to parse individual items in the list into.

    Returns:
        A list of dto_cls instances if fetching and parsing are successful.
        Returns None if the base URL cannot be constructed, the fetch fails,
        the response is not a list, or all items fail to parse.
        Items that individually fail to parse will be skipped and logged.
    """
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


async def fetch_raspberry_pi_details(
    session: AsyncSession
) -> Optional[RaspberryPiDTO]:
    """
    Fetches the details for this Raspberry Pi from the backend.

    Args:
        session: The SQLAlchemy async session.

    Returns:
        A RaspberryPiDTO instance if successful, otherwise None.
    """
    return await _fetch_dto(session, "", RaspberryPiDTO)


async def fetch_cluster(
    session: AsyncSession
) -> Optional[ClusterDTO]:
    """
    Fetches cluster details associated with this Raspberry Pi from the backend.

    Args:
        session: The SQLAlchemy async session.

    Returns:
        A ClusterDTO instance if successful, otherwise None.
    """
    return await _fetch_dto(session, "/cluster", ClusterDTO)


async def fetch_playlist1(
    session: AsyncSession
) -> Optional[PlaylistDTO]:
    """
    Fetches Playlist 1 (Default Playlist) data associated with this Raspberry Pi's
    cluster from the backend.

    Args:
        session: The SQLAlchemy async session.

    Returns:
        A PlaylistDTO instance if successful, otherwise None.
    """
    return await _fetch_dto(session, "/playlist1", PlaylistDTO)


async def fetch_playlist2(
    session: AsyncSession
) -> Optional[PlaylistDTO]:
    """
    Fetches Playlist 2 (Alternative Playlist) data associated with this Raspberry Pi's
    cluster from the backend.

    Args:
        session: The SQLAlchemy async session.

    Returns:
        A PlaylistDTO instance if successful, otherwise None.
    """
    return await _fetch_dto(session, "/playlist2", PlaylistDTO)


async def fetch_rooms(
    session: AsyncSession
) -> Optional[List[RoomDTO]]:
    """
    Fetches a list of rooms associated with this Raspberry Pi's cluster from the backend.

    Args:
        session: The SQLAlchemy async session.

    Returns:
        A list of RoomDTO instances if successful. Items that fail parsing are skipped.
        Returns None if the overall fetch operation fails or if the response is not a list.
    """
    return await _fetch_list(session, "/rooms", RoomDTO)


async def download_song_bytes(
    url: str
) -> Optional[Tuple[bytes, str]]:
    """
    Downloads song bytes from the given URL and extracts the filename.

    The filename is preferably extracted from the 'Content-Disposition' header.
    If not available, a fallback filename is generated based on the URL.

    Args:
        url: The URL from which to download the song.

    Returns:
        A tuple containing the song bytes (bytes) and the filename (str)
        if successful, otherwise None.
    """
    try:
        async with httpx.AsyncClient(timeout=60.0) as client:
            resp = await client.get(url)
            resp.raise_for_status() 
            cd = resp.headers.get("Content-Disposition", "")
            filename = (cd.split("filename=")[1].strip('"') 
                        if "filename=" in cd else 
                        f"unknown_{url.split('/')[-1]}")
            return resp.content, filename
    except Exception as e:
        logger.error(f"download_song_bytes failed: {e}", exc_info=True)
        return None