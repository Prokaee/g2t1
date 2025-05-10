from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import delete
from typing import Dict, Any, Optional

from main.models import Room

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
        # merged ist jetzt entweder das neue oder das aktualisierte Objekt
        return merged

    @staticmethod
    async def delete_rooms_not_in_list(session: AsyncSession, cluster_id: int, room_ids_from_backend: set[int]) -> None:
        await session.execute(
            delete(Room)
            .where(Room.cluster_id == cluster_id)
            .where(~Room.id.in_(room_ids_from_backend))
        )
