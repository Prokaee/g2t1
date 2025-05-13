import io
from typing import List, Optional
from fastapi import FastAPI, HTTPException, Path, Request
from fastapi.responses import StreamingResponse
from pydantic import BaseModel, Field
import uvicorn

# --- DTO-Klassen, exakt wie im Client definiert --- #

class SensorStationDTO(BaseModel):
    id: int
    generateId: int = Field(..., alias="generateId")
    room_id: int   = Field(..., alias="room_id")
    raspberry_pi_id: int = Field(..., alias="raspberry_pi_id")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True

class RaspberryPiDTO(BaseModel):
    id: int
    generateId: int  = Field(..., alias="generateId")
    ipAddress: str   = Field(..., alias="ipAddress")
    clusterId: Optional[int] = Field(None, alias="clusterId")
    sensorStations: List[SensorStationDTO] = Field(default_factory=list, alias="sensorStations")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True

class ClusterDTO(BaseModel):
    id: int
    name: str
    playlist1Id: Optional[int] = Field(None, alias="playlist1Id")
    playlist2Id: Optional[int] = Field(None, alias="playlist2Id")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True

class PlaylistDTO(BaseModel):
    id: int
    title: str
    visibility: str
    songs: List[int] = Field(default_factory=list, alias="songs")  # nur IDs!

    class Config:
        allow_population_by_field_name = True
        orm_mode = True

class RoomDTO(BaseModel):
    id: int
    name: str
    nightModeEnabled: bool   = Field(..., alias="nightModeEnabled")
    startTime: str           = Field(..., alias="startTime")
    endTime: str             = Field(..., alias="endTime")
    ecoModeEnabled: bool     = Field(..., alias="ecoModeEnabled")
    ecoModeCooldown: Optional[str] = Field(None, alias="ecoModeCooldown")
    timedPlaybackEnabled: bool     = Field(..., alias="timedPlaybackEnabled")
    timedPlaybackStart: Optional[str] = Field(None, alias="timedPlaybackStart")
    cluster_id: int   = Field(..., alias="cluster_id")
    speakers: Optional[List[int]]      = Field(default_factory=list, alias="speakers")
    sensorStations: Optional[List[int]] = Field(default_factory=list, alias="sensorStations")

    class Config:
        allow_population_by_field_name = True
        orm_mode = True

# --- App & In-Memory-Daten --- #

app = FastAPI(title="Mock Java Backend für GrooveTrail")

RPI_GENERATED_ID        = 200
DB_ID_FOR_RPI           = 1
CLUSTER_ID              = 50
DEFAULT_PLAYLIST_ID     = 501
ALTERNATIVE_PLAYLIST_ID = 502
ROOM_IDS                = [601, 602]
SONG_IDS_DEFAULT        = [1, 2, 3]
SONG_IDS_ALT            = [4, 5]

# Simulierte MP3-Binaries
SONG_BINARY = {
    1: (b"MP3DATA1", "song1 - a - 10.mp3"),
    2: (b"MP3DATA2", "song2 - b - 11.mp3"),
    3: (b"MP3DATA3", "song3 - c - 12.mp3"),
    4: (b"MP3DATA4", "song4 - d - 13.mp3"),
    5: (b"MP3DATA5", "song5 - e - 14.mp3"),
}

MOCK = {
    "raspberry_pis": {
        RPI_GENERATED_ID: {
            "db_id": DB_ID_FOR_RPI,
            "ipAddress": "127.0.0.1",
            "clusterId": CLUSTER_ID,
            "sensorStations": [
                {"id": 701, "generateId": 711, "room_id": ROOM_IDS[0], "raspberry_pi_id": DB_ID_FOR_RPI}
            ]
        }
    },
    "clusters": {
        CLUSTER_ID: {
            "name": "MockCluster",
            "playlist1Id": DEFAULT_PLAYLIST_ID,
            "playlist2Id": ALTERNATIVE_PLAYLIST_ID
        }
    },
    "playlists": {
        DEFAULT_PLAYLIST_ID: {
            "title": "Default Mock",
            "visibility": "PUBLIC",
            "songs": SONG_IDS_DEFAULT
        },
        ALTERNATIVE_PLAYLIST_ID: {
            "title": "Alternative Mock",
            "visibility": "PRIVATE",
            "songs": SONG_IDS_ALT
        }
    },
    "rooms": {
        ROOM_IDS[0]: {
            "name": "Wohnzimmer",
            "nightModeEnabled": False,
            "startTime": "22:00:00",
            "endTime": "06:00:00",
            "ecoModeEnabled": True,
            "ecoModeCooldown": "PT15M",
            "timedPlaybackEnabled": False,
            "timedPlaybackStart": None,
            "cluster_id": CLUSTER_ID,
            "speakers": [801],
            "sensorStations": [701]
        },
        ROOM_IDS[1]: {
            "name": "Küche",
            "nightModeEnabled": True,
            "startTime": "23:00:00",
            "endTime": "05:00:00",
            "ecoModeEnabled": False,
            "ecoModeCooldown": None,
            "timedPlaybackEnabled": True,
            "timedPlaybackStart": "08:00:00",
            "cluster_id": CLUSTER_ID,
            "speakers": [802],
            "sensorStations": [702]
        }
    }
}

