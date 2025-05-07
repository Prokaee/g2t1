# main/communication/backend_start_server.py
import uvicorn
from fastapi import FastAPI
from main.communication.backend_routes import router as notify_playback_router

# Eigene Server-Klasse, die Uvicorns Signal-Handler unterdrückt
class Server(uvicorn.Server):
    def install_signal_handlers(self) -> None:
        pass


def create_uvicorn_server() -> Server:
    # FastAPI-Anwendung erzeugen
    app = FastAPI()

    # Notification-Router unter /notify
    app.include_router(
        notify_playback_router,
        prefix="/notify",
        tags=["notify"]
    )
    # Playback-Router unter /playback
    app.include_router(
        notify_playback_router,
        prefix="/playback",
        tags=["playback"]
    )

    # Uvicorn-Server-Konfiguration
    config = uvicorn.Config(
        app,
        host="0.0.0.0",
        port=8001,
        log_level="info"
    )

    # Verwende unsere Custom-Server-Klasse
    return Server(config)