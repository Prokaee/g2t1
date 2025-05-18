from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import delete, and_, select
from typing import Dict, Any, Optional, Set

from main.models import Room, SensorStation
from main.communication.backend.schemas import RoomDTO
from main.logger import setup_logger


logger = setup_logger(__name__)


class RoomManager:
    @staticmethod
    async def get_by_id(session: AsyncSession, room_id: int) -> Optional[Room]:
        return await session.get(Room, room_id)

    @staticmethod
    async def upsert(session: AsyncSession, room_data: Dict[str, Any]) -> Optional[Room]:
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
        Creates a new Room or updates an existing one, based purely on the PK 'id'.
        Note: `merge` gibt stets eine (gemergte) Instanz zurück.
        """
        room = Room(**room_data)
        merged = session.merge(room)
        return merged

    @staticmethod
    async def upsert_room(session: AsyncSession, dto: RoomDTO, cluster_id: int):
        room_data = {
            "name": dto.name,
            "nightModeEnabled": dto.nightModeEnabled,
            "startTime": dto.startTime,
            "endTime": dto.endTime,
            "ecoModeEnabled": dto.ecoModeEnabled,
            "ecoModeCooldown": dto.ecoModeCooldown,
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
        where_cluster = Room.cluster_id == cluster_id
        stmt = delete(Room).where(
            and_(where_cluster, Room.id.notin_(keep_ids)) if keep_ids else where_cluster
        )
        result = await session.execute(stmt)
        logger.info(f"Deleted {result.rowcount} stale rooms for cluster {cluster_id}")

    @staticmethod
    async def get_room_by_sensor_station_id(session: AsyncSession, sensor_station_id: int) -> Optional[Room]:
        stmt = (
        select(Room)
        .join(Room.sensorStations)  
        .where(SensorStation.generateId == sensor_station_id)
        )
        result = await session.execute(stmt)
        return result.scalar_one_or_none()
    
    @staticmethod
    async def get_all_rooms(session: AsyncSession) -> list[Room]:
        stmt = select(Room)
        result = await session.execute(stmt)
        return result.scalars().all()