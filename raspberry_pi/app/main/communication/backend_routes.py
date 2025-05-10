# main/communication/backend_routes.py
"""
Defines FastAPI routes for handling notifications and playback commands from the backend.
"""

import asyncio
from fastapi import APIRouter, Request, Depends, BackgroundTasks # Request hier wieder für die Dummies
from sqlalchemy.ext.asyncio import AsyncSession
from main.database.database import get_session
from main.logger import setup_logger

# Import HTTP client functions
from main.communication.backend_http_client import (
    fetch_playlist1, fetch_playlist2, fetch_cluster, fetch_rooms # Behalte alle für Vollständigkeit
)
# Import Services
from main.core_logic.playlist_service import PlaylistService
from main.core_logic.playback_control_service import PlaybackControlService

# Import Model for type hints and direct access if needed
from main.models import StateFile

logger = setup_logger(__name__)
router = APIRouter()


# --- Task for Playlist Data Processing ---
async def task_fetch_and_process_playlist_data(session: AsyncSession, playlist_number: int, playlist_name_for_log: str):
    """
    Background task to fetch specific playlist data and process it.
    Called by /notify/playlist1 and /notify/playlist2.
    """
    logger.info(f"BG TASK {playlist_name_for_log}: START - Fetching and processing playlist data.")
    try:
        # Optional: Check StateFile for debugging
        statefile_in_task = await session.get(StateFile, 1)
        if statefile_in_task:
            logger.debug(f"BG TASK {playlist_name_for_log}: StateFile in task session - addr={statefile_in_task.web_server_address}, port={statefile_in_task.web_server_port}, id={statefile_in_task.webapp_assigned_device_id}")
        else:
            logger.error(f"BG TASK {playlist_name_for_log}: StateFile NOT FOUND in task session! This might cause issues in sub-functions.")
            return 

        playlist_data = None
        if playlist_number == 1: # Corresponds to Cluster's Playlist 1 (Default)
            logger.info(f"BG TASK {playlist_name_for_log}: Calling fetch_playlist1.")
            playlist_data = await fetch_playlist1(session)
        elif playlist_number == 2: # Corresponds to Cluster's Playlist 2 (Alternative)
            logger.info(f"BG TASK {playlist_name_for_log}: Calling fetch_playlist2.")
            playlist_data = await fetch_playlist2(session)
        else:
            logger.error(f"BG TASK {playlist_name_for_log}: Unknown playlist number: {playlist_number}.")
            return

        if playlist_data:
            logger.info(f"BG TASK {playlist_name_for_log}: Data received from backend, type: {type(playlist_data)}. Processing with PlaylistService.")
            async with session.begin():
                await PlaylistService.process_playlist_update_from_backend(session, playlist_data)
            logger.info(f"BG TASK {playlist_name_for_log}: PlaylistService processing complete and committed.")
        else:
            logger.warning(f"BG TASK {playlist_name_for_log}: No data returned from fetch_playlist function. Skipping processing.")
    except Exception as e:
        logger.error(f"BG TASK {playlist_name_for_log}: Unhandled EXCEPTION: {e}", exc_info=True)
    finally:
        logger.info(f"BG TASK {playlist_name_for_log}: FINISHED.")


# --- Generic Task Wrapper for Playback Actions ---
async def _execute_playback_action(action_func, session: AsyncSession, action_name: str):
    """Wrapper to execute a playback service method, managing transaction and logging."""
    logger.info(f"Playback Action Task '{action_name}': START")
    try:
        async with session.begin():
            success = await action_func(session) 
            if success:
                logger.info(f"Playback Action Task '{action_name}': Service method executed successfully (state updated).")
            else:
                logger.warning(f"Playback Action Task '{action_name}': Service method indicated no state change or failure.")
    except Exception as e:
        logger.error(f"Playback Action Task '{action_name}': EXCEPTION: {e}", exc_info=True)
    finally:
        logger.info(f"Playback Action Task '{action_name}': FINISHED")


