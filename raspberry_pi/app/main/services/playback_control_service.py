import asyncio
from sqlalchemy.ext.asyncio import AsyncSession
from main.logger import setup_logger
from main.database.statefile_crud import (
    get_statefile_field,
    set_statefile_field,
)
from main.models import Song, Cluster, Playlist
from typing import Optional
from main.database.cluster_crud import ClusterManager
from main.database.playlist_crud import PlaylistManager
from main.communication.backend.schemas import PlaybackResponseDTO
from sqlalchemy import select
from main.communication.speaker.music_player import player


logger = setup_logger(__name__)

async def _inform_arduino_play():
    from main.communication.ble_arduino.ble_backend_interface import BleManager
    """
    Placeholder function to simulate sending a 'play' command to an Arduino.
    Logs the action, including the song ID if provided.

    Args:
        song_id: The ID of the song to be played. If None, a warning is logged.
    """
    
    BleManager.ble_play()
    logger.info(f"ARDUINO_HOOK: Play command was sent.")


async def _inform_arduino_stop():
    from main.communication.ble_arduino.ble_backend_interface import BleManager
    """
    Placeholder function to simulate sending a 'stop' command to an Arduino.
    Logs the action.
    """

    BleManager.ble_stop()
    logger.info("ARDUINO_HOOK: Stop command was be sent.")

async def _inform_arduino_skip():
    from main.communication.ble_arduino.ble_backend_interface import BleManager
    """
    Placeholder function to simulate sending a 'skip' command to an Arduino.
    Logs the action, including the next song ID if provided.

    Args:
        next_song_id: The ID of the next song to skip to. If None, a warning is logged.
    """

    BleManager.ble_skip_track()
    logger.info(f"ARDUINO_HOOK: Skip command for next song was sent.")
    


