# main/core_logic/cluster_service.py
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Optional

from main.database.cluster_crud import ClusterManager
from main.models import Cluster
from main.communication.schemas import ClusterDTO
from main.logger import setup_logger
from main.database.database_helpers import set_statefile_field, get_statefile_field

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

        data = cluster_dto.dict(
            by_alias=True,
            exclude_unset=True,
            exclude_none=True
        )

        data.setdefault('name', f"Cluster {cluster_dto.id}")
        data['id'] = cluster_dto.id

        cluster = await ClusterManager.upsert(session, data)
        if cluster:
            logger.debug(f"ClusterService: Cluster {cluster.id} staged for commit.")
        else:
            logger.error(f"ClusterService: Upsert failed for Cluster {cluster_dto.id}")
        return cluster