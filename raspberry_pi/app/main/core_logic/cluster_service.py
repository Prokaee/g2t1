# main/core_logic/cluster_service.py
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Optional

from main.database.cluster_crud import ClusterManager
from main.models import Cluster
from main.communication.backend.schemas import ClusterDTO
from main.logger import setup_logger

logger = setup_logger(__name__)

class ClusterService:
    @staticmethod
    async def process_cluster_update(
        session: AsyncSession,
        cluster_dto: ClusterDTO
    ) -> Optional[Cluster]:
        """
        Upserts a Cluster based on the provided ClusterDTO.
        """
        logger.info(f"ClusterService: Upserting Cluster ID {cluster_dto.id}")

        # Wir mappen NUR die Columns, die unser Modell auch hat:
        data = {
            "id":             cluster_dto.id,
            "name":           cluster_dto.name or f"Cluster {cluster_dto.id}",
            "playlist1_id":   cluster_dto.playlist1Id,
            "playlist2_id":   cluster_dto.playlist2Id,
        }

        cluster = await ClusterManager.upsert(session, data)
        if cluster:
            logger.debug(f"ClusterService: Cluster {cluster.id} staged for commit.")
        else:
            logger.error(f"ClusterService: Upsert failed for Cluster {cluster_dto.id}")
        return cluster
