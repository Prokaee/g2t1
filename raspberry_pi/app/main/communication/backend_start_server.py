# main/communication/backend_start_server.py
import uvicorn
from fastapi import FastAPI
from main.communication.backend_routes import router as notify_playback_router
from contextlib import asynccontextmanager
import asyncio

@asynccontextmanager
async def custom_lifespan(app: FastAPI):
    try:
        yield
    except asyncio.CancelledError:
        pass

def create_uvicorn_server():
    # 1) FastAPI-Instanz mit deinem custom_lifespan
    app = FastAPI(lifespan=custom_lifespan)

    # 2) Hier hängst du deinen Router an:
    app.include_router(
        notify_playback_router,
        prefix="/notify",    # alle /cluster, /playlist1… werden zu /notify/cluster etc.
        tags=["notify"]
    )
    app.include_router(
        notify_playback_router,
        prefix="/playback",  # alle /start, /stop, /skip werden zu /playback/start etc.
        tags=["playback"]
    )

    # 4) Uvicorn-Server konfigurieren
    config = uvicorn.Config(
        app,
        host="0.0.0.0",
        port=8001,
        log_level="info"
    )
    return uvicorn.Server(config)
