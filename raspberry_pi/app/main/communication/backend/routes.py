# main/communication/backend_routes.py

from fastapi import APIRouter, HTTPException, Response
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Optional, Any, List, Callable, Coroutine

from main.database.database import get_provided_session, get_session # get_session for Depends if needed
from main.logger import setup_logger
from main.communication.backend.schemas import ClusterDTO, RoomDTO, PlaylistDTO # Assuming backend.schemas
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
    """
    Handles a notification to trigger a full initial synchronization
    of the Raspberry Pi with the backend data.
    This process is executed synchronously within the request.
    """
    log_name = "NotifyRaspberryPi (FullSync)"
    logger.info(f"API {log_name}: START - Performing full initial synchronization.")
    try:
        async with get_session() as session:
            await SyncService.perform_initial_synchronization(session)
        logger.info(f"API {log_name}: Full synchronization completed successfully.")
        return Response(status_code=200)
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"API {log_name}: Unhandled exception: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=f"Unexpected error during {log_name}")


@router.post("/notify/cluster")
async def notify_cluster_route():
    """
    Handles a notification to update the local cluster data.
    Fetches cluster details from the backend and processes the update.
    """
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
    """
    Handles a notification to update the local room data for the current cluster.
    Fetches room details from the backend and processes the update.
    """
    log_name = "NotifyRooms"
    logger.info(f"API {log_name}: START")
    try:
        async with get_provided_session() as session:
            cluster_id = await get_statefile_field(session, "cluster_id")
            if cluster_id is None:
                raise HTTPException(status_code=412, detail="Precondition Failed: No cluster_id set in StateFile.")
            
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


async def _handle_playlist_notification(is_playlist1: bool):
    """
    Private helper to handle notifications for updating Playlist 1 (Default) or Playlist 2 (Alternative).
    """
    playlist_number = 1 if is_playlist1 else 2
    log_name = f"NotifyPlaylist{playlist_number}"
    logger.info(f"API {log_name}: START")
    try:
        async with get_provided_session() as session:
            playlist_dto_from_fetch: Optional[PlaylistDTO] = None
            if is_playlist1:
                playlist_dto_from_fetch = await fetch_playlist1(session)
            else:
                playlist_dto_from_fetch = await fetch_playlist2(session)

            if not playlist_dto_from_fetch:
                raise HTTPException(status_code=424, detail=f"Playlist {playlist_number} fetch failed (no data or backend error).")
            
            playlist = await PlaylistService.process_playlist_update_from_backend(session, playlist_dto_from_fetch)
            if not playlist:
                raise HTTPException(status_code=500, detail=f"Playlist {playlist_number} processing failed to return a playlist object.")
            
            logger.info(f"API {log_name}: Playlist {playlist.id} processed successfully.")
            return Response(status_code=200)
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"API {log_name}: Unhandled exception: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=f"Unexpected error during {log_name}")

@router.post("/notify/playlist1")
async def notify_playlist1_route():
    """Handles a notification to update local Playlist 1 (Default) data."""
    return await _handle_playlist_notification(is_playlist1=True)

@router.post("/notify/playlist2")
async def notify_playlist2_route():
    """Handles a notification to update local Playlist 2 (Alternative) data."""
    return await _handle_playlist_notification(is_playlist1=False)


async def _handle_playback_command(
    action_func: Callable[[AsyncSession], Coroutine[Any, Any, bool]],
    action_name: str
):
    """
    Private helper to execute a playback control action and handle responses.
    """
    log_name = f"Playback{action_name.replace('_', ' ').title().replace(' ', '')}" # e.g. PlaybackStartDefault
    logger.info(f"API {log_name}: START")
    try:
        async with get_provided_session() as session:
            success = await action_func(session)
            if not success:
                raise HTTPException(status_code=409, detail=f"Playback command '{action_name}' resulted in no state change or was not applicable.")
            
            logger.info(f"API {log_name}: Command executed successfully.")
            return Response(status_code=200) # Or return a more specific success message
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"API {log_name}: Unhandled exception: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=f"Unexpected error during playback command '{action_name}'")


@router.post("/playback/start-default")
async def playback_start_default_route():
    """Handles a command to start playback of the default playlist."""
    return await _handle_playback_command(PlaybackControlService.start_default_playback, "start_default")

@router.post("/playback/start-alternative")
async def playback_start_alternative_route():
    """Handles a command to start playback of the alternative playlist."""
    return await _handle_playback_command(PlaybackControlService.start_alternative_playback, "start_alternative")

@router.post("/playback/stop")
async def playback_stop_route():
    """Handles a command to stop current playback."""
    return await _handle_playback_command(PlaybackControlService.stop_playback, "stop_playback")

@router.post("/playback/skip")
async def playback_skip_route():
    """Handles a command to skip to the next song in the current playlist."""
    return await _handle_playback_command(PlaybackControlService.skip_song, "skip_song")

@router.get("/playback-info")
async def playback_info_route():
    """
    Retrieves the current playback information/status.
    """
    log_name = "PlaybackInfo"
    logger.info(f"API {log_name}: START")
    try:
        async with get_provided_session() as session:
            playback_info = await PlaybackControlService.get_playback_info(session)
            if playback_info is None:
                raise HTTPException(status_code=404, detail="Playback info not found or no active playback.")
            
            logger.info(f"API {log_name}: Playback info retrieved successfully.")
            logger.info("Playback info: %s", playback_info)
            return playback_info 
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"API {log_name}: Unhandled exception: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=f"Unexpected error during {log_name}")

@router.get("/nightmode-info/{room_id}")
async def nightmode_info_route(room_id: int):
    """
    Retrieves the current night mode information/status.
    """
    log_name = "NightmodeInfo"
    logger.info(f"API {log_name}: START")
    try:
        async with get_provided_session() as session:
            nightmode_info = await RoomService.get_mode_state(session, room_id)
            if nightmode_info is None:
                raise HTTPException(status_code=404, detail="Night mode info not found.")
            
            logger.info(f"API {log_name}: Night mode info retrieved successfully.")
            return nightmode_info
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"API {log_name}: Unhandled exception: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=f"Unexpected error during {log_name}")