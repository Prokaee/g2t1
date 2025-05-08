# backend_routes.py (oder notifications.py)
import asyncio
from fastapi import APIRouter, Request, Depends, BackgroundTasks # BackgroundTasks hinzugefügt
from sqlalchemy.ext.asyncio import AsyncSession
from main.database.database import get_session
from main.logger import setup_logger
from main.communication.backend_http_client import fetch_playlist1, fetch_playlist2, fetch_cluster, fetch_rooms 
from main.core_logic.playlist_service import PlaylistService 


logger = setup_logger()
router = APIRouter()


async def task_fetch_and_process_playlist_data(session: AsyncSession, playlist_number: int):
    logger.info(f"Background task started: Fetching and processing playlist {playlist_number}")
    playlist_data = None
    try:
        if playlist_number == 1:
            playlist_data = await fetch_playlist1(session) # Ruft HTTP-Client auf
        elif playlist_number == 2:
            playlist_data = await fetch_playlist2(session) # Ruft HTTP-Client auf
        else:
            logger.error(f"Unknown playlist number: {playlist_number}")
            return

        if playlist_data:
            # Hier wird die Logik aus PlaylistService aufgerufen
            # Diese Methode sollte von async with session.begin(): umschlossen sein ODER
            # PlaylistService.process_playlist_update_from_backend sollte intern session.begin() verwenden.
            # Sicherer ist es, es hier zu tun:
            async with session.begin():
                await PlaylistService.process_playlist_update_from_backend(session, playlist_data)
            logger.info(f"Playlist {playlist_number} data processed and committed.")
        else:
            logger.warning(f"No data fetched for playlist {playlist_number} or fetch failed.")

    except Exception as e:
        logger.error(f"Error in background task for playlist {playlist_number}: {e}", exc_info=True)
        # Rollback geschieht automatisch durch session.begin(), wenn der Fehler darin auftritt.
        # Wenn der Fehler vor session.begin() auftritt, ist kein Rollback nötig.



# --- Angepasste Router-Endpunkte ---
@router.post("/notify/playlist1") # Pfad angepasst an API-Doku (angenommen /playlist1 ist ein spezieller /notify/playlist)
async def notify_playlist1_update(
    background_tasks: BackgroundTasks, # FastAPI BackgroundTasks
    session: AsyncSession = Depends(get_session)
):
    # KEIN "data = await request.json()" mehr!
    logger.info("Received /notify/playlist1 notification.")
    background_tasks.add_task(task_fetch_and_process_playlist_data, session, 1)
    return {"status": "Playlist1 notification received, processing in background."}




@router.post("/notify/playlist2")
async def notify_playlist2_update(
    background_tasks: BackgroundTasks,
    session: AsyncSession = Depends(get_session)
):
    logger.info("Received /notify/playlist2 notification.")
    background_tasks.add_task(task_fetch_and_process_playlist_data, session, 2)
    return {"status": "Playlist2 notification received, processing in background."}





async def dummy(data: dict, name: str):
    try:
        await asyncio.sleep(0.5)
        logger.info(f"[{name}] Data received: {data}")
    except Exception as e:
        logger.error(f"Error in {name} task: {e}")

@router.post("/cluster")
async def notify_cluster(request: Request):
    data = await request.json()
    asyncio.create_task(dummy(data, "notify_cluster"))
    return {"status": "Cluster update received"}

@router.post("/rooms")
async def notify_rooms(request: Request):
    data = await request.json()
    asyncio.create_task(dummy(data, "notify_rooms"))
    return {"status": "Room update received"}

@router.post("/start")
async def playback_start(request: Request):
    data = await request.json()
    asyncio.create_task(dummy(data, "playback_start"))
    return {"status": "Playback started"}

@router.post("/stop")
async def playback_stop(request: Request):
    data = await request.json()
    asyncio.create_task(dummy(data, "playback_stop"))
    return {"status": "Playback stopped"}

@router.post("/skip")
async def playback_skip(request: Request):
    data = await request.json()
    asyncio.create_task(dummy(data, "playback_skip"))
    return {"status": "Playback skipped"}
