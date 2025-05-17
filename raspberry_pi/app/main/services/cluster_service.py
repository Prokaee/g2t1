from sqlalchemy.ext.asyncio import AsyncSession
from typing import Optional

from main.database.cluster_crud import ClusterManager
from main.database.statefile_crud import set_statefile_field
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
        data = cluster_dto.dict(by_alias=False)

        if not data.get("name"):
            data["name"] = f"Cluster {cluster_dto.id}"

        cluster = await ClusterManager.upsert(session, data)

        new_cluster_id = cluster.id
        await set_statefile_field(session, "cluster_id", new_cluster_id)

        if cluster:
            logger.debug(f"ClusterService: Cluster {cluster.id} staged for commit.")
        else:
            logger.error(f"ClusterService: Upsert failed for Cluster {cluster_dto.id}")
        return cluster
    
    
