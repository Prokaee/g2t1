import yaml
from pathlib import Path

class ConfigError(Exception):
    pass

REQUIRED_FIELDS = [
    "webapp_assigned_device_id",
    "device_room_id",
    "cluster_id",
    "web_server_address",
    "web_server_port",
    "echomode_timeout",
]

def load_config(path: str = "config.yaml" ) -> dict:
    """
    Load configuration data from a YAML file.

    Locates the YAML file relative to the project root (assumed to be 3 levels
    up from this file's directory), loads it, and validates that all
    REQUIRED_FIELDS are present.
    """
    config_path = Path(__file__).resolve().parents[3] / path

    if not config_path.exists():
        raise ConfigError(f"Config file not found: {config_path}")

    with config_path.open("r", encoding="utf-8") as f:
        config = yaml.safe_load(f)

    missing = [key for key in REQUIRED_FIELDS if key not in config]
    if missing:
        raise ConfigError(f"Missing required config keys: {', '.join(missing)}")

    return config