# --- Endpunkte --- #

@app.get("/device/raspberry-pi/{gen_id}", response_model=RaspberryPiDTO)
async def get_pi(gen_id: int = Path(..., description="Generated ID")):
    entry = MOCK["raspberry_pis"].get(gen_id)
    if not entry:
        raise HTTPException(404, f"RPi {gen_id} nicht gefunden")
    return RaspberryPiDTO(
        id=entry["db_id"],
        generateId=gen_id,
        ipAddress=entry["ipAddress"],
        clusterId=entry["clusterId"],
        sensorStations=entry["sensorStations"]
    )

@app.get("/device/raspberry-pi/{gen_id}/cluster", response_model=ClusterDTO)
async def get_cluster(gen_id: int = Path(...)):
    pi = MOCK["raspberry_pis"].get(gen_id)
    if not pi or pi["clusterId"] is None:
        raise HTTPException(404, "Kein Cluster konfiguriert")
    c = MOCK["clusters"][pi["clusterId"]]
    return ClusterDTO(
        id=pi["clusterId"],
        name=c["name"],
        playlist1Id=c["playlist1Id"],
        playlist2Id=c["playlist2Id"]
    )

@app.get("/device/raspberry-pi/{gen_id}/playlist1", response_model=PlaylistDTO)
async def get_playlist1(gen_id: int = Path(...)):
    pi = MOCK["raspberry_pis"].get(gen_id)
    cid = pi and pi["clusterId"]
    if not cid:
        raise HTTPException(404, "Keine Cluster-ID")
    pl = MOCK["playlists"][ MOCK["clusters"][cid]["playlist1Id"] ]
    return PlaylistDTO(id=MOCK["clusters"][cid]["playlist1Id"], **pl)

@app.get("/device/raspberry-pi/{gen_id}/playlist2", response_model=PlaylistDTO)
async def get_playlist2(gen_id: int = Path(...)):
    pi = MOCK["raspberry_pis"].get(gen_id)
    cid = pi and pi["clusterId"]
    if not cid:
        raise HTTPException(404, "Keine Cluster-ID")
    pl = MOCK["playlists"][ MOCK["clusters"][cid]["playlist2Id"] ]
    return PlaylistDTO(id=MOCK["clusters"][cid]["playlist2Id"], **pl)

@app.get("/device/raspberry-pi/{gen_id}/rooms", response_model=List[RoomDTO])
async def get_rooms(gen_id: int = Path(...)):
    pi = MOCK["raspberry_pis"].get(gen_id)
    cid = pi and pi["clusterId"]
    if cid is None:
        return []
    out = []
    for rid, r in MOCK["rooms"].items():
        if r["cluster_id"] == cid:
            out.append(RoomDTO(id=rid, **r))
    return out

@app.post("/device/raspberry-pi/{gen_id}/register", response_model=RaspberryPiDTO)
async def register(gen_id: int = Path(...), request: Request = None):
    client_ip = request.client.host if request else "0.0.0.0"
    pi = MOCK["raspberry_pis"].setdefault(gen_id, {
        "db_id": max(v["db_id"] for v in MOCK["raspberry_pis"].values()) + 1,
        "ipAddress": client_ip,
        "clusterId": None,
        "sensorStations": []
    })
    return RaspberryPiDTO(
        id=pi["db_id"],
        generateId=gen_id,
        ipAddress=pi["ipAddress"],
        clusterId=pi["clusterId"],
        sensorStations=pi["sensorStations"]
    )

@app.get("/device/raspberry-pi/download/song/{song_id}")
async def download_song(
    song_id: int = Path(..., description="Song ID")
):
    entry = SONG_BINARY.get(song_id)
    if not entry:
        raise HTTPException(404, f"Song {song_id} nicht gefunden")
    data, fname = entry
    headers = {"Content-Disposition": f'attachment; filename="{fname}"'}
    return StreamingResponse(io.BytesIO(data), media_type="application/octet-stream", headers=headers)

if __name__ == "__main__":
    uvicorn.run("mock_java_backend:app", host="0.0.0.0", port=8080, reload=True)
