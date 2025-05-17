"""
This module contains helper functions for database operations related to BLE (Bluetooth Low Energy) devices.
It includes functions to get the current state of a device and to update the device data in the database.
"""

from typing import Optional, Dict
from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Any, Optional, Tuple
from main.models import SensorStation, StateFile, Song, Room
from main.database.statefile_crud import get_statefile
from main.database.playlist_crud import PlaylistManager #TODO aaron


async def get_device_state(session: AsyncSession, arduino_generated_id) -> Any:
    """
    Get the current state of the arduino device from the database using the Arduino ID.

    Args:
        session (AsyncSession): The database session to use.
        arduino_id (str): The Arduino ID of the device.

    Returns:
        Dict[str, Any]: A dictionary representing the current state of the device.
    """
    data = {
        "track_title": None,
        "next_track_title":None,
        "playlist_name": None,
        "track_duration": None,

        "media_state": None,
        "is_playlist_active": True,
        
        "night_mode_is_active": None,
        "night_mode_is_nighttime": None,
        "night_mode_start": None,
        "night_mode_end": None,
        
        "eco_mode_status": None,
        "eco_mode_sensor_timeout": None,

        "next_timed_playback": None
    }
   
    async with session.begin():
        state_file_result = await session.execute(select(StateFile))
        state_file: Optional[StateFile] = state_file_result.scalar_one_or_none()
    
        if state_file:
            data["track_title"] = state_file.currently_running_song_id
            data["media_state"] = state_file.cluster_play if state_file.cluster_play is not None else None
        
            if state_file.currently_running_song_id is not None:
                current_song_result = await session.execute(select(Song).where(Song.song_id == state_file.currently_running_song_id))
                current_song: Optional[Song] = current_song_result.scalar_one_or_none()
                if current_song:
                    data["track_title"] = current_song.song_name if current_song.song_name is not None else None
                    data["track_duration"] = current_song.seconds
          
            if state_file.currently_running_playlist_id is not None:
                data["is_playlist_active"] = 1

                current_playlist_result = await session.execute(select(Playlist).where(Playlist.id == state_file.currently_running_playlist_id))
                current_playlist: Optional[Playlist] = current_playlist_result.scalar_one_or_none()
                
                if current_playlist:
                    data["playlist_name"] = current_playlist.title
        
                # Query for the next song in the playlist
                if state_file.currently_running_song_id is not None and state_file.currently_running_playlist_id is not None:
                    next_song: Optional[Song] = await get_next_song_in_playlist(session)
                    data["next_track_title"] = next_song.song_name  if next_song is not None else None
            else:
                data["is_playlist_active"] = 0
        
            if state_file.device_room_id is not None:
                room_result = await session.execute(
                    select(Room)
                    .join(Room.sensorStations)
                    .where(SensorStation.generateId == arduino_generated_id)
                )
                room: Optional[Room] = room_result.scalar_one_or_none()
                if room:
                    data["night_mode_is_active"] = room.nightModeEnabled
                    data["night_mode_is_nighttime"] = room.nightModeisNighttime
                    data["night_mode_start"] = room.startTime.strftime("%H:%M:%S") if room.startTime is not None else None
                    data["night_mode_end"] = room.endTime.strftime("%H:%M:%S") if room.endTime is not None else None
                    data["eco_mode_status"] = room.ecoModeEnabled if room.ecoModeEnabled is not None else None
                    data["eco_mode_sensor_timeout"] = room.ecoModeCooldown if room.ecoModeCooldown is not None else None
                    data["next_timed_playback"] = room.timedPlaybackStart.strftime("%H:%M:%S") if room.timedPlaybackStart is not None else None
        
    return data


async def getSensorStationIds(session: AsyncSession) -> Any:
    """
    Get the sensor station (cluster) associated with the given Arduino ID.

    Args:
        session (AsyncSession): The database session to use.
        arduino_id (str): The Arduino ID to search for.

    Returns:
        Optional[Cluster]: The cluster associated with the Arduino ID, or None if not found.
    """
     
    async with session.begin():
        result = await session.execute(select(SensorStation.generateId))
        return result.scalars().all()
    
