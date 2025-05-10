import asyncio 
from sqlalchemy.ext.asyncio import AsyncSession
from main.logger import setup_logger
from main.database.database_helpers import (
    get_statefile_field,
    set_statefile_field,
    get_next_song_in_playlist
)
from main.models import StateFile, Song
from typing import Optional

logger = setup_logger(__name__)



async def _inform_arduino_play(song_id: Optional[int]):
    """Placeholder: Informs the Arduino to start/resume playing a song."""
    if song_id is not None:
        logger.info(f"ARDUINO_HOOK: Play command for song ID {song_id} would be sent.")
    else:
        logger.warning("ARDUINO_HOOK: Play command not sent, no song ID provided (likely playlist empty).")


async def _inform_arduino_stop():
    """Placeholder: Informs the Arduino to stop playback."""
    logger.info("ARDUINO_HOOK: Stop command would be sent.")


async def _inform_arduino_skip(next_song_id: Optional[int]):
    """Placeholder: Informs the Arduino to skip to the next song."""
    if next_song_id is not None:
        logger.info(f"ARDUINO_HOOK: Skip command for next song ID {next_song_id} would be sent.")
    else:
        logger.warning("ARDUINO_HOOK: Skip command not sent, no next song (playlist likely empty).")



class PlaybackControlService:
    """Handles playback state logic and calls Arduino communication hooks."""

    @staticmethod
    async def start_playback(session: AsyncSession) -> bool:
        """
        Updates StateFile to start/resume playback and calls Arduino hook.
        Returns True if playback was initiated (a song was found), False otherwise.
        """
        logger.info("PlaybackControlService: Initiating start_playback.")
        try:
            current_playlist_id = await get_statefile_field(session, "currently_running_playlist_id")
            if current_playlist_id is None:
                default_playlist_id = await get_statefile_field(session, "default_playlist_id")
                if default_playlist_id is None:
                    logger.warning("PlaybackControlService: No current or default playlist. Cannot start.")
                    await set_statefile_field(session, "cluster_play", False) 
                    await _inform_arduino_stop() 
                    return False
                
                logger.info(f"PlaybackControlService: Setting current playlist to default ID: {default_playlist_id}")
                await set_statefile_field(session, "currently_running_playlist_id", default_playlist_id)
                await set_statefile_field(session, "currently_running_song_id", None)
            
            next_song_obj: Optional[Song] = await get_next_song_in_playlist(session)

            if next_song_obj:
                await set_statefile_field(session, "cluster_play", True)
                logger.info(f"PlaybackControlService: StateFile updated for PLAY. Current song ID: {next_song_obj.song_id}.")
                await _inform_arduino_play(next_song_obj.song_id)
                return True
            else: 
                logger.warning("PlaybackControlService: No song found (playlist empty). Setting state to STOPPED.")
                await set_statefile_field(session, "cluster_play", False)
                await set_statefile_field(session, "currently_running_song_id", None)
                await _inform_arduino_stop()
                return False
        except Exception as e:
            logger.error(f"PlaybackControlService: Exception in start_playback: {e}", exc_info=True)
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
        except Exception as e: # Catch all for robustness, assuming StateFile always exists
            logger.error(f"PlaybackControlService: Exception in stop_playback: {e}", exc_info=True)
            await _inform_arduino_stop()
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