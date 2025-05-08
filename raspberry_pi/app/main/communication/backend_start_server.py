import uvicorn
from fastapi import FastAPI
from main.communication.backend_routes import router as backend_api_router 

class Server(uvicorn.Server):
    """Custom Uvicorn Server that overrides signal handler installation."""
    def install_signal_handlers(self) -> None:
        """Prevent Uvicorn from installing its own signal handlers."""
        pass


def create_uvicorn_server() -> Server:
    """
    Create and configure the FastAPI application and the custom Uvicorn server.

    Initializes the FastAPI app, includes the API routers under their
    respective prefixes ('/notify' and '/playback'), configures Uvicorn
    settings (host, port, log level), and returns an instance of the
    custom `Server` class, ready to be served.

    Returns:
        An instance of the custom `Server` class wrapping the configured app.
    """

    app = FastAPI(title="Raspberry Pi Backend Listener")

    app.include_router(
        backend_api_router,
        prefix="/notify",
        tags=["notifications"] 
    )

    app.include_router(
        backend_api_router,
        prefix="/playback",
        tags=["playback"] 
    )

    config = uvicorn.Config(
        app,
        host="0.0.0.0", 
        port=8001,      
        log_level="info" 
    )

    return Server(config)