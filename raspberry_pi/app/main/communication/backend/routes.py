from fastapi import APIRouter, HTTPException, Response # Depends hinzugefügt, falls get_session es braucht
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Optional, Any, List, Callable, Coroutine # Für Typ-Annotationen
from main.database.database import get_provided_session, get_session
from main.logger import setup_logger
from main.communication.backend.schemas import ClusterDTO, RoomDTO, PlaylistDTO
from main.communication.backend.http_client import (
    fetch_cluster,
    fetch_rooms,
    fetch_playlist1,
    fetch_playlist2
)
from main.services.cluster_service import ClusterService
from main.services.room_service import RoomService
from main.services.playlist_service import PlaylistService
from main.services.playback_control_service import PlaybackControlService
from main.services.sync_service import SyncService 
from main.database.statefile_crud import get_statefile_field

logger = setup_logger(__name__)
router = APIRouter()



@router.post("/notify/raspberry-pi") 
async def notify_raspberry_pi_route():
    log_name = "NotifyRaspberryPi (FullSync)"
    logger.info(f"API {log_name}: START - Performing full initial synchronization.")
    try:
        async with get_session() as session:
            await SyncService.perform_initial_synchronization(session)
        logger.info(f"API {log_name}: Full synchronization completed successfully.")
        return {"status": "Raspberry Pi full synchronization successful"}
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"API {log_name}: Unhandled exception: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=f"Unexpected error during {log_name}")


@router.post("/notify/cluster")
async def notify_cluster_route():
    log_name = "NotifyCluster"
    logger.info(f"API {log_name}: START")
    try:
        async with get_provided_session() as session:
            dto: Optional[ClusterDTO] = await fetch_cluster(session)
            if not dto:
                raise HTTPException(status_code=424, detail="Cluster fetch failed (no data or backend error)")
            
            cluster = await ClusterService.process_cluster_update(session, dto)
            if not cluster:
                raise HTTPException(status_code=500, detail="Cluster processing failed to return a cluster object")
            
            logger.info(f"API {log_name}: Cluster {cluster.id} processed successfully.")
            return Response(status_code=200)
    except HTTPException:
        raise 
    except Exception as e:
        logger.error(f"API {log_name}: Unhandled exception: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=f"Unexpected error during {log_name}")


@router.post("/notify/rooms")
async def notify_rooms_route():
    log_name = "NotifyRooms"
    logger.info(f"API {log_name}: START")
    try:
        async with get_provided_session() as session:
            cluster_id = await get_statefile_field(session, "cluster_id")
            if cluster_id is None:
                raise HTTPException(status_code=412, detail="Precondition Failed: No cluster_id set in StateFile.") # 412 Precondition Failed
            
            dtos: Optional[List[RoomDTO]] = await fetch_rooms(session)
            if dtos is None: 
                raise HTTPException(status_code=424, detail="Room data fetch failed (no data or backend error).")
            if not dtos:
                logger.info(f"API {log_name}: No rooms received from backend for cluster {cluster_id}. Processing as empty list.")
            success = await RoomService.process_rooms_update_for_cluster(session, cluster_id, dtos)
            if not success:
                raise HTTPException(status_code=500, detail="Room processing reported a failure.")
            
            logger.info(f"API {log_name}: Processed {len(dtos)} rooms for cluster {cluster_id} successfully.")
            return Response(status_code=200)
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"API {log_name}: Unhandled exception: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=f"Unexpected error during {log_name}")


async def _handle_playlist_notification():
    log_name = f"NotifyPlaylist"
    logger.info(f"API {log_name}: START")
    try:
        async with get_provided_session() as session:
            playlist_dto_from_fetch1: Optional[PlaylistDTO] = None
            playlist_dto_from_fetch2: Optional[PlaylistDTO] = None

            playlist_dto_from_fetch1 = await fetch_playlist1(session)
            playlist_dto_from_fetch2 = await fetch_playlist2(session)

            if playlist_dto_from_fetch1 is None and playlist_dto_from_fetch2 is None:
                raise HTTPException(status_code=424, detail=f"Playlist fetch failed (no data or backend error).")

            processed_playlists = []
            
            if playlist_dto_from_fetch1 is not None:
                playlist1 = await PlaylistService.process_playlist_update_from_backend(session, playlist_dto_from_fetch1)
                if playlist1:
                    processed_playlists.append(playlist1)
                    logger.info(f"API {log_name}: Playlist {playlist1.id} processed successfully.")
            
            if playlist_dto_from_fetch2 is not None:
                playlist2 = await PlaylistService.process_playlist_update_from_backend(session, playlist_dto_from_fetch2)
                if playlist2:
                    processed_playlists.append(playlist2)
                    logger.info(f"API {log_name}: Playlist {playlist2.id} processed successfully.")
            
            if not processed_playlists:
                raise HTTPException(status_code=500, detail=f"Playlist processing failed to return any playlist objects.")
            return Response(status_code=200)
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"API {log_name}: Unhandled exception: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=f"Unexpected error during {log_name}")

@router.post("/notify/playlist")
async def notify_playlist_route():
    await _handle_playlist_notification()


async def _handle_playback_command(
    action_func: Callable[[AsyncSession], Coroutine[Any, Any, bool]], # Typ für action_func
    action_name: str
):
    log_name = f"Playback{action_name.capitalize()}"
    logger.info(f"API {log_name}: START")
    try:
        async with get_provided_session() as session:
            success = await action_func(session) 
            if not success:
                raise HTTPException(status_code=409, detail=f"Playback command '{action_name}' resulted in no state change or was not applicable.")
            
            logger.info(f"API {log_name}: Command executed successfully.")
            return Response(status_code=200)
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"API {log_name}: Unhandled exception: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=f"Unexpected error during playback command '{action_name}'")


@router.post("/playback/start-default")
async def playback_start_default_route():
    return await _handle_playback_command(PlaybackControlService.start_default_playback, "start_default")

@router.post("/playback/start-alternative")
async def playback_start_alternative_route():
    return await _handle_playback_command(PlaybackControlService.start_alternative_playback, "start_alternative")

@router.post("/playback/stop")
async def playback_stop_route():
    return await _handle_playback_command(PlaybackControlService.stop_playback, "stop_playback")

@router.post("/playback/skip")
async def playback_skip_route():
    return await _handle_playback_command(PlaybackControlService.skip_song, "skip_song")

@router.get("/playback-info")
async def playback_info_route():
    log_name = "PlaybackInfo"
    logger.info(f"API {log_name}: START")
    try:
        async with get_provided_session() as session:
            playback_info = await PlaybackControlService.get_playback_info(session)
            if not playback_info:
                raise HTTPException(status_code=404, detail="Playback info not found.")
            
            logger.info(f"API {log_name}: Playback info retrieved successfully.")
            return playback_info
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"API {log_name}: Unhandled exception: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=f"Unexpected error during {log_name}")