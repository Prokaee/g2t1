from sqlalchemy.future import select
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Dict, Any, Optional

from main.models import Cluster

class ClusterManager:
    @staticmethod
    async def get_by_id(session: AsyncSession, cluster_id: int) -> Optional[Cluster]:
        return await session.get(Cluster, cluster_id)

    @staticmethod
    async def create(session: AsyncSession, cluster_data: Dict[str, Any]) -> Cluster:
        cluster = Cluster(**cluster_data)
        session.add(cluster)
        return cluster

    @staticmethod
    async def update(
        session: AsyncSession,
        cluster: Cluster,
        update_data: Dict[str, Any]
    ) -> Cluster:
        for key, value in update_data.items():
            if hasattr(cluster, key):
                setattr(cluster, key, value)
        session.add(cluster)
        return cluster

    @staticmethod
    async def get_or_create_or_update(
        session: AsyncSession,
        cluster_id: int,
        defaults_and_updates: Dict[str, Any]
    ) -> Cluster:
        cluster = await ClusterManager.get_by_id(session, cluster_id)
        data = {**defaults_and_updates, 'id': cluster_id}
        data.setdefault('playlist1_id', None)
        data.setdefault('playlist2_id', None)

        if cluster:
            return await ClusterManager.update(session, cluster, data)
        return await ClusterManager.create(session, data)
    
    @staticmethod
    async def upsert(
        session: AsyncSession,
        cluster_data: Dict[str, Any]
    ) -> Optional[Cluster]:
        """
        Create or update a Cluster based on the 'id' key in cluster_data.
        """
        cluster_id = cluster_data.get('id')
        if cluster_id is None:
            return None

        instance = await session.get(Cluster, cluster_id)
        if instance:
            # update existing
            for key, value in cluster_data.items():
                if hasattr(instance, key):
                    setattr(instance, key, value)
        else:
            # create new
            instance = Cluster(**cluster_data)
            session.add(instance)

        return instance
