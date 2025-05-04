import uvicorn
from uvicorn import Config
from main.communication.backend_notification_server import app
from main.logger import setup_logger

logger = setup_logger()

class Server(uvicorn.Server):
    def install_signal_handlers(self) -> None:
        pass  # Disable uvicorn's internal signal handling

def create_uvicorn_server(host="0.0.0.0", port=8081):
    config = Config(app=app, host=host, port=port, loop="asyncio", log_level="info")
    return Server(config)
