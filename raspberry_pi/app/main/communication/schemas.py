# main/communication/schemas.py

from pydantic import BaseModel, Field, validator
from typing import List, Optional
from datetime import time, timedelta
from isodate import parse_duration
from main.models import PlaylistVisibility
from typing import Set

#import set 

class ClusterDTO(BaseModel):
    id: int
    name: str
    playlist1Id: Optional[int] = Field(None, alias="playlist1")
    playlist2Id: Optional[int] = Field(None, alias="playlist2")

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
    visibility: PlaylistVisibility    = Field(..., alias="playlistVisibility")
    songs:      List[int]         = Field(default_factory=list, alias="Songs")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True

class RoomDTO(BaseModel):
    id: int
    name: str
    nightModeEnabled: bool    = Field(..., alias="nightModeEnabled")
    startTime: time           = Field(..., alias="startTime")
    endTime: time             = Field(..., alias="endTime")
    ecoModeEnabled: bool      = Field(..., alias="ecoModeEnabled")
    ecoModeCooldown: Optional[timedelta] = Field(None, alias="ecoModeCooldown")
    timedPlaybackEnabled: bool = Field(..., alias="timedPlaybackEnabled")
    timedPlaybackStart: Optional[time]  = Field(None, alias="timedPlaybackStart")
    cluster: int               = Field(..., alias="cluster_id")
    speakers: Set[int]         = Field(default_factory=set, alias="speakers")
    sensorStations: Set[int]   = Field(default_factory=set, alias="sensorStations")

    @validator("ecoModeCooldown", pre=True, always=True)
    def parse_eco_mode_cooldown(cls, v):
        if v is None:
            return None
        if isinstance(v, str):
            try:
                return parse_duration(v)
            except Exception:
                raise ValueError(f"Invalid ISO 8601 duration string: {v}")
        if isinstance(v, (int, float)): # Falls Backend Duration als Sekunden sendet
            return timedelta(seconds=v)
        return v # Sollte timedelta sein, wenn es schon geparst wurde (unwahrscheinlich für pre=True)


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
    clusterId: Optional[int] = Field(None, alias="clusterId")
    sensorStations: List[int] = Field(default_factory=list, alias="sensorStations")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True