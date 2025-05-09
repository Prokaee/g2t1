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


import asyncio
from fastapi import APIRouter, Request, Depends, BackgroundTasks 
from sqlalchemy.ext.asyncio import AsyncSession
from main.database.database import get_session
from main.logger import setup_logger


from main.communication.backend_http_client import (
    fetch_playlist1, fetch_playlist2, fetch_cluster, fetch_rooms
)
from main.core_logic.playback_control_service import PlaybackControlService
from main.core_logic.playlist_service import PlaylistService

from main.models import StateFile


logger = setup_logger(__name__) 
router = APIRouter()

async def task_fetch_and_process_playlist_data(session: AsyncSession, playlist_number: int, playlist_name_for_log: str):
    """
    Background task to fetch specific playlist data from the backend and process it.

    Triggered by notification endpoints. Fetches data using the HTTP client
    and then calls the PlaylistService to synchronize the local database,
    managing the transaction with session.begin().

    Args:
        session: The database session to use for operations.
        playlist_number: Internal identifier (e.g., 1 or 2) for the playlist logic.
        playlist_name_for_log: Descriptive name for logging (e.g., "Playlist1").
    """

    logger.info(f"BG TASK {playlist_name_for_log}: START")
    try:
        statefile_in_task = await session.get(StateFile, 1)
        if statefile_in_task:
            logger.debug(f"BG TASK {playlist_name_for_log}: StateFile in task session - addr={statefile_in_task.web_server_address}, port={statefile_in_task.web_server_port}, id={statefile_in_task.webapp_assigned_device_id}")
        else:
            logger.error(f"BG TASK {playlist_name_for_log}: StateFile NOT FOUND in task session!")
    except Exception as e_state:
        logger.error(f"BG TASK {playlist_name_for_log}: Error fetching StateFile in task: {e_state}", exc_info=True)


    playlist_data = None
    try:
        if playlist_number == 1:
            logger.info(f"BG TASK {playlist_name_for_log}: Calling fetch_playlist1")
            playlist_data = await fetch_playlist1(session)
            logger.info(f"BG TASK {playlist_name_for_log}: fetch_playlist1 returned type: {type(playlist_data)}")
        elif playlist_number == 2:
            logger.info(f"BG TASK {playlist_name_for_log}: Calling fetch_playlist2")
            playlist_data = await fetch_playlist2(session)
            logger.info(f"BG TASK {playlist_name_for_log}: fetch_playlist2 returned type: {type(playlist_data)}")
        else:
            logger.error(f"BG TASK {playlist_name_for_log}: Unknown playlist number: {playlist_number}")
            return

        if playlist_data:
            logger.info(f"BG TASK {playlist_name_for_log}: Data received, proceeding to PlaylistService. Data: {str(playlist_data)[:200]}...") # Logge einen Teil der Daten
            async with session.begin():
                logger.info(f"BG TASK {playlist_name_for_log}: Calling PlaylistService.process_playlist_update_from_backend")
                await PlaylistService.process_playlist_update_from_backend(session, playlist_data)
            logger.info(f"BG TASK {playlist_name_for_log}: PlaylistService processing complete and committed.")
        else:
            logger.warning(f"BG TASK {playlist_name_for_log}: No data returned from fetch_playlist function. Skipping processing.")

    except Exception as e:
        logger.error(f"BG TASK {playlist_name_for_log}: Unhandled EXCEPTION in task: {e}", exc_info=True)
    finally:
        logger.info(f"BG TASK {playlist_name_for_log}: FINISHED")


@router.post("/notify/playlist1")
async def notify_playlist1_update(
    background_tasks: BackgroundTasks,
    session: AsyncSession = Depends(get_session)
):
    """Handle notification for Playlist 1 update, triggering data fetch in background."""
    logger.info("/notify/playlist1 handler CALLED.") # Klares Log für den Handler-Aufruf
    background_tasks.add_task(task_fetch_and_process_playlist_data, session, 1, "Playlist1")
    return {"status": "Playlist1 notification received, processing initiated."}


@router.post("/notify/playlist2")
async def notify_playlist2_update(
    background_tasks: BackgroundTasks,
    session: AsyncSession = Depends(get_session)
):
    """Handle notification for Playlist 2 update, triggering data fetch in background."""
    logger.info("/notify/playlist2 handler CALLED.")
    background_tasks.add_task(task_fetch_and_process_playlist_data, session, 2, "Playlist2")
    return {"status": "Playlist2 notification received, processing initiated."}


async def _execute_playback_action(action_func, session: AsyncSession, action_name: str):
    """Generic wrapper to execute a playback action and commit."""
    logger.info(f"Background task for {action_name} started.")
    try:
        async with session.begin(): 
            success = await action_func(session)
            if success:
                logger.info(f"Playback action '{action_name}' processed successfully (state updated).")
            else:
                logger.warning(f"Playback action '{action_name}' did not result in a successful state change.")
    except Exception as e:
        logger.error(f"Exception in playback action task '{action_name}': {e}", exc_info=True)
    finally:
        logger.info(f"Background task for {action_name} finished.")


@router.post("/start")
async def playback_start_route(background_tasks: BackgroundTasks, session: AsyncSession = Depends(get_session)):
    """Handle command to start playback by calling PlaybackControlService."""
    logger.info("Received /playback/start command.")
    background_tasks.add_task(_execute_playback_action, PlaybackControlService.start_playback, session, "start_playback")
    return {"status": "Playback start command received, processing in background."}

@router.post("/stop")
async def playback_stop_route(background_tasks: BackgroundTasks, session: AsyncSession = Depends(get_session)):
    """Handle command to stop playback by calling PlaybackControlService."""
    logger.info("Received /playback/stop command.")
    background_tasks.add_task(_execute_playback_action, PlaybackControlService.stop_playback, session, "stop_playback")
    return {"status": "Playback stop command received, processing in background."}

@router.post("/skip")
async def playback_skip_route(background_tasks: BackgroundTasks, session: AsyncSession = Depends(get_session)):
    """Handle command to skip to the next song by calling PlaybackControlService."""
    logger.info("Received /playback/skip command.")
    background_tasks.add_task(_execute_playback_action, PlaybackControlService.skip_song, session, "skip_song")
    return {"status": "Playback skip command received, processing in background."}

async def dummy(data: dict, name: str):
    """Placeholder async function for logging received data."""
    try:
        await asyncio.sleep(0.5)
        logger.info(f"[{name}] Data received: {data}")
    except Exception as e:
        logger.error(f"Error in {name} task: {e}")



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