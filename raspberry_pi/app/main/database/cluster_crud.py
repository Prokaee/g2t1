from sqlalchemy.future import select
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Dict, Any, Optional
from main.database.statefile_crud import get_statefile_field
from main.models import Cluster, Song
from main.models.Playlist import playlist_songs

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
            for key, value in cluster_data.items():
                if hasattr(instance, key):
                    setattr(instance, key, value)
        else:
            instance = Cluster(**cluster_data)
            session.add(instance)

        return instance

    @staticmethod
    async def get_cluster_from_statefile(
        session: AsyncSession,
    ) -> Optional[Cluster]:
        """
        Get the cluster ID from the state file based on the Arduino-generated ID.
        """
        cluster_id_from_statefile = await get_statefile_field(session, "cluster_id")
        if cluster_id_from_statefile:
            return await ClusterManager.get_by_id(session, cluster_id_from_statefile)
        return None

    @staticmethod
    async def activate_playlist_with_song(
        session: AsyncSession,
        cluster: Cluster,
        playlist_id: int,
        song_id: Optional[int],
    ) -> Cluster:
        """
        Set playlist and song as active for the cluster, and enable playback if song exists.
        """
        cluster.current_playlist_id = playlist_id
        cluster.current_song_id = song_id
        cluster.is_playing = song_id is not None
        session.add(cluster)
        return cluster 

    @staticmethod
    async def deactivate_playback(session: AsyncSession, cluster: Cluster) -> Cluster:
        cluster.is_playing = False
        cluster.current_song_id = None
        session.add(cluster)
        return cluster
    
    @staticmethod
    async def pause_playback(session: AsyncSession, cluster: Cluster) -> Cluster:
        """
        Nur is_playing auf False setzen, current_song_id bleibt erhalten.
        """
        cluster.is_playing = False
        session.add(cluster)
        return cluster

    @staticmethod
    async def get_next_song_in_playlist(session: AsyncSession) -> Optional[Song]:
        cluster =  await ClusterManager.get_cluster_from_statefile(session)
        current_song_id = cluster.current_song_id
        current_playlist_id = cluster.current_playlist_id
        if not current_song_id or not current_playlist_id:
            return None

        result = await session.execute(
            select(Song)
            .join(playlist_songs, playlist_songs.c.song_id == Song.song_id)
            .where(playlist_songs.c.playlist_id == current_playlist_id, Song.song_id > current_song_id)
            .order_by(Song.song_id)
            .limit(1)
        )
        next_song = result.scalar_one_or_none()

        if not next_song:
            result = await session.execute(
                select(Song)
                .join(playlist_songs, playlist_songs.c.song_id == Song.song_id)
                .where(playlist_songs.c.playlist_id == current_playlist_id)
                .order_by(Song.song_id)
                .limit(1)
            )
            next_song = result.scalar_one_or_none()

        if next_song:
            await ClusterManager.update(
                session,
                cluster,
                {
                    "current_song_id": next_song.song_id,
                    "is_playing": True
                }
            )

        return next_song