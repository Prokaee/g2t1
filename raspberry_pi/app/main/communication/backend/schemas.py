# main/communication/schemas.py

from pydantic import BaseModel, Field, validator
from typing import List, Optional
from datetime import time, timedelta
from isodate import parse_duration
from typing import Set

#import set 

class ClusterDTO(BaseModel):
    id: int
    name: str
    playlist1_id: Optional[int] = Field(None, alias="playlist1")
    playlist2_id: Optional[int] = Field(None, alias="playlist2")
    is_playing: Optional[bool] = Field(..., alias="isPlaying")
    current_song_id: Optional[int] = Field(None, alias="currentSongId")
    current_playlist_id: Optional[int] = Field(None, alias="currentPlaylistId")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True

class PlaybackResponseDTO(BaseModel):
    cluster_id: int = Field(..., alias="clusterId")
    is_playing: bool = Field(..., alias="isPlaying")
    current_song_id: Optional[int] = Field(None, alias="currentSong")
    current_playlist_id: Optional[int] = Field(None, alias="currentPlaylist")

class PlaylistDTO(BaseModel):
    id:         int
    title:      str
    songs:      List[int]         = Field(default_factory=list, alias="Songs")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True



class RoomDTO(BaseModel):
    id: int
    name: str
    nightModeEnabled: Optional[bool]    = Field(..., alias="nightModeEnabled")
    startTime: Optional[time]           = Field(..., alias="startTime")
    endTime: Optional[time]             = Field(..., alias="endTime")
    ecoModeEnabled: Optional[bool]      = Field(..., alias="ecoModeEnabled")
    ecoModeCooldown: Optional[int] = Field(None, alias="ecoModeCooldown")
    timedPlaybackEnabled: Optional[bool] = Field(..., alias="timedPlaybackEnabled")
    timedPlaybackStart: Optional[time]  = Field(None, alias="timedPlaybackStart")
    cluster: int               = Field(..., alias="clusterid")
    speakers: Set[int]         = Field(default_factory=set, alias="speakers")
    sensorStations: Set[int]   = Field(default_factory=set, alias="sensorStations")

    @validator("ecoModeCooldown", pre=True, always=True)
    def parse_eco_mode_cooldown(cls, v):
        if v is None:
            return None
        if isinstance(v, (int, float)):
            return int(v)
        if isinstance(v, str):
            try:
                td = parse_duration(v)
            except Exception:
                raise ValueError(f"Invalid ISO 8601 duration string: {v}")
            return int(td.total_seconds)  # Convert to milliseconds
        raise ValueError("ecoModeCooldown must be int, float or ISO-8601 string")


    class Config:
        allow_population_by_field_name = True
        orm_mode = True

class SongDTO(BaseModel):
    song_id: int = Field(..., alias="song_id")
    song_name: str = Field(..., alias="song_name")
    artist: str
    seconds: int
    song_path: str
    playlist_id: int = Field(..., alias="playlist_id")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True

class SensorStationDTO(BaseModel):
    id: int
    generateId: int = Field(..., alias="generateId")
    room_id: int = Field(..., alias="room_id")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True

class RaspberryPiDTO(BaseModel):
    id: int
    generateId: int = Field(..., alias="generatedId")
    cluster: Optional[int] = Field(None, alias="cluster")
    sensorStations: List[int] = Field(default_factory=list, alias="sensorStations")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True