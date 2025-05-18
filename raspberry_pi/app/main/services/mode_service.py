"""
This module contains the ModeService class, responsible for managing night mode
and eco mode state updates for Rooms based on their configured schedules.
"""

from datetime import datetime, time
from zoneinfo import ZoneInfo
from typing import List

from sqlalchemy.ext.asyncio import AsyncSession

from main.database.room_crud import RoomManager
from main.models import Room    


class ModeService:
    """
    Provides periodic checks to update Room entities' nightModeIsNighttime
    and ecoModeEnabled states based on current time and configured thresholds.
    """

    @staticmethod
    async def check_night_time(session: AsyncSession) -> None:
        """
        Update each Room's nightModeIsNighttime flag if the current local time
        falls within its night-mode window.

        
        Loads all Rooms.
        Skips those without night mode enabled or missing start/end times.
        Correctly handles windows that span midnight.
        Adds modified Rooms to the session; does NOT commit (caller handles commit).,

        :param session: AsyncSession used for database operations.
        """
        now = datetime.now(ZoneInfo("Europe/Vienna")).time()
        rooms: List[Room] = await RoomManager.get_all_rooms(session)

        for room in rooms:
            if not getattr(room, "nightModeEnabled", False):
                continue

            start: time = room.startTime
            end: time = room.endTime
            if start is None or end is None:
                continue  # skip invalid configurations

            if start < end:
                is_night = start <= now <= end
            else:
                # Window spans midnight (e.g. 22:00–06:00)
                is_night = now >= start or now <= end

            if getattr(room, "nightModeIsNighttime", None) != is_night:
                room.nightModeisNighttime = is_night
                session.add(room)

  

