# main/core_logic/playback_control_service.py
"""
Service responsible for handling playback control logic like start, stop, skip.
Updates the application state (StateFile) accordingly and provides hooks
for actual hardware/BLE communication (e.g., to an Arduino).
"""

import asyncio # For Arduino placeholders
from sqlalchemy.ext.asyncio import AsyncSession
from main.logger import setup_logger
from main.database.database_helpers import (
    get_statefile_field,
    set_statefile_field,
    get_next_song_in_playlist,
    get_cluster_playlist_id # NEUER IMPORT
)
from main.models import StateFile, Song
from typing import Optional

logger = setup_logger(__name__)

# --- Placeholder functions for Arduino communication (bleiben unverändert) ---
async def _inform_arduino_play(song_id: Optional[int]):
    if song_id is not None: logger.info(f"ARDUINO_HOOK: Play for song ID {song_id} would be sent.")
    else: logger.warning("ARDUINO_HOOK: Play not sent, no song ID.")

async def _inform_arduino_stop():
    logger.info("ARDUINO_HOOK: Stop command would be sent.")

async def _inform_arduino_skip(next_song_id: Optional[int]):
    if next_song_id is not None: logger.info(f"ARDUINO_HOOK: Skip for next song ID {next_song_id} would be sent.")
    else: logger.warning("ARDUINO_HOOK: Skip not sent, no next song.")
# --- End Placeholder functions ---


class PlaybackControlService:
    """Handles playback state logic and calls Arduino communication hooks."""

    @staticmethod
    async def _start_specific_playlist(session: AsyncSession, playlist_id_to_start: Optional[int], playlist_type_log: str) -> bool:
        """
        Internal helper to start a specific playlist type (default or alternative).
        """
        if playlist_id_to_start is None:
            logger.warning(f"PlaybackControlService: No {playlist_type_log} playlist ID configured/found for the cluster. Cannot start.")
            await set_statefile_field(session, "cluster_play", False)
            await _inform_arduino_stop()
            return False

        logger.info(f"PlaybackControlService: Setting current playlist to {playlist_type_log} ID: {playlist_id_to_start}")
        await set_statefile_field(session, "currently_running_playlist_id", playlist_id_to_start)
        await set_statefile_field(session, "currently_running_song_id", None) # Ensure first song is fetched by get_next

        next_song_obj: Optional[Song] = await get_next_song_in_playlist(session)

        if next_song_obj:
            await set_statefile_field(session, "cluster_play", True)
            logger.info(f"PlaybackControlService: StateFile updated for PLAY ({playlist_type_log}). Current song ID: {next_song_obj.song_id}.")
            await _inform_arduino_play(next_song_obj.song_id)
            return True
        else:
            logger.warning(f"PlaybackControlService: No song found in {playlist_type_log} (ID: {playlist_id_to_start}). Setting state to STOPPED.")
            await set_statefile_field(session, "cluster_play", False)
            await set_statefile_field(session, "currently_running_song_id", None)
            # current_playlist_id bleibt auf der leeren Playlist, bis eine andere gestartet wird
            await _inform_arduino_stop()
            return False

    @staticmethod
    async def start_default_playlist(session: AsyncSession) -> bool:
        """
        Updates StateFile to start playback of the cluster's default playlist (playlist1)
        and calls Arduino hook.
        """
        logger.info("PlaybackControlService: Initiating start_default_playlist logic.")
        try:
            # Hole die ID der Default-Playlist (playlist1) des Clusters
            default_playlist_id = await get_cluster_playlist_id(session, 1)
            return await PlaybackControlService._start_specific_playlist(session, default_playlist_id, "Default Playlist (Playlist1)")
        except Exception as e:
            logger.error(f"PlaybackControlService: Exception in start_default_playlist: {e}", exc_info=True)
            try:
                await set_statefile_field(session, "cluster_play", False)
            except Exception as e_state:
                logger.error(f"PlaybackControlService: Critical - Failed to set cluster_play to False on error: {e_state}")
            await _inform_arduino_stop()
            return False

    @staticmethod
    async def start_alternative_playlist(session: AsyncSession) -> bool:
        """
        Updates StateFile to start playback of the cluster's alternative playlist (playlist2)
        and calls Arduino hook.
        """
        logger.info("PlaybackControlService: Initiating start_alternative_playlist logic.")
        try:
            # Hole die ID der Alternativ-Playlist (playlist2) des Clusters
            alternative_playlist_id = await get_cluster_playlist_id(session, 2)
            return await PlaybackControlService._start_specific_playlist(session, alternative_playlist_id, "Alternative Playlist (Playlist2)")
        except Exception as e:
            logger.error(f"PlaybackControlService: Exception in start_alternative_playlist: {e}", exc_info=True)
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
            # Optional: Den Arduino hier schon informieren oder erst nachdem der StateFile sicher gesetzt ist.
            # Machen wir es danach für Konsistenz.
            logger.info("PlaybackControlService: StateFile.cluster_play set to FALSE.")
            await _inform_arduino_stop()
            return True
        except Exception as e:
            logger.error(f"PlaybackControlService: Exception in stop_playback: {e}", exc_info=True)
            await _inform_arduino_stop() # Best effort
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

            logger.info(f"PlaybackControlService: Getting next song for currently running playlist {current_playlist_id}.")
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