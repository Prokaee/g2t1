from sqlalchemy.future import select
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Dict, Any, Optional
from main.database.statefile_crud import get_statefile_field
from main.models import Cluster, Song
from main.models.Playlist import playlist_songs

class ClusterManager:
    """
    Manages CRUD operations and playback state for Cluster entities.
    """

    @staticmethod
    async def get_by_id(session: AsyncSession, cluster_id: int) -> Optional[Cluster]:
        """
        Retrieves a Cluster entity by its primary key (ID).

        Args:
            session: The SQLAlchemy async session.
            cluster_id: The ID of the cluster to retrieve.

        Returns:
            The Cluster ORM object if found, otherwise None.
        """
        return await session.get(Cluster, cluster_id)

    @staticmethod
    async def create(session: AsyncSession, cluster_data: Dict[str, Any]) -> Cluster:
        """
        Creates a new Cluster entity with the given data.

        Args:
            session: The SQLAlchemy async session.
            cluster_data: A dictionary containing the attributes for the new cluster.

        Returns:
            The newly created Cluster ORM object.
        """
        cluster = Cluster(**cluster_data)
        session.add(cluster)
        return cluster

    @staticmethod
    async def update(
        session: AsyncSession,
        cluster: Cluster,
        update_data: Dict[str, Any]
    ) -> Cluster:
        """
        Updates an existing Cluster entity with new data.
        Only attributes present in update_data and also on the cluster object are updated.

        Args:
            session: The SQLAlchemy async session.
            cluster: The Cluster ORM object to update.
            update_data: A dictionary containing the attributes to update.

        Returns:
            The updated Cluster ORM object.
        """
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
        """
        Retrieves a Cluster by its ID. If it exists, it's updated with the
        provided data. If it doesn't exist, a new Cluster is created with
        the given ID and data.
        Default values for 'playlist1_id' and 'playlist2_id' are ensured if not provided.

        Args:
            session: The SQLAlchemy async session.
            cluster_id: The ID of the cluster to get, create, or update.
            defaults_and_updates: A dictionary containing attributes for creation
                                  (used as defaults) and for updating if the
                                  cluster already exists. The 'id' will be overridden
                                  by cluster_id.

        Returns:
            The retrieved, created, or updated Cluster ORM object.
        """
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
        Creates a new Cluster or updates an existing one based on the 'id' key
        in the provided cluster_data dictionary.

        If the 'id' key is not present or is None in cluster_data,
        this method returns None without performing any database operation.

        Args:
            session: The SQLAlchemy async session.
            cluster_data: A dictionary containing cluster attributes, including 'id'.

        Returns:
            The created or updated Cluster ORM object if successful, otherwise None.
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
        Retrieves the Cluster object associated with the current device,
        based on the 'cluster_id' stored in the StateFile.

        Args:
            session: The SQLAlchemy async session.

        Returns:
            The Cluster ORM object if the 'cluster_id' is found in the StateFile
            and the corresponding cluster exists, otherwise None.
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
        Sets the active playlist and song for the given cluster.
        Updates the 'is_playing' status based on whether a song_id is provided.

        Args:
            session: The SQLAlchemy async session.
            cluster: The Cluster ORM object to be updated.
            playlist_id: The ID of the playlist to set as current.
            song_id: The ID of the song to set as current. If None,
                     is_playing will be set to False.

        Returns:
            The updated Cluster ORM object.
        """
        cluster.current_playlist_id = playlist_id
        cluster.current_song_id = song_id
        cluster.is_playing = song_id is not None
        session.add(cluster)
        return cluster 

    @staticmethod
    async def deactivate_playback(session: AsyncSession, cluster: Cluster) -> Cluster:
        """
        Deactivates playback for the given cluster.
        Sets 'is_playing' to False and 'current_song_id' to None.

        Args:
            session: The SQLAlchemy async session.
            cluster: The Cluster ORM object to be updated.

        Returns:
            The updated Cluster ORM object.
        """
        cluster.is_playing = False
        cluster.current_song_id = None
        session.add(cluster)
        return cluster
    
    @staticmethod
    async def pause_playback(session: AsyncSession, cluster: Cluster) -> Cluster:
        """
        Pauses playback for the cluster by setting 'is_playing' to False.
        The 'current_song_id' and 'current_playlist_id' are preserved to allow resumption.

        Args:
            session: The SQLAlchemy async session.
            cluster: The Cluster ORM object to be updated.

        Returns:
            The updated Cluster ORM object.
        """
        cluster.is_playing = False
        session.add(cluster)
        return cluster

    @staticmethod
    async def set_next_song_in_playlist(session: AsyncSession) -> Optional[Song]:
        """
        Determines and returns the next song in the current cluster's active playlist.

        This method first retrieves the current cluster from the StateFile.
        It then reads the cluster's 'current_playlist_id' and 'current_song_id'.
        If a current song was playing, it attempts to find the next song in the
        playlist ordered by 'song_id'. If no next song is found (i.e., end of
        playlist was reached), it wraps around to the first song in the playlist.
        If no song was previously playing, it starts with the first song.
        The cluster's 'current_song_id' and 'is_playing' status are updated accordingly.

        Args:
            session: The SQLAlchemy async session.

        Returns:
            The next Song ORM object to be played if one can be determined, otherwise None.
            Returns None if no cluster is set, no current playlist is set, or the
            playlist is empty.
        """
        
        cluster =  await ClusterManager.get_cluster_from_statefile(session)
        if not cluster:
            return None

        current_song_id = cluster.current_song_id
        current_playlist_id = cluster.current_playlist_id
        
        if not current_playlist_id:
            return None

        result = await session.execute(
            select(Song)
            .join(playlist_songs, playlist_songs.c.song_id == Song.song_id)
            .where(playlist_songs.c.playlist_id == current_playlist_id, Song.song_id > current_song_id if current_song_id is not None else True)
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
            cluster.current_song_id = next_song.song_id
            cluster.is_playing = True
            session.add(cluster) 

        return next_song

    @staticmethod
    async def get_next_song_in_playlist(session: AsyncSession) -> Optional[Song]:
        """
        Sets the next song in the playlist for the current cluster.

        Args:
            session: The SQLAlchemy async session.

        Returns:
            The next Song ORM object to be played if one can be determined, otherwise None.
        """
        cluster =  await ClusterManager.get_cluster_from_statefile(session)
        if not cluster:
            return None

        current_song_id = cluster.current_song_id
        current_playlist_id = cluster.current_playlist_id
            
        if current_playlist_id is None:
            return None

        result = await session.execute(
            select(Song)
            .join(playlist_songs, playlist_songs.c.song_id == Song.song_id)
            .where(playlist_songs.c.playlist_id == current_playlist_id, Song.song_id > current_song_id if current_song_id is not None else True)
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
            return next_song
        return None
    
    @staticmethod
    async def get_current_song_file_path(session: AsyncSession) -> Optional[str]:
        cluster =  await ClusterManager.get_cluster_from_statefile(session)
        if not cluster:
            return None
        
        current_song_id = cluster.current_song_id

        if current_song_id is None:
            return None	
        
        result = await session.execute(
            select(Song.song_path)
            .where(Song.song_id == current_song_id)
        )

        song_path = result.scalar_one_or_none()
        if song_path:
            return song_path
        return None