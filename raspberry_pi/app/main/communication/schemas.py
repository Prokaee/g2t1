# main/communication/schemas.py

from pydantic import BaseModel, Field, validator
from typing import List, Optional
from datetime import time, timedelta
from isodate import parse_duration
from main.models import PlaylistVisibility

class ClusterDTO(BaseModel):
    id: int
    name: str
    playlist1Id: Optional[int] = Field(None, alias="playlist1Id")
    playlist2Id: Optional[int] = Field(None, alias="playlist2Id")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True

class SongItemDTO(BaseModel):
    song_id: int = Field(..., alias="song_id")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True


class PlaylistDTO(BaseModel):
    id: int
    title: str
    visibility: PlaylistVisibility
    songs: List[SongItemDTO] = []

    class Config:
        orm_mode = True

class RoomDTO(BaseModel):
    id: int
    name: str
    nightModeEnabled: bool = Field(..., alias="nightModeEnabled")
    startTime: time = Field(..., alias="startTime")
    endTime: time = Field(..., alias="endTime")
    ecoModeEnabled: bool = Field(..., alias="ecoModeEnabled")
    ecoModeCooldown: Optional[timedelta] = Field(None, alias="ecoModeCooldown")
    timedPlaybackEnabled: bool = Field(..., alias="timedPlaybackEnabled")
    timedPlaybackStart: Optional[time] = Field(None, alias="timedPlaybackStart")
    cluster_id: int = Field(..., alias="cluster_id")

    @validator("ecoModeCooldown", pre=True)
    def parse_eco_mode_cooldown(cls, v):
        if isinstance(v, str):
            return parse_duration(v)
        return v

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
    raspberry_pi_id: int = Field(..., alias="raspberry_pi_id")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True

class RaspberryPiDTO(BaseModel):
    id: int
    generateId: int = Field(..., alias="generateId")
    ipAddress: str = Field(..., alias="ipAddress")
    clusterId: Optional[int] = Field(None, alias="clusterId")
    sensorStations: List[SensorStationDTO] = Field(default_factory=list, alias="sensorStations")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True