class PlaybackControlService:
    """
    Manages playback control logic, interacting with ClusterManager and PlaylistManager
    to update playback state associated with a cluster, and simulates signaling
    these actions to an Arduino.
    """

    @staticmethod
    async def start_arduino(session: AsyncSession) -> bool:
        """
        Handles a playback start request, potentially originating from an Arduino or similar source.

        If playback is already active for the current cluster, it confirms success.
        If no playlist is currently set for the cluster, it attempts to start the default playback.
        Otherwise, it reactivates the cluster's designated default playlist (playlist1_id)
        with its currently set song.

        Args:
            session: The SQLAlchemy async session.

        Returns:
            True if a playback action was successfully initiated or confirmed.
            (Note: Current implementation path always leads to True if no exception occurs).
        """

        cluster = await ClusterManager.get_cluster_from_statefile(session)


        if cluster.is_playing is True:
            logger.info("PlaybackControlService: Playback is already active.")
            await _inform_arduino_play()
            return True

        if cluster.current_playlist_id is None:
            logger.info("PlaybackControlService: No playlist set, starting default playback.")
            await PlaybackControlService.start_default_playback(session)
            await _inform_arduino_play()
            return True

        
        else:
            logger.info("PlaybackControlService: Reactivating default playlist.")
            await ClusterManager.activate_playlist_with_song(
                session,
                cluster,
                playlist_id=cluster.current_playlist_id,
                song_id=cluster.current_song_id
                )
            logger.info("PING")
            if cluster.current_song_id is not None:
                if player._song_loaded is False:
                    await player.play("/home/swerasp/swe_project/g2t1/raspberry_pi/app/main/communication/speaker/track2.mp3")
                else:
                    await player.resume()
            await _inform_arduino_play()
            return True
        

    @staticmethod
    async def start_default_playback(session: AsyncSession) -> bool:
        """
        Starts or resumes playback of the default playlist (playlist1) for the current cluster.

        Retrieves the current cluster from the statefile. If the cluster or its
        default playlist (playlist1_id) is not configured, playback is stopped/deactivated.
        Otherwise, it determines if a switch to the default playlist is needed (e.g., if
        nothing is playing, or a different playlist was active). It then activates
        the default playlist, setting either the first song (if switching/starting new)
        or the current song (if resuming). Finally, it signals Arduino to play if a
        song is available.

        Args:
            session: The SQLAlchemy async session.

        Returns:
            True if playback was successfully started or resumed for a song.
            False if no cluster, no configured default playlist, or no song is
            available in the default playlist, or if an error occurs.
        """
        logger.info("PlaybackControlService: Initiating start_default_playback.")

        try:
            cluster = await ClusterManager.get_cluster_from_statefile(session)

            if not cluster:
                logger.info("No cluster found in statefile.")
                return False

            if not cluster.playlist1_id:
                logger.info("Cluster has no default playlist set.")
                await ClusterManager.deactivate_playback(session, cluster)
                await _inform_arduino_stop()
                return True

            should_switch = (
                (not cluster.is_playing and cluster.current_song_id is None)
                or cluster.current_playlist_id != cluster.playlist1_id
            )

            if should_switch:
                first_song_id = await PlaylistManager.get_first_song_in_playlist(session, cluster.playlist1_id)
                await ClusterManager.activate_playlist_with_song(
                    session,
                    cluster,
                    playlist_id=cluster.playlist1_id,
                    song_id=first_song_id
                )

                if player._song_loaded is False:
                    await player.play("/home/swerasp/swe_project/g2t1/raspberry_pi/app/main/communication/speaker/track2.mp3")
                else:
                    await player.resume()
            else:
                await ClusterManager.activate_playlist_with_song(
                    session,
                    cluster,
                    playlist_id=cluster.playlist1_id,
                    song_id=cluster.current_song_id
                )
                if player._song_loaded is False:
                    await player.play("/home/swerasp/swe_project/g2t1/raspberry_pi/app/main/communication/speaker/track2.mp3")
                else:
                    await player.resume()
            logger.info(f"Cluster current song ID: {cluster.current_song_id}")
            if cluster.current_song_id:
                await _inform_arduino_play()
                return True
            else:
                logger.info("No song available in default playlist. Sending stop signal.")
                await _inform_arduino_stop()
                return False

        except Exception as e:
            logger.error(f"PlaybackControlService: start_default_playback failed: {e}", exc_info=True)
            await _inform_arduino_stop()
            return False

    @staticmethod
    async def start_alternative_playback(session: AsyncSession) -> bool:
        """
        Starts or resumes playback of the alternative playlist (playlist2) for the current cluster.

        The logic is analogous to start_default_playback, but targets the cluster's
        configured alternative playlist (playlist2_id).

        Args:
            session: The SQLAlchemy async session.

        Returns:
            True if playback was successfully started or resumed for a song.
            False if no cluster, no configured alternative playlist, or no song is
            available in the alternative playlist, or if an error occurs.
        """
        logger.info("PlaybackControlService: Initiating start_alternative_playback.")

        try:
            cluster = await ClusterManager.get_cluster_from_statefile(session)

            if not cluster:
                logger.warning("No cluster found in statefile.")
                return False

            if not cluster.playlist2_id:
                logger.warning("Cluster has no alternative playlist set.")
                await ClusterManager.deactivate_playback(session, cluster)
                await _inform_arduino_stop()
                return False

            should_switch = (
                (not cluster.is_playing and cluster.current_song_id is None)
                or cluster.current_playlist_id != cluster.playlist2_id
            )

            if should_switch:
                first_song_id = await PlaylistManager.get_first_song_in_playlist(session, cluster.playlist2_id)
                await ClusterManager.activate_playlist_with_song(
                    session,
                    cluster,
                    playlist_id=cluster.playlist2_id,
                    song_id=first_song_id
                )
                if player._song_loaded is False:
                    await player.play("/home/swerasp/swe_project/g2t1/raspberry_pi/app/main/communication/speaker/track2.mp3")
                else:
                    await player.resume()
            else:
                await ClusterManager.activate_playlist_with_song(
                    session,
                    cluster,
                    playlist_id=cluster.playlist2_id,
                    song_id=cluster.current_song_id
                )

                if player._song_loaded is False:
                    await player.play("/home/swerasp/swe_project/g2t1/raspberry_pi/app/main/communication/speaker/track2.mp3")
                else:
                    await player.resume()

            if cluster.current_song_id:
                await _inform_arduino_play()
                return True
            else:
                logger.info("No song available in alternative playlist. Sending stop signal.")
                await _inform_arduino_stop()
                return False

        except Exception as e:
            logger.error(f"PlaybackControlService: start_alternative_playback failed: {e}", exc_info=True)
            await _inform_arduino_stop()
            return False



    @staticmethod
    async def stop_playback(session: AsyncSession) -> bool:
        """
        Stops (pauses) current playback for the cluster.

        Retrieves the current cluster and, if found and playing, calls
        ClusterManager.pause_playback (which sets is_playing to False but
        preserves the current song and playlist) and informs the Arduino.

        Args:
            session: The SQLAlchemy async session.

        Returns:
            True if playback was successfully stopped (paused).
            False if no cluster was found, if playback was already stopped,
            or if an error occurs.
        """
        logger.info("PlaybackControlService: Initiating stop_playback.")

        try:
            cluster = await ClusterManager.get_cluster_from_statefile(session)

            if not cluster:
                logger.warning("No cluster found in statefile.")
                return False

            if not cluster.is_playing:
                logger.info("Cluster is already not playing. No action taken.")
                await _inform_arduino_stop()
                return True

            await ClusterManager.pause_playback(session, cluster)
            await _inform_arduino_stop()
            await player.pause()  # Example usage, replace with actual file path 
            return True

        except Exception as e:
            logger.error(f"PlaybackControlService: stop_playback failed: {e}", exc_info=True)
            await _inform_arduino_stop()
            return False



    @staticmethod
    async def skip_song(session: AsyncSession) -> bool:
        """
        Skips to the next song in the current cluster's active playlist.

        If no playlist or song is currently active, it attempts to start the default playback.
        Otherwise, it uses ClusterManager.set_next_song_in_playlist to determine
        the next song (this method also updates the cluster's current song and
        playing state). If a next song is found, Arduino is informed to skip.

        Args:
            session: The SQLAlchemy async session.

        Returns:
            True if a skip to a next song was successful (or default playback started).
            False if no cluster is found, no next song is available after skipping,
            or an error occurs.
        """
        logger.info("PlaybackControlService: Initiating skip_song.")

        try:
            cluster = await ClusterManager.get_cluster_from_statefile(session)

            if not cluster:
                logger.warning("No cluster found in statefile.")
                return False

            if not cluster.current_playlist_id or not cluster.current_song_id:
                return await PlaybackControlService.start_default_playback(session)
            else:
                next_song = await ClusterManager.set_next_song_in_playlist(session)

                if next_song:
                    await _inform_arduino_skip()
                    return True
                else:
                    await _inform_arduino_stop()
                    return False

        except Exception as e:
            logger.error(f"PlaybackControlService: skip_song failed: {e}", exc_info=True)
            await _inform_arduino_stop()
            return False


    @staticmethod
    async def get_playback_info(session: AsyncSession) -> Optional[PlaybackResponseDTO]:
        """
        Retrieves the current playback status information for the active cluster.

        Fetches the cluster associated with the StateFile and constructs a
        PlaybackResponseDTO with its current playback state.

        Args:
            session: The SQLAlchemy async session.

        Returns:
            A PlaybackResponseDTO containing the current playback state if a cluster
            is found, otherwise None.
        """
        cluster_statefile = await ClusterManager.get_cluster_from_statefile(session)
        if not cluster_statefile:
            return None

        return PlaybackResponseDTO(
            clusterId=cluster_statefile.id,
            isPlaying=bool(cluster_statefile.is_playing),
            currentSong=cluster_statefile.current_song_id,
            currentPlaylist=cluster_statefile.current_playlist_id
        )