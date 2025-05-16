import asyncio
from sqlalchemy.ext.asyncio import AsyncSession
from main.logger import setup_logger
from main.database.statefile_crud import (
    get_statefile_field,
    set_statefile_field,
    get_next_song_in_playlist
)
from main.models import Song, Cluster
from typing import Optional
from main.database.cluster_crud import ClusterManager 
from main.communication.backend.schemas import PlaybackResponseDTO
from sqlalchemy import select

logger = setup_logger(__name__)

async def _inform_arduino_play(song_id: Optional[int]):
    if song_id is not None:
        logger.info(f"ARDUINO_HOOK: Play command for song ID {song_id} would be sent.")
    else:
        logger.warning("ARDUINO_HOOK: Play command not sent, no song ID provided (likely playlist empty).")

async def _inform_arduino_stop():
    logger.info("ARDUINO_HOOK: Stop command would be sent.")

async def _inform_arduino_skip(next_song_id: Optional[int]):
    if next_song_id is not None:
        logger.info(f"ARDUINO_HOOK: Skip command for next song ID {next_song_id} would be sent.")
    else:
        logger.warning("ARDUINO_HOOK: Skip command not sent, no next song (playlist likely empty).")


class PlaybackControlService:
    """Handles playback state logic and calls Arduino communication hooks."""

    @staticmethod
    async def _handle_playback_initiation(
        session: AsyncSession,
        target_playlist_id: Optional[int],
        action_description: str
    ) -> bool:
        """
        Private helper to handle the common logic of starting playback for a given playlist ID.
        """
        if target_playlist_id is None:
            logger.warning(f"PlaybackControlService: No target playlist ID provided for {action_description}. Cannot start.")
            await set_statefile_field(session, "cluster_play", False)
            await _inform_arduino_stop()
            return False

        logger.info(f"PlaybackControlService: Setting current playlist to ID {target_playlist_id} for {action_description}.")
        await set_statefile_field(session, "currently_running_playlist_id", target_playlist_id)
        await set_statefile_field(session, "currently_running_song_id", None) # Reset song for new playlist start

        next_song_obj: Optional[Song] = await get_next_song_in_playlist(session)

        if next_song_obj:
            await set_statefile_field(session, "cluster_play", True)
            logger.info(f"PlaybackControlService: StateFile updated for PLAY ({action_description}). Current song ID: {next_song_obj.song_id}.")
            await _inform_arduino_play(next_song_obj.song_id)
            return True
        else:
            logger.warning(f"PlaybackControlService: No song found in playlist ID {target_playlist_id} ({action_description}). Setting state to STOPPED.")
            await set_statefile_field(session, "cluster_play", False)
            await set_statefile_field(session, "currently_running_song_id", None) # Sicherstellen, dass es None ist
            await _inform_arduino_stop()
            return False

    @staticmethod
    async def _get_cluster_and_playlist_id(
        session: AsyncSession,
        playlist_selector: int 
    ) -> Optional[int]:
        """
        Private helper to fetch the cluster and a specific playlist ID from it.
        Returns the playlist ID or None if not found/configured.
        """
        cluster_id = await get_statefile_field(session, "cluster_id")
        if cluster_id is None:
            logger.warning("PlaybackControlService: No Cluster ID found in StateFile.")
            return None
        cluster_obj: Optional[Cluster] = await ClusterManager().get_by_id(session, cluster_id) 

        if cluster_obj is None:
            logger.warning(f"PlaybackControlService: No Cluster found with ID {cluster_id}.")
            return None

        if playlist_selector == 1:
            if not cluster_obj.playlist1_id:
                logger.warning(f"PlaybackControlService: Cluster {cluster_id} has no default playlist (playlist1_id) configured.")
                return None
            return cluster_obj.playlist1_id
        elif playlist_selector == 2:
            if not cluster_obj.playlist2_id:
                logger.warning(f"PlaybackControlService: Cluster {cluster_id} has no alternative playlist (playlist2_id) configured.")
                return None
            return cluster_obj.playlist2_id
        else:
            logger.error(f"PlaybackControlService: Invalid playlist_selector '{playlist_selector}'.")
            return None


    @staticmethod
    async def start_default_playback(session: AsyncSession) -> bool:
        """
        Updates StateFile to start playback with the default playlist (playlist1).
        Returns True if playback was initiated, False otherwise.
        """
        logger.info("PlaybackControlService: Initiating start_default_playback.")
        try:
            default_playlist_id = await PlaybackControlService._get_cluster_and_playlist_id(session, 1)
            if default_playlist_id is None:
                await set_statefile_field(session, "cluster_play", False)
                await _inform_arduino_stop()
                return False
            
            return await PlaybackControlService._handle_playback_initiation(session, default_playlist_id, "default playback")
        except Exception as e:
            logger.error(f"PlaybackControlService: Exception in start_default_playback: {e}", exc_info=True)
            try:
                await set_statefile_field(session, "cluster_play", False)
            except Exception as e_state:
                logger.error(f"PlaybackControlService: Critical - Failed to set cluster_play to False on error: {e_state}")
            await _inform_arduino_stop()
            return False

    @staticmethod
    async def start_alternative_playback(session: AsyncSession) -> bool:
        """
        Updates StateFile to start playback with the alternative playlist (playlist2).
        Returns True if playback was initiated, False otherwise.
        """
        logger.info("PlaybackControlService: Initiating start_alternative_playback.")
        try:
            alternative_playlist_id = await PlaybackControlService._get_cluster_and_playlist_id(session, 2)
            if alternative_playlist_id is None:
                await set_statefile_field(session, "cluster_play", False)
                await _inform_arduino_stop()
                return False

            return await PlaybackControlService._handle_playback_initiation(session, alternative_playlist_id, "alternative playback")
        except Exception as e:
            logger.error(f"PlaybackControlService: Exception in start_alternative_playback: {e}", exc_info=True)
            try:
                await set_statefile_field(session, "cluster_play", False)
            except Exception as e_state:
                logger.error(f"PlaybackControlService: Critical - Failed to set cluster_play to False on error: {e_state}")
            await _inform_arduino_stop()
            return False

    @staticmethod 
    async def stop_playback(session: AsyncSession) -> bool:
        """Updates StateFile to stop playback and calls Arduino hook."""
        logger.info("PlaybackControlService: Initiating stop_playback.")
        try:
            await set_statefile_field(session, "cluster_play", False)
            logger.info("PlaybackControlService: StateFile.cluster_play set to FALSE.")
            await _inform_arduino_stop()
            return True
        except Exception as e:
            logger.error(f"PlaybackControlService: Exception in stop_playback: {e}", exc_info=True)
            await _inform_arduino_stop() # Sicherstellen, dass Stop versucht wird
            return False

    @staticmethod
    async def skip_song(session: AsyncSession) -> bool:
        """Updates StateFile for skipping song and calls Arduino hook."""
        logger.info("PlaybackControlService: Initiating skip_song.")
        try:
            current_playlist_id = await get_statefile_field(session, "currently_running_playlist_id")
            if current_playlist_id is None:
                logger.warning("PlaybackControlService: No current playlist. Cannot skip. Setting state to STOPPED.")
                await set_statefile_field(session, "cluster_play", False)
                await _inform_arduino_stop()
                return False

            logger.info(f"PlaybackControlService: Getting next song for playlist {current_playlist_id}.")
            next_song_obj: Optional[Song] = await get_next_song_in_playlist(session)

            if next_song_obj:
                await set_statefile_field(session, "cluster_play", True)
                logger.info(f"PlaybackControlService: StateFile updated for SKIP. Next song ID: {next_song_obj.song_id}. Playback state TRUE.")
                await _inform_arduino_skip(next_song_obj.song_id)
                return True
            else:
                logger.warning("PlaybackControlService: No next song to skip to (playlist empty). Setting state to STOPPED.")
                await set_statefile_field(session, "cluster_play", False)
                await set_statefile_field(session, "currently_running_song_id", None)
                await _inform_arduino_stop()
                return False
        except Exception as e:
            logger.error(f"PlaybackControlService: Exception in skip_song: {e}", exc_info=True)
            try:
                await set_statefile_field(session, "cluster_play", False)
            except Exception as e_state:
                logger.error(f"PlaybackControlService: Critical - Failed to set cluster_play to False on error: {e_state}")
            await _inform_arduino_stop()
            return False

    @staticmethod
    async def get_playback_info(session: AsyncSession) -> Optional[PlaybackResponseDTO]:

        cluster_id = await get_statefile_field(session, "cluster_id")
        if not cluster_id:
            return None

        result = await session.execute(
            select(Cluster).where(Cluster.id == cluster_id)
        )
        cluster = result.scalar_one_or_none()
        if not cluster:
            return None

        return PlaybackResponseDTO(
            cluster_id=cluster.id,
            is_playing=bool(cluster.is_playing),
            current_song_id=cluster.current_song_id,
            current_playlist_id=cluster.current_playlist_id,
        )