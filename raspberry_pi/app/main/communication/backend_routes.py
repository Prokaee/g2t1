from fastapi import APIRouter, HTTPException, Depends # Depends hinzugefügt, falls get_session es braucht
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Optional, Any, List, Callable, Coroutine # Für Typ-Annotationen

# Dein Session Provider
from main.database.database import get_provided_session
from main.logger import setup_logger

# Deine DTOs und HTTP-Client-Funktionen
from main.communication.schemas import ClusterDTO, RoomDTO, PlaylistDTO
from main.communication.backend_http_client import (
    fetch_cluster,
    fetch_rooms,
    fetch_playlist1,
    fetch_playlist2
)

# Deine Service-Klassen
from main.core_logic.cluster_service import ClusterService
from main.core_logic.room_service import RoomService
from main.core_logic.playlist_service import PlaylistService
from main.core_logic.playback_control_service import PlaybackControlService
from main.core_logic.sync_service import SyncService # Für den initialen Sync

# Deine DB-Helfer
from main.database.database_helpers import get_statefile_field

logger = setup_logger(__name__)
router = APIRouter()


# --- /notify Routen ---

@router.post("/notify/raspberry-pi") # Standard 200 OK bei Erfolg, sonst HTTPException
async def notify_raspberry_pi_route():
    log_name = "NotifyRaspberryPi (FullSync)"
    logger.info(f"API {log_name}: START - Performing full initial synchronization.")
    try:
        async with get_provided_session() as session:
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
            async with session.begin():
                dto: Optional[ClusterDTO] = await fetch_cluster(session)
                if not dto:
                    raise HTTPException(status_code=424, detail="Cluster fetch failed (no data or backend error)")
                
                cluster = await ClusterService.process_cluster_update(session, dto)
                if not cluster:
                    raise HTTPException(status_code=500, detail="Cluster processing failed to return a cluster object")
                
                logger.info(f"API {log_name}: Cluster {cluster.id} processed successfully.")
                return {"status": f"Cluster {cluster.id} processed successfully"}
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
            async with session.begin(): 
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
                return {"status": f"Processed {len(dtos)} rooms for cluster {cluster_id} successfully"}
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"API {log_name}: Unhandled exception: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=f"Unexpected error during {log_name}")


async def _handle_playlist_notification(playlist_number: int, log_name_suffix: str):
    log_name = f"NotifyPlaylist{log_name_suffix}"
    logger.info(f"API {log_name} (Playlist {playlist_number}): START")
    try:
        async with get_provided_session() as session:
            async with session.begin(): 
                playlist_dto_from_fetch: Optional[PlaylistDTO] = None
                if playlist_number == 1:
                    playlist_dto_from_fetch = await fetch_playlist1(session)
                elif playlist_number == 2:
                    playlist_dto_from_fetch = await fetch_playlist2(session)
                else: 
                    raise HTTPException(status_code=500, detail="Invalid playlist number for notification.")
                if not playlist_dto_from_fetch:
                    raise HTTPException(status_code=424, detail=f"Playlist {playlist_number} fetch failed (no data or backend error).")
                
                playlist = await PlaylistService.process_playlist_update_from_backend(session, playlist_dto_from_fetch)
                if not playlist:
                    raise HTTPException(status_code=500, detail=f"Playlist {playlist_number} processing failed to return a playlist object.")
                
                logger.info(f"API {log_name}: Playlist {playlist.id} processed successfully.")
                return {"status": f"Playlist {playlist.id} (System Playlist {playlist_number}) processed successfully"}
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"API {log_name}: Unhandled exception: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=f"Unexpected error during {log_name}")


@router.post("/notify/playlist1")
async def notify_playlist1_route():
    return await _handle_playlist_notification(1, "1")


@router.post("/notify/playlist2")
async def notify_playlist2_route():
    return await _handle_playlist_notification(2, "2")


# --- Playback Control Routes ---
# Helper für Playback-Befehle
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
            return {"status": f"Playback command '{action_name}' executed successfully"}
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