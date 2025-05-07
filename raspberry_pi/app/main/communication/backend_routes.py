# routes/notify_playback.py
from fastapi import APIRouter, Request, Depends
import asyncio
from main.logger import setup_logger
from sqlalchemy.ext.asyncio import AsyncSession
#from main.core_logic.playlist_service import PlaylistService
from main.database.database import get_session


logger = setup_logger()
router = APIRouter()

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

@router.post("/playlist1")
async def notify_playlist1(request: Request,session: AsyncSession = Depends(get_session)):
    data = await request.json()
    #asyncio.create_task(PlaylistService.process_playlist1_update(session, data))
    return {"status": "Playlist1 update received"}

@router.post("/playlist2")
async def notify_playlist2(request: Request,session: AsyncSession = Depends(get_session)):
    data = await request.json()
    #asyncio.create_task(PlaylistService.process_playlist2_update(session, data))
    return {"status": "Playlist2 update received"}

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
