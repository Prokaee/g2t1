# main/communication/backend_routes.py

from fastapi import APIRouter, Depends, BackgroundTasks
from pydantic import ValidationError
from sqlalchemy.ext.asyncio import AsyncSession

from main.database.database import get_session
from main.logger import setup_logger

from main.communication.schemas import ClusterDTO, PlaylistNotificationDTO, RoomDTO
from main.communication.backend_http_client import (
    fetch_cluster,
    fetch_rooms,
    fetch_playlist1,
    fetch_playlist2
)

from main.core_logic.cluster_service import ClusterService
from main.core_logic.room_service import RoomService
from main.core_logic.playlist_service import PlaylistService
from main.core_logic.playback_control_service import PlaybackControlService

from main.database.database_helpers import get_statefile_field

logger = setup_logger(__name__)


notify_router = APIRouter(prefix="/notify", tags=["notify"])
playback_router = APIRouter(prefix="/playback", tags=["playback"])


async def _task_cluster(session: AsyncSession):
    log_name = "NotifyCluster"
    logger.info(f"BG TASK {log_name}: START")
    try:
        raw = await fetch_cluster(session)
        if not raw:
            logger.warning(f"BG TASK {log_name}: Empty response from backend")
            return
        try:
            dto = ClusterDTO.parse_obj(raw)
        except ValidationError as e:
            logger.error(f"BG TASK {log_name}: DTO validation error: {e}")
            return
        async with session.begin():
            cluster = await ClusterService.process_cluster_update(session, dto)
            if cluster:
                logger.info(f"BG TASK {log_name}: Cluster {cluster.id} processed")
            else:
                logger.warning(f"BG TASK {log_name}: Processing returned no object")
    except Exception as e:
        logger.error(f"BG TASK {log_name}: Unhandled exception: {e}", exc_info=True)
    finally:
        logger.info(f"BG TASK {log_name}: FINISHED")

async def _task_rooms(session: AsyncSession):
    log_name = "NotifyRooms"
    logger.info(f"BG TASK {log_name}: START")
    try:
        cluster_id = await get_statefile_field(session, "cluster_id")
        if cluster_id is None:
            logger.error(f"BG TASK {log_name}: No cluster_id in StateFile")
            return
        raw_list = await fetch_rooms(session)
        if not raw_list:
            logger.warning(f"BG TASK {log_name}: Empty room list")
            return
        dtos: list[RoomDTO] = []
        for raw in raw_list:
            try:
                dtos.append(RoomDTO.parse_obj(raw))
            except ValidationError as e:
                logger.warning(f"BG TASK {log_name}: Skipping invalid RoomDTO: {e}")
        async with session.begin():
            success = await RoomService.process_rooms_update_for_cluster(session, cluster_id, dtos)
            if success:
                logger.info(f"BG TASK {log_name}: Processed {len(dtos)} rooms")
            else:
                logger.warning(f"BG TASK {log_name}: Room processing reported failure")
    except Exception as e:
        logger.error(f"BG TASK {log_name}: Unhandled exception: {e}", exc_info=True)
    finally:
        logger.info(f"BG TASK {log_name}: FINISHED")

async def _task_playlist(
    session: AsyncSession,
    playlist_number: int,
    task_name: str
):
    logger.info(f"BG TASK {task_name}: START")
    try:
        raw = await (fetch_playlist1(session) if playlist_number == 1 else fetch_playlist2(session))
        if not raw:
            logger.warning(f"BG TASK {task_name}: Empty playlist data")
            return
        try:
            dto = PlaylistNotificationDTO.parse_obj(raw)
        except ValidationError as e:
            logger.error(f"BG TASK {task_name}: Playlist DTO validation error: {e}")
            return
        async with session.begin():
            playlist = await PlaylistService.process_playlist_update_from_backend(session, dto)
            logger.info(f"BG TASK {task_name}: Playlist {playlist.id} processed")
    except Exception as e:
        logger.error(f"BG TASK {task_name}: Unhandled exception: {e}", exc_info=True)
    finally:
        logger.info(f"BG TASK {task_name}: FINISHED")

async def _exec_playback(
    action_func,
    session: AsyncSession,
    action_name: str
):
    logger.info(f"Playback Task {action_name}: START")
    try:
        async with session.begin():
            success = await action_func(session)
            if success:
                logger.info(f"Playback Task {action_name}: Success")
            else:
                logger.warning(f"Playback Task {action_name}: No state change")
    except Exception as e:
        logger.error(f"Playback Task {action_name}: Exception: {e}", exc_info=True)
    finally:
        logger.info(f"Playback Task {action_name}: FINISHED")

@notify_router.post("/cluster", status_code=202)
async def notify_cluster_route(background_tasks: BackgroundTasks, session: AsyncSession = Depends(get_session)):
    background_tasks.add_task(_task_cluster, session)
    return {"status": "Cluster update notification received"}

@notify_router.post("/rooms", status_code=202)
async def notify_rooms_route(background_tasks: BackgroundTasks, session: AsyncSession = Depends(get_session)):
    background_tasks.add_task(_task_rooms, session)
    return {"status": "Room update notification received"}

@notify_router.post("/playlist1", status_code=202)
async def notify_playlist1_route(background_tasks: BackgroundTasks, session: AsyncSession = Depends(get_session)):
    background_tasks.add_task(_task_playlist, session, 1, "NotifyPlaylist1")
    return {"status": "Playlist1 update notification received"}

@notify_router.post("/playlist2", status_code=202)
async def notify_playlist2_route(background_tasks: BackgroundTasks, session: AsyncSession = Depends(get_session)):
    background_tasks.add_task(_task_playlist, session, 2, "NotifyPlaylist2")
    return {"status": "Playlist2 update notification received"}

# --- Playback Control Routes unter /playback ---
@playback_router.post("/start-default", status_code=202)
async def playback_start_default_route(background_tasks: BackgroundTasks, session: AsyncSession = Depends(get_session)):
    background_tasks.add_task(_exec_playback, PlaybackControlService.start_default_playlist, session, "start_default")
    return {"status": "Start default command received"}

@playback_router.post("/start-alternative", status_code=202)
async def playback_start_alternative_route(background_tasks: BackgroundTasks, session: AsyncSession = Depends(get_session)):
    background_tasks.add_task(_exec_playback, PlaybackControlService.start_alternative_playlist, session, "start_alternative")
    return {"status": "Start alternative command received"}

@playback_router.post("/stop", status_code=202)
async def playback_stop_route(background_tasks: BackgroundTasks, session: AsyncSession = Depends(get_session)):
    background_tasks.add_task(_exec_playback, PlaybackControlService.stop_playback, session, "stop_playback")
    return {"status": "Stop command received"}

@playback_router.post("/skip", status_code=202)
async def playback_skip_route(background_tasks: BackgroundTasks, session: AsyncSession = Depends(get_session)):
    background_tasks.add_task(_exec_playback, PlaybackControlService.skip_song, session, "skip_song")
    return {"status": "Skip command received"}
