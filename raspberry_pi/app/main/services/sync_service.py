from sqlalchemy.ext.asyncio import AsyncSession
from main.logger import setup_logger
from pydantic import ValidationError 
from main.communication.backend.schemas import RaspberryPiDTO, ClusterDTO, PlaylistDTO, RoomDTO 
from main.communication.backend.http_client import (
    fetch_raspberry_pi_details,
    fetch_cluster,
    fetch_playlist1,
    fetch_playlist2,
    fetch_rooms
)

from main.services.playlist_service import PlaylistService
from main.services.cluster_service import ClusterService
from main.services.room_service import RoomService
from main.database.statefile_crud import set_statefile_field, get_statefile_field

logger = setup_logger(__name__)

class SyncService:
    """
    Handles the initial synchronization of local data with the backend.
    This service orchestrates fetching various pieces of data (Raspberry Pi details,
    cluster information, playlists, and rooms) from a remote backend and
    processing them to update the local application state and database.
    """

    @staticmethod
    async def perform_initial_synchronization(session: AsyncSession):
        """
        Orchestrates the fetching and processing of data from the backend to
        initialize or update the local state.

        The process includes:
        1. Fetching Raspberry Pi details to obtain the cluster ID and updating the local StateFile.
        2. Fetching and processing data for the identified cluster.
        3. Fetching and processing data for Playlist 1 (Default).
        4. Fetching and processing data for Playlist 2 (Alternative).
        5. Fetching and processing room data for the current cluster.

        All these operations are performed within a single database transaction
        started by the caller of this method (as indicated by the `async with session.begin():`
        block that wraps the calls to the individual processing steps).

        Args:
            session: The SQLAlchemy async session, expected to be part of an
                     active transaction managed by the caller.
        """
        logger.info("SyncService: Starting initial data synchronization process.")
        async with session.begin():
            pi_dto = await fetch_raspberry_pi_details(session)
            await set_statefile_field(session, "cluster_id", pi_dto.cluster)
            newClusterId = await get_statefile_field(session, "cluster_id")
            logger.info(f"SyncService: Cluster ID set to {newClusterId} in statefile.")
            logger.info(f"SyncService: Raspberry Pi ID set to {pi_dto.cluster} in statefile.")

            logger.debug(f"SyncService: Fetching Cluster data...")
            cluster_dto = await fetch_cluster(session) 
            clusterId = cluster_dto.id
            if cluster_dto:
                await ClusterService.process_cluster_update(session, cluster_dto)
                logger.info("SyncService: Cluster data processed.")
            else:
                logger.warning("SyncService: No cluster data fetched from backend.")

            logger.debug("SyncService: Fetching Playlist 1 (Default) data...")
            playlist1_dto = await fetch_playlist1(session)
            if playlist1_dto:
                await PlaylistService.process_playlist_update_from_backend(session, playlist1_dto)
                logger.info("SyncService: Playlist 1 data processed.")
            else:
                logger.warning("SyncService: No data fetched for Playlist 1.")

            logger.debug("SyncService: Fetching Playlist 2 (Alternative) data...")
            playlist2_dto = await fetch_playlist2(session)
            if playlist2_dto:
                await PlaylistService.process_playlist_update_from_backend(session, playlist2_dto)
                logger.info("SyncService: Playlist 2 data processed.")
            else:
                logger.warning("SyncService: No data fetched for Playlist 2.")

            logger.debug(f"SyncService: Fetching Room data for cluster_id {clusterId}...")
            rooms_dto = await fetch_rooms(session)
            if rooms_dto is not None: 
                await RoomService.process_rooms_update_for_cluster(session, clusterId, rooms_dto)
                logger.info("SyncService: Room data processed.")
            else:
                logger.warning("SyncService: Failed to fetch room data (received None).")
        
        logger.info("SyncService: Initial data synchronization process finished.")