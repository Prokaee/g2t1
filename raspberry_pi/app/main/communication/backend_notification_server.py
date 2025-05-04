from fastapi import FastAPI, Request
import asyncio
from contextlib import asynccontextmanager
from main.logger import setup_logger

logger = setup_logger()

# muss so sein weil wir die Signalhandler in der main.py setzen
@asynccontextmanager
async def custom_lifespan(app: FastAPI):
    try:
        yield
    except asyncio.CancelledError:
        pass


app = FastAPI(lifespan=custom_lifespan)


async def dummy(data: dict):
    try:
        await asyncio.sleep(0.5)
        print(f"Dummy function executed with {data}")
    except Exception as e:
        print(f"Error in dummy task: {e}")

@app.post("/notify/playlist/update")
async def notify_playlist_update(request: Request):
    data = await request.json()
    asyncio.create_task(dummy(data))
    return {"status": "Playlist update received"}

@app.post("/notify/playlist/song/update")
async def notify_playlist_song_update(request: Request):
    data = await request.json()
    asyncio.create_task(dummy(data))
    return {"status": "Playlist song update received"}

@app.post("/notify/cluster")
async def notify_cluster(request: Request):
    data = await request.json()
    asyncio.create_task(dummy(data))
    return {"status": "Cluster update received"}

@app.post("/notify/mode/timedPlayback")
async def notify_mode_timed_playback(request: Request):
    data = await request.json()
    asyncio.create_task(dummy(data))
    return {"status": "Timed Playback mode update received"}

@app.post("/notify/mode/nightMode")
async def notify_mode_night_mode(request: Request):
    data = await request.json()
    asyncio.create_task(dummy(data))
    return {"status": "Night mode update received"}

@app.post("/notify/mode/eco")
async def notify_mode_eco(request: Request):
    data = await request.json()
    asyncio.create_task(dummy(data))
    return {"status": "Eco mode update received"}

@app.post("/notify/room")
async def notify_room_update(request: Request):
    data = await request.json()
    asyncio.create_task(dummy(data))
    return {"status": "Room update received"}

@app.post("/notify/arduino")
async def notify_arduino_update(request: Request):
    data = await request.json()
    asyncio.create_task(dummy(data))
    return {"status": "Arduino update received"}

@app.post("/notify/speaker")
async def notify_speaker_update(request: Request):
    data = await request.json()
    asyncio.create_task(dummy(data))
    return {"status": "Speaker update received"}

