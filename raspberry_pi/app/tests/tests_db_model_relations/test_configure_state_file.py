import pytest
import tempfile
import yaml
import os
from main.configuration.config_loader import load_config, ConfigError

@pytest.fixture
def valid_config_data():
    return {
        "webapp_assigned_device_id": "raspi-001",
        "device_room_id": 1,
        "cluster_id": 1,
        "web_server_address": "localhost",
        "web_server_port": 8080,
        "echomode_timeout": 300
    }

def test_load_config_success(valid_config_data):
    with tempfile.NamedTemporaryFile("w", suffix=".yaml", delete=False) as tmp:
        yaml.dump(valid_config_data, tmp)
        tmp_path = tmp.name

    try:
        loaded_config = load_config(tmp_path)
        assert loaded_config == valid_config_data
    finally:
        os.remove(tmp_path)

def test_load_config_missing_file():
    with pytest.raises(ConfigError) as excinfo:
        load_config("non_existent_file.yaml")
    assert "Config file not found" in str(excinfo.value)

def test_load_config_missing_keys(valid_config_data):
    del valid_config_data["webapp_assigned_device_id"]

    with tempfile.NamedTemporaryFile("w", suffix=".yaml", delete=False) as tmp:
        yaml.dump(valid_config_data, tmp)
        tmp_path = tmp.name

    try:
        with pytest.raises(ConfigError) as excinfo:
            load_config(tmp_path)
        assert "Missing required config keys" in str(excinfo.value)
    finally:
        os.remove(tmp_path)
