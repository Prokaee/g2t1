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
    async def start_arduino(session: AsyncSession) -> bool:
        cluster = await ClusterManager.get_cluster_from_statefile(session)
        if cluster.is_playing is True:
            return True
        if cluster.current_playlist is None:
            await PlaybackControlService.start_default_playback(session)
            return True
        else:
            await ClusterManager.activate_playlist_with_song(
                session,
                cluster,
                playlist_id=cluster.playlist1_id,
                song_id=cluster.current_song_id
                )
            return True


    @staticmethod
    async def start_default_playback(session: AsyncSession) -> bool:
        logger.info("PlaybackControlService: Initiating start_default_playback.")

        try:
            cluster = await ClusterManager.get_cluster_from_statefile(session)

            if not cluster:
                logger.warning("No cluster found in statefile.")
                return False

            if not cluster.playlist1_id:
                logger.warning("Cluster has no default playlist set.")
                await ClusterManager.deactivate_playback(session, cluster)
                await _inform_arduino_stop()
                return False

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
            else:
                await ClusterManager.activate_playlist_with_song(
                    session,
                    cluster,
                    playlist_id=cluster.playlist1_id,
                    song_id=cluster.current_song_id
                )

            if cluster.current_song_id:
                await _inform_arduino_play(cluster.current_song_id)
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
            else:
                await ClusterManager.activate_playlist_with_song(
                    session,
                    cluster,
                    playlist_id=cluster.playlist2_id,
                    song_id=cluster.current_song_id
                )

            if cluster.current_song_id:
                await _inform_arduino_play(cluster.current_song_id)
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
        logger.info("PlaybackControlService: Initiating stop_playback.")

        try:
            cluster = await ClusterManager.get_cluster_from_statefile(session)

            if not cluster:
                logger.warning("No cluster found in statefile.")
                return False

            if not cluster.is_playing:
                logger.info("Cluster is already not playing. No action taken.")
                return False

            await ClusterManager.pause_playback(session, cluster)
            await _inform_arduino_stop()
            return True

        except Exception as e:
            logger.error(f"PlaybackControlService: stop_playback failed: {e}", exc_info=True)
            await _inform_arduino_stop()
            return False



    @staticmethod
    async def skip_song(session: AsyncSession) -> bool:
        logger.info("PlaybackControlService: Initiating skip_song.")

        try:
            cluster = await ClusterManager.get_cluster_from_statefile(session)

            if not cluster:
                logger.warning("No cluster found in statefile.")
                return False

            if not cluster.current_playlist_id or not cluster.current_song_id:
                await PlaybackControlService.start_default_playback(session)

            else:
                next_song = await ClusterManager.get_next_song_in_playlist(session)

                if next_song:
                    await _inform_arduino_skip(next_song.id)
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

        cluster_statefile = await ClusterManager.get_cluster_from_statefile(session)

        return PlaybackResponseDTO(
            cluster_id=cluster_statefile.id,
            is_playing=bool(cluster_statefile.is_playing),
            current_song_id=cluster_statefile.current_song_id,
            current_playlist_id=cluster_statefile.current_playlist_id,
        )