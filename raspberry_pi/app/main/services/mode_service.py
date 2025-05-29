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
from main.communication.speaker.music_player import player
from main.services.playback_control_service import PlaybackControlService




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
        from main.communication.ble_arduino.ble_backend_interface import BleManager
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
                
                if is_night:
                    await PlaybackControlService.stop_playback(session)
                else:
                    await PlaybackControlService.start_arduino(session)
                
                if is_night == room.isMuted:
                    return
                else:
                    room.isMuted = is_night 

                
            
                session.add(room)
                await session.commit()  # Ensure changes are written to the database
                BleManager.ble_update_data()  # Update the BLE device with the new state
        return



    @staticmethod
    async def handle_eco_mode_sensor(session: AsyncSession, sensor_station_id: int, is_active: bool) -> None:
        """
        Update the ecoModeEnabled flag for the Room associated with the given sensor station.
        
        :param session: AsyncSession used for database operations.
        :param sensor_station_id: ID of the sensor station.
        :param is_active: New state of the eco mode.
        """
        room = await RoomManager.get_room_by_sensor_station_id(session, sensor_station_id)
        if room:
            if not room.ecoModeEnabled or (room.nightModeEnabled and room.nightModeisNighttime):
                return
            if room.isMuted == is_active:
                room.isMuted = not is_active      
                session.add(room)

                
            
            if is_active:
                await player.start_or_resume()
            else:
                await player.pause()

        await session.commit()  # Ensure changes are written to the database



    @staticmethod
    async def handle_night_mode_button(session: AsyncSession, sensor_station_id: int, is_active: bool) -> None:
        """
        This is an endpoint for the ble_notification module. When the night mode button is pressed on the Arduino,
        it will call this method to update the night mode state of the Room.
        
        :param session: AsyncSession used for database operations.
        :param sensor_station_id: ID of the Sensor Station.
        :param is_active: New state of the night mode.
        """
        room = await RoomManager.get_room_by_sensor_station_id(session, sensor_station_id)
        if room:
            if room.nightModeEnabled != is_active:
                room.nightModeEnabled = is_active
                session.add(room)
        await session.commit()  # Ensure changes are written to the database

            
            