# --- Notification Routes (Prefix: /notify) ---
@router.post("/playlist1") 
async def notify_playlist1_update( 
    background_tasks: BackgroundTasks,
    session: AsyncSession = Depends(get_session)
):
    """Handle notification for Cluster's default Playlist (Playlist 1) update."""
    logger.info("Received /notify/playlist1 (Cluster's Playlist 1) notification.")
    background_tasks.add_task(task_fetch_and_process_playlist_data, session, 1, "NotifyPlaylist1")
    return {"status": "Playlist1 (default) notification received, processing initiated."}

@router.post("/playlist2")
async def notify_playlist2_update( 
    background_tasks: BackgroundTasks,
    session: AsyncSession = Depends(get_session)
):
    """Handle notification for Cluster's alternative Playlist (Playlist 2) update."""
    logger.info("Received /notify/playlist2 (Cluster's Playlist 2) notification.")
    background_tasks.add_task(task_fetch_and_process_playlist_data, session, 2, "NotifyPlaylist2")
    return {"status": "Playlist2 (alternative) notification received, processing initiated."}





# --- Playback Control Routes (Prefix: /playback) ---
@router.post("/start-default") # NEUER Endpunkt
async def playback_start_default_route(background_tasks: BackgroundTasks, session: AsyncSession = Depends(get_session)):
    """Handle command to start playback of the cluster's default playlist."""
    logger.info("Received /playback/start-default command.")
    background_tasks.add_task(_execute_playback_action, PlaybackControlService.start_default_playlist, session, "start_default_playlist")
    return {"status": "Start default playlist command received."}

@router.post("/start-alternative") # NEUER Endpunkt
async def playback_start_alternative_route(background_tasks: BackgroundTasks, session: AsyncSession = Depends(get_session)):
    """Handle command to start playback of the cluster's alternative playlist."""
    logger.info("Received /playback/start-alternative command.")
    background_tasks.add_task(_execute_playback_action, PlaybackControlService.start_alternative_playlist, session, "start_alternative_playlist")
    return {"status": "Start alternative playlist command received."}

@router.post("/stop") # Bleibt, verwendet jetzt _execute_playback_action
async def playback_stop_route( # Name beibehalten wie in deinem ursprünglichen Code
    background_tasks: BackgroundTasks, 
    session: AsyncSession = Depends(get_session)
):
    """Handle command to stop playback."""
    logger.info("Received /playback/stop command.")
    background_tasks.add_task(_execute_playback_action, PlaybackControlService.stop_playback, session, "stop_playback")
    return {"status": "Playback stop command received."}

@router.post("/skip") # Bleibt, verwendet jetzt _execute_playback_action
async def playback_skip_route( # Name beibehalten wie in deinem ursprünglichen Code
    background_tasks: BackgroundTasks, 
    session: AsyncSession = Depends(get_session)
):
    """Handle command to skip to the next song."""
    logger.info("Received /playback/skip command.")
    background_tasks.add_task(_execute_playback_action, PlaybackControlService.skip_song, session, "skip_song")
    return {"status": "Playback skip command received."}


# --- Dummy-Funktion und unveränderte /notify/cluster, /notify/rooms ---
async def dummy(data: dict, name: str): # Behalte `data` hier für diese Dummies
    """Placeholder async function for logging received data (used by unmodified routes)."""
    try:
        await asyncio.sleep(0.5)
        logger.info(f"[{name}] Dummy task processed data: {data}")
    except Exception as e:
        logger.error(f"Error in dummy task '{name}': {e}")

@router.post("/cluster") # Unverändert, erwartet JSON Body und verwendet alte dummy Funktion
async def notify_cluster(request: Request): # Behält request: Request
    """Handle notification for cluster updates (currently uses dummy task)."""
    logger.info("Received /notify/cluster notification.")
    data = await request.json() # Erwartet hier weiterhin einen Body
    asyncio.create_task(dummy(data, "notify_cluster_dummy"))
    return {"status": "Cluster update notification received"}

@router.post("/rooms") # Unverändert, erwartet JSON Body und verwendet alte dummy Funktion
async def notify_rooms(request: Request): # Behält request: Request
    """Handle notification for room updates (currently uses dummy task)."""
    logger.info("Received /notify/rooms notification.")
    data = await request.json() # Erwartet hier weiterhin einen Body
    asyncio.create_task(dummy(data, "notify_rooms_dummy"))
    return {"status": "Room update notification received"}