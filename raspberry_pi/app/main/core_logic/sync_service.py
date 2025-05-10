from sqlalchemy.ext.asyncio import AsyncSession
from main.logger import setup_logger
from pydantic import ValidationError 
from main.communication.schemas import RaspberryPiDTO, ClusterDTO, PlaylistDTO, RoomDTO 
from main.communication.backend_http_client import (
    fetch_raspberry_pi_details,
    fetch_cluster,
    fetch_playlist1,
    fetch_playlist2,
    fetch_rooms
)

from main.core_logic.playlist_service import PlaylistService
from main.core_logic.cluster_service import ClusterService
from main.core_logic.room_service import RoomService # Sicherstellen, dass RoomService existiert und importiert wird
from main.database.database_helpers import set_statefile_field, get_statefile_field

logger = setup_logger(__name__)

class SyncService:
    """Handles the initial synchronization of local data with the backend."""

    @staticmethod
    async def _update_statefile_from_pi_dto(session: AsyncSession, pi_dto: RaspberryPiDTO):
        if hasattr(pi_dto, 'clusterId') and pi_dto.clusterId is not None:
            await set_statefile_field(session, "cluster_id", pi_dto.clusterId)
            logger.debug(f"SyncService: StateFile.cluster_id staged for update to {pi_dto.clusterId}")

    @staticmethod
    async def perform_initial_synchronization(session: AsyncSession):
        """
        Orchestrates fetching and processing data from the backend to initialize local state.
        Each major data processing step is wrapped in its own transaction.
        """
        logger.info("SyncService: Starting initial data synchronization process.")

        # Step 0: Fetch Raspberry Pi details and update local StateFile
        pi_dto = await fetch_raspberry_pi_details(session)
        if pi_dto:
            async with session.begin(): # Transaction for StateFile update
                await SyncService._update_statefile_from_pi_dto(session, pi_dto)
            logger.info("SyncService: Local StateFile potentially updated from Pi details.")
        else:
            logger.error("SyncService: CRITICAL - Failed to fetch Pi details. Subsequent sync steps might use stale local config or fail.")

        current_cluster_id = await get_statefile_field(session, "cluster_id")
        if current_cluster_id is None:
            logger.error("SyncService: No cluster_id in StateFile after Pi details sync. Cannot sync cluster-specific data (playlists, rooms).")
            logger.info("SyncService: Initial data synchronization process finished due to missing cluster_id.")
            return 

        logger.info(f"SyncService: Using cluster_id {current_cluster_id} for further operations.")

        # Step 1: Fetch and process Cluster data
        logger.debug(f"SyncService: Fetching Cluster data...")
        cluster_dto = await fetch_cluster(session) 
        if cluster_dto:
            async with session.begin():
                await ClusterService.process_cluster_update(session, cluster_dto)
            logger.info("SyncService: Cluster data processed.")
        else:
            logger.warning("SyncService: No cluster data fetched from backend.")

        # Step 2: Fetch and process Playlist 1 (Default)
        logger.debug("SyncService: Fetching Playlist 1 (Default) data...")
        playlist1_dto = await fetch_playlist1(session)
        if playlist1_dto:
            async with session.begin():
                await PlaylistService.process_playlist_update_from_backend(session, playlist1_dto)
            logger.info("SyncService: Playlist 1 data processed.")
        else:
            logger.warning("SyncService: No data fetched for Playlist 1.")

        # Step 3: Fetch and process Playlist 2 (Alternative)
        logger.debug("SyncService: Fetching Playlist 2 (Alternative) data...")
        playlist2_dto = await fetch_playlist2(session)
        if playlist2_dto:
            async with session.begin():
                await PlaylistService.process_playlist_update_from_backend(session, playlist2_dto)
            logger.info("SyncService: Playlist 2 data processed.")
        else:
            logger.warning("SyncService: No data fetched for Playlist 2.")

        # Step 4: Fetch and process Room data
        logger.debug(f"SyncService: Fetching Room data for cluster_id {current_cluster_id}...")
        rooms_dto = await fetch_rooms(session)
        if rooms_dto is not None: # Kann eine leere Liste sein, was okay ist
            async with session.begin(): # Transaction for Room updates
                await RoomService.process_rooms_update_for_cluster(session, current_cluster_id, rooms_dto)
            logger.info("SyncService: Room data processed.")
        else: # fetch_rooms gab None zurück, was auf einen Fehler hindeutet
            logger.warning("SyncService: Failed to fetch room data (received None).")
        
        logger.info("SyncService: Initial data synchronization process finished.")