"""
This module contains helper functions for database operations related to BLE (Bluetooth Low Energy) devices.
It includes functions to get the current state of a device and to update the device data in the database.
"""

from typing import Optional, Dict
from sqlalchemy import text, select
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Any, Optional, Tuple
from main.models import SensorStation, StateFile, Song, Room, Cluster, Playlist
from main.database.cluster_crud import ClusterManager
from main.database.song_crud import SongManager
from main.database.room_crud import RoomManager
from main.database.playlist_crud import PlaylistManager
import json




async def get_device_state(session: AsyncSession, arduino_generated_id, data) -> Any:
    """
    Get the current state of the arduino device from the database using the Arduino ID.

    Args:
        session (AsyncSession): The database session to use.
        arduino_id (str): The Arduino ID of the device.

    Returns:
        Dict[str, Any]: A dictionary representing the current state of the device.
    """

   
    async with session.begin():
        cluster = await ClusterManager.get_cluster_from_statefile(session)

        if cluster:
            data["media_state"] = None if cluster.is_playing is None else (0x01 if cluster.is_playing is True else 0x00)
            
            current_song = await SongManager.get_by_id(session, cluster.current_song_id)
            data["track_title"] = current_song.song_name if current_song else None
            data["track_duration"] = current_song.seconds if current_song else None
          
            if cluster.current_playlist_id is not None:
                data["is_playlist_active"] = True

                current_playlist = await PlaylistManager.get_by_id(session, cluster.current_playlist_id)
                data["playlist_name"] = current_playlist.title if current_playlist else None
          
                # Query for the next song in the playlist
                if cluster.current_song_id is not None and cluster.current_playlist_id is not None:
                    next_song = await ClusterManager.get_next_song_in_playlist(session)
        
                    data["next_track_title"] = next_song.song_name  if next_song is not None else None
            else:
                data["is_playlist_active"] = False
        

               
            room = await RoomManager.get_room_by_sensor_station_id(session, arduino_generated_id)
            print(f"Room: {room}")
            if room is not None:
                pass
                
                data["night_mode_is_active"] = room.nightModeEnabled if room.nightModeEnabled is not None else None
                data["night_mode_is_nighttime"] = room.nightModeisNighttime if room.nightModeisNighttime is not None else None
                data["night_mode_start"] = room.startTime.strftime("%H:%M") if room.startTime is not None else None
                data["night_mode_end"] = room.endTime.strftime("%H:%M") if room.endTime is not None else None
                data["eco_mode_status"] = room.ecoModeEnabled if room.ecoModeEnabled is not None else None
                data["eco_mode_sensor_timeout"] = room.ecoModeCooldown if room.ecoModeCooldown is not None else None
                data["next_timed_playback"] = room.timedPlaybackStart.strftime("%H:%M") if room.timedPlaybackStart is not None else None
           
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
        result = await session.execute(
            select(Room.sensorStationGeneratedId)
        )
        all_ids = []
        for json_array in result.scalars():
            if json_array is not None:
                all_ids.extend(json_array)
        return all_ids

    
    return None

    
