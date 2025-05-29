

import httpx
import asyncio
from typing import Optional, List, Type, TypeVar, Tuple, Any
import json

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
    if not address.startswith(('http://', 'https://')):
        address = f"http://{address}" 
    return f"{address}:{port}/device/raspberry-pi", gen_id


async def fetch_json(endpoint: str, timeout: float = 5.0) -> Optional[Any]:
    """
    Fetches JSON data from a given endpoint. Can return a dict, a list, or None.
    """
    response_text_for_logging = ""
    try:
        async with httpx.AsyncClient(timeout=timeout) as client:
            resp = await client.get(endpoint)
            response_text_for_logging = resp.text
            resp.raise_for_status()

            if resp.status_code == 204 or not response_text_for_logging.strip():
                logger.info(f"No JSON content from {endpoint} (status: {resp.status_code}). Assuming no data.")
                return None

            return resp.json()
    except httpx.HTTPStatusError as e:
        logger.warning(f"HTTP {e.response.status_code} error for {endpoint}: {e.response.text[:200]}")
    except httpx.RequestError as e:
        logger.warning(f"Request error at {endpoint}: {e}")
    except json.JSONDecodeError as e:
        logger.error(f"JSON decoding error for {endpoint}: {e}. Response text was: '{response_text_for_logging[:200]}...'")
    except Exception as e:
        logger.error(f"Unexpected error fetching or processing {endpoint}: {e}", exc_info=True)
    return None


async def _fetch_dto(session: AsyncSession,path: str,dto_cls: Type[T]) -> Optional[T]:
    base, gen_id = await build_base_url(session)
    if not base or not gen_id:
        return None
    url = f"{base}/{gen_id}{path}"
    logger.debug(f"GET {url} -> {dto_cls.__name__}")
    raw_data = await fetch_json(url) 
    logger.info(f"Raw data received for DTO {url}: {str(raw_data)[:500]}...")
    if raw_data is None:
        logger.info(f"No raw data from fetch_json for {url}, cannot parse {dto_cls.__name__}.")
        return None
    if not isinstance(raw_data, dict):
        logger.warning(f"Expected a dict for {url} to parse {dto_cls.__name__}, got {type(raw_data)}.")
        return None
    try:
        return dto_cls.parse_obj(raw_data)
    except ValidationError as e:
        logger.warning(f"Parse {dto_cls.__name__} failed for {url}: {e}\nRaw data was: {str(raw_data)[:500]}")
        return None


async def _fetch_list(session: AsyncSession,path: str,dto_cls: Type[T]) -> Optional[List[T]]:
    base, gen_id = await build_base_url(session)
    if not base or not gen_id:
        return None
    url = f"{base}/{gen_id}{path}"
    logger.debug(f"GET {url} -> List[{dto_cls.__name__}]")
    raw_response_data = await fetch_json(url)
    logger.info(f"Raw data received for List {url}: {str(raw_response_data)[:500]}...")

    if raw_response_data is None:
        logger.info(f"No raw data returned from fetch_json for list endpoint {url}.")
        return None 

    if not isinstance(raw_response_data, list):
        logger.warning(f"Expected a list for {url}, but received type {type(raw_response_data)}. Content: {str(raw_response_data)[:200]}")
        return None

    result: List[T] = []
    for item in raw_response_data:
        if not isinstance(item, dict):
            logger.warning(f"Skipping non-dictionary item in list from {url}: {str(item)[:100]}")
            continue
        try:
            result.append(dto_cls.parse_obj(item))
        except ValidationError as e:
            logger.warning(f"Skipping invalid {dto_cls.__name__} entry in list from {url}: {e}\nItem data: {str(item)[:200]}")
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
        async with httpx.AsyncClient(timeout=60.0, follow_redirects=True) as client: # follow_redirects hinzugefügt
            resp = await client.get(url)
            resp.raise_for_status()
            cd = resp.headers.get("Content-Disposition", "")
            filename = ""
            if "filename=" in cd:
                parts = cd.split('filename=')
                if len(parts) > 1:
                    fn_part = parts[1].split(';')[0].strip() 
                    if fn_part.startswith('"') and fn_part.endswith('"'):
                        filename = fn_part[1:-1]
                    else:
                        filename = fn_part
            if not filename:
                from urllib.parse import urlparse
                parsed_url = urlparse(url)
                filename = os.path.basename(parsed_url.path)
                if not filename: 
                    filename = f"unknown_song_{hash(url)}.mp3" 

            return resp.content, filename
    except Exception as e:
        logger.error(f"download_song_bytes failed for URL {url}: {e}", exc_info=True)
        return None