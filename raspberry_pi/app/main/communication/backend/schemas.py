# main/communication/schemas.py

from pydantic import BaseModel, Field, validator
from typing import List, Optional
from datetime import time, timedelta
from isodate import parse_duration
from typing import Set


class ClusterDTO(BaseModel):
    """
    Data Transfer Object representing a Cluster.
    It typically holds information about the cluster's identity, associated playlists,
    and its current playback state.
    """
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
    """
    Data Transfer Object used for responding with the current playback status
    of a cluster.
    """
    cluster_id: int = Field(..., alias="clusterId")
    is_playing: bool = Field(..., alias="isPlaying")
    current_song_id: Optional[int] = Field(None, alias="currentSong")
    current_playlist_id: Optional[int] = Field(None, alias="currentPlaylist")

class PlaylistDTO(BaseModel):
    """
    Data Transfer Object representing a Playlist.
    It includes the playlist's identity, title, and a list of song IDs it contains.
    """
    id:         int
    title:      str
    songs:      List[int]         = Field(default_factory=list, alias="Songs")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True

class RoomDTO(BaseModel):
    """
    Data Transfer Object representing a Room.
    Contains details about the room's settings, such as night mode, eco mode,
    timed playback, and its association with a cluster and devices.
    """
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
    sensorStationGeneratedId : List[int] = Field(default_factory=list, alias="sensorStationGeneratedId")
    sensorStations: Set[int]   = Field(default_factory=set, alias="sensorStations")

    @validator("ecoModeCooldown", pre=True, always=True)
    def parse_eco_mode_cooldown(cls, v):
        """
        Validates and parses the ecoModeCooldown field.
        It can accept an integer (milliseconds), a float (milliseconds),
        or an ISO 8601 duration string, converting it to an integer representing milliseconds.
        """
        if v is None:
            return None
        if isinstance(v, (int, float)):
            return int(v)
        if isinstance(v, str):
            try:
                td = parse_duration(v)
            except Exception:
                raise ValueError(f"Invalid ISO 8601 duration string: {v}")
            return int(td.total_seconds() * 1000)
        raise ValueError("ecoModeCooldown must be int, float or ISO-8601 string")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True

class NightmodeInformationDTO(BaseModel):
    isNightModeActive: Optional[bool] = Field(None, alias="isNightModeActive")

class SongDTO(BaseModel):
    """
    Data Transfer Object representing a Song.
    Contains metadata about a song, including its ID, name, artist, duration,
    file path, and an associated playlist ID.
    """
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
    """
    Data Transfer Object representing a Sensor Station.
    Includes its unique identifier, generated ID, and associated room ID.
    """
    id: int
    generateId: int = Field(..., alias="generateId")
    room_id: int = Field(..., alias="room_id")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True

class RaspberryPiDTO(BaseModel):
    """
    Data Transfer Object representing a Raspberry Pi device.
    Contains its identifiers, associated cluster ID, and a list of sensor station IDs.
    """
    id: int
    generateId: int = Field(..., alias="generatedId")
    cluster: Optional[int] = Field(None, alias="cluster")
    sensorStations: List[int] = Field(default_factory=list, alias="sensorStations")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True