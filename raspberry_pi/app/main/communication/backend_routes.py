import asyncio
from fastapi import APIRouter, Request, Depends, BackgroundTasks
from sqlalchemy.ext.asyncio import AsyncSession
from main.database.database import get_session
from main.logger import setup_logger
from main.communication.backend_http_client import (
    fetch_playlist1, fetch_playlist2, fetch_cluster, fetch_rooms
)
from main.core_logic.playlist_service import PlaylistService

logger = setup_logger(__name__)
router = APIRouter()

async def task_fetch_and_process_playlist_data(session: AsyncSession, playlist_number: int):
    """
    Background task to fetch specific playlist data from the backend and process it.

    Triggered by notification endpoints. Fetches data using the HTTP client
    and then calls the PlaylistService to synchronize the local database,
    managing the transaction with session.begin().

    Args:
        session: The database session to use for operations.
        playlist_number: Identifier (1 or 2) for the specific playlist to fetch.
    """
    logger.info(f"Background task started: Fetching and processing playlist {playlist_number}")
    playlist_data = None
    try:
        if playlist_number == 1:
            playlist_data = await fetch_playlist1(session)
        elif playlist_number == 2:
            playlist_data = await fetch_playlist2(session)
        else:
            logger.error(f"Unknown playlist number requested for fetch: {playlist_number}")
            return

        if playlist_data:
            async with session.begin():
                await PlaylistService.process_playlist_update_from_backend(session, playlist_data)
            logger.info(f"Playlist {playlist_number} data processed and committed.")
        else:
            logger.warning(f"No data fetched for playlist {playlist_number} or fetch failed.")

    except Exception as e:
        logger.error(f"Error in background task for playlist {playlist_number}: {e}", exc_info=True)


@router.post("/notify/playlist1")
async def notify_playlist1_update(
    background_tasks: BackgroundTasks,
    session: AsyncSession = Depends(get_session)
):
    """Handle notification for Playlist 1 update, triggering data fetch."""
    logger.info("Received /notify/playlist1 notification.")
    background_tasks.add_task(task_fetch_and_process_playlist_data, session, 1)
    return {"status": "Playlist1 notification received, processing in background."}


@router.post("/notify/playlist2")
async def notify_playlist2_update(
    background_tasks: BackgroundTasks,
    session: AsyncSession = Depends(get_session)
):
    """Handle notification for Playlist 2 update, triggering data fetch."""
    logger.info("Received /notify/playlist2 notification.")
    background_tasks.add_task(task_fetch_and_process_playlist_data, session, 2)
    return {"status": "Playlist2 notification received, processing in background."}


async def dummy(data: dict, name: str):
    """Placeholder async function for logging received data."""
    try:
        await asyncio.sleep(0.5)
        logger.info(f"[{name}] Data received: {data}")
    except Exception as e:
        logger.error(f"Error in {name} task: {e}")


# --- Placeholder/Direct Command Routes ---

@router.post("/cluster")
async def notify_cluster(request: Request):
    """Handle notification for cluster updates (currently uses dummy task)."""
    # TODO: Implement background task to fetch and process cluster data using fetch_cluster
    data = await request.json()
    asyncio.create_task(dummy(data, "notify_cluster"))
    return {"status": "Cluster update notification received"}


@router.post("/rooms")
async def notify_rooms(request: Request):
    """Handle notification for room updates (currently uses dummy task)."""
    # TODO: Implement background task to fetch and process room data using fetch_rooms
    data = await request.json()
    asyncio.create_task(dummy(data, "notify_rooms"))
    return {"status": "Room update notification received"}


@router.post("/start")
async def playback_start(request: Request):
    """Handle command to start playback (currently uses dummy task)."""
    # TODO: Implement actual playback start logic
    data = await request.json()
    asyncio.create_task(dummy(data, "playback_start"))
    return {"status": "Playback start command received"}


@router.post("/stop")
async def playback_stop(request: Request):
    """Handle command to stop playback (currently uses dummy task)."""
    # TODO: Implement actual playback stop logic
    data = await request.json()
    asyncio.create_task(dummy(data, "playback_stop"))
    return {"status": "Playback stop command received"}


@router.post("/skip")
async def playback_skip(request: Request):
    """Handle command to skip playback (currently uses dummy task)."""
    # TODO: Implement actual playback skip logic
    data = await request.json()
    asyncio.create_task(dummy(data, "playback_skip"))
    return {"status": "Playback skip command received"}