import asyncio
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import delete, and_
from sqlalchemy.exc import IntegrityError
from sqlalchemy.future import select
from typing import List, Set
from main.communication.backend.schemas import RoomDTO
from main.models import Room
from main.logger import setup_logger
from main.database.room_crud import RoomManager
from main.communication.ble_arduino.ble_backend_interface import BleManager
from main.communication.backend.schemas import NightmodeInformationDTO


logger = setup_logger(__name__)

class RoomService:
    """
    Provides services for managing and synchronizing Room data for a cluster,
    based on updates received from the backend.
    """
    @staticmethod
    async def process_rooms_update_for_cluster(
        session: AsyncSession,
        target_cluster_id: int,
        incoming_room_dtos: List[RoomDTO],
    ) -> bool:
        """
        Synchronizes all rooms for a specified cluster with a list of incoming RoomDTOs.

        This method performs an "upsert" operation for each RoomDTO in the
        incoming list, associating them with the target_cluster_id. After processing
        all incoming rooms, it deletes any local rooms that belong to the
        target_cluster_id but were not present in the incoming list (stale rooms).

        The entire operation is expected to be part of a larger database transaction
        managed by the caller. If any individual upsert or the deletion of stale
        rooms fails (e.g., due to an IntegrityError or other exception),
        the method logs the error and returns False, indicating the synchronization
        for this cluster was not fully successful.

        Args:
            session: The SQLAlchemy async session.
            target_cluster_id: The ID of the cluster whose rooms are being synchronized.
            incoming_room_dtos: A list of RoomDTO objects representing the current
                                state of rooms for the cluster from the backend.

        Returns:
            True if all rooms were successfully processed (upserted) and stale rooms
            were successfully processed for deletion. False if any error occurred
            during the process.
        """
        logger.info(f"Start syncing cluster {target_cluster_id} with {len(incoming_room_dtos)} rooms.")

        if not isinstance(target_cluster_id, int):
            logger.error(f"Invalid cluster ID type: {type(target_cluster_id)}")
            return False

        processed_ids: Set[int] = set()

        for dto in incoming_room_dtos:
            if dto.id is None:
                logger.warning(f"Skipping DTO without ID: {dto.dict(exclude_none=True)}")
                continue

            try:
                await RoomManager.upsert_room(session, dto, target_cluster_id)
                processed_ids.add(dto.id)
            except IntegrityError as e:
                logger.error(f"Integrity error for room {dto.id}: {e}", exc_info=True)
                return False
            except Exception as e:
                logger.error(f"Unexpected error for room {dto.id}: {e}", exc_info=True)
                return False

        logger.info(f"Processed {len(processed_ids)} rooms: {processed_ids}")

        try:
            await RoomManager.delete_stale_rooms(session, target_cluster_id, processed_ids)
        except Exception as e:
            logger.error(f"Error deleting stale rooms for cluster {target_cluster_id}: {e}", exc_info=True)
            return False

        logger.info(f"Sync completed for cluster {target_cluster_id}")
        BleManager.ble_update_data()
        return True
    
    
    @staticmethod
    async def get_mode_state(
        session: AsyncSession,
        room_id: int,
    ) -> NightmodeInformationDTO:
        """
        Retrieves the night mode state for a given room.

        Args:
            session: The SQLAlchemy async session.
            room_id: The ID of the room whose night mode state is being retrieved.

        Returns:
            A NightmodeInformationDTO indicating the night mode state.
        """
        try:
            result = await session.execute(
                select(Room.nightModeEnabled)
                .where(Room.id == room_id)
            )
            is_active = result.scalar_one_or_none()
            logger.debug(f"Night mode state for room {room_id}: {is_active}")
            return NightmodeInformationDTO(isNightModeActive=bool(is_active))
        except Exception as e:
            logger.error(f"Error retrieving night mode state for room {room_id}: {e}", exc_info=True)
            return None