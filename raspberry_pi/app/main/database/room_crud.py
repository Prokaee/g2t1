from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import delete, and_, select
from typing import Dict, Any, Optional, Set

from main.models import Room, SensorStation
from main.communication.backend.schemas import RoomDTO
from main.logger import setup_logger


logger = setup_logger(__name__)


class RoomManager:
    """
    Manages database operations for Room entities.
    """
    @staticmethod
    async def get_by_id(session: AsyncSession, room_id: int) -> Optional[Room]:
        """
        Retrieves a Room entity by its primary key (ID).

        Args:
            session: The SQLAlchemy async session.
            room_id: The ID of the room to retrieve.

        Returns:
            The Room ORM object if found, otherwise None.
        """
        return await session.get(Room, room_id)

    @staticmethod
    async def upsert(session: AsyncSession, room_data: Dict[str, Any]) -> Optional[Room]:
        """
        Creates a new Room or updates an existing one based on the 'id' key
        in the provided room_data dictionary.

        If 'id' is not present or is None in room_data, this method returns None.
        Otherwise, it fetches the room by ID. If found, it updates its attributes.
        If not found, a new Room is created with all attributes from room_data.
        The room instance is added to the session.

        Args:
            session: The SQLAlchemy async session.
            room_data: A dictionary containing room attributes, including 'id'.

        Returns:
            The created or updated Room ORM object if successful, otherwise None.
        """
        room_id = room_data.get("id")
        if room_id is None:
            return None

        room = await session.get(Room, room_id)
        if room:
            for key, value in room_data.items():
                if hasattr(room, key):
                    setattr(room, key, value)
            session.add(room)
        else:
            room = Room(**room_data)
            session.add(room)

        return room

    @staticmethod
    async def create_or_update(session: AsyncSession, room_data: Dict[str, Any]) -> Room:
        """
        Creates a new Room or updates an existing one using SQLAlchemy's merge operation.
        The 'id' field in room_data is used as the primary key for merging.
        The merged instance is returned.
        """
        room = Room(**room_data)
        merged = await session.merge(room)
        return merged

    @staticmethod
    async def upsert_room(session: AsyncSession, dto: RoomDTO, cluster_id: int):
        """
        Upserts a single room based on a RoomDTO and a target cluster_id.
        If the room with dto.id exists, its attributes (derived from the DTO and
        the provided cluster_id) are updated. Otherwise, a new room is created
        with these attributes and added to the session.
        Changes are flushed to the session.

        Args:
            session: The SQLAlchemy async session.
            dto: The RoomDTO containing the data for the room.
            cluster_id: The ID of the cluster to associate this room with.
        """
        room_data = {
            "name": dto.name,
            "nightModeEnabled": dto.nightModeEnabled,
            "startTime": dto.startTime,
            "endTime": dto.endTime,
            "ecoModeEnabled": dto.ecoModeEnabled,
            "ecoModeCooldown": dto.ecoModeCooldown,
            "sensorStationGeneratedId": dto.sensorStationGeneratedId,
            "timedPlaybackEnabled": dto.timedPlaybackEnabled,
            "timedPlaybackStart": dto.timedPlaybackStart,
            "cluster_id": cluster_id,
        }

        room = await session.get(Room, dto.id)
        if room:
            logger.debug(f"Updating room {dto.id} in cluster {cluster_id}")
            for key, value in room_data.items():
                setattr(room, key, value)
        else:
            logger.debug(f"Creating room {dto.id} in cluster {cluster_id}")
            session.add(Room(id=dto.id, **room_data))

        await session.flush()

    @staticmethod
    async def delete_stale_rooms(session: AsyncSession, cluster_id: int, keep_ids: Set[int]):
        """
        Deletes rooms associated with the given cluster_id that are not present
        in the 'keep_ids' set.

        If 'keep_ids' is empty, all rooms for the specified cluster_id will be deleted.
        Logs the number of deleted rooms.

        Args:
            session: The SQLAlchemy async session.
            cluster_id: The ID of the cluster whose stale rooms are to be deleted.
            keep_ids: A set of room IDs that should be preserved for this cluster.
        """
        where_cluster = Room.cluster_id == cluster_id
        stmt = delete(Room).where(
            and_(where_cluster, Room.id.notin_(keep_ids)) if keep_ids else where_cluster
        )
        result = await session.execute(stmt)
        logger.info(f"Deleted {result.rowcount} stale rooms for cluster {cluster_id}")

    @staticmethod
    async def get_room_by_sensor_station_id(session: AsyncSession, sensor_station_id: int) -> Optional[Room]:
        rooms = await RoomManager.get_all_rooms(session)
        for room in rooms:
            if int(sensor_station_id) in room.sensorStationGeneratedId:
                print(room.ecoModeEnabled)
                return room
        
        return None

    
    @staticmethod
    async def get_all_rooms(session: AsyncSession) -> list[Room]:
        stmt = select(Room)
        result = await session.execute(stmt)
        return result.scalars().all()