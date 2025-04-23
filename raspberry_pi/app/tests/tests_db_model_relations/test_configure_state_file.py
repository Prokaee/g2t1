import os
import pytest
from contextlib import asynccontextmanager
from unittest.mock import patch
from main.configuration.configure_state_file import init_state_file
from main.models import StateFile


@pytest.mark.asyncio
class TestStateFileInit:

    @asynccontextmanager
    async def patched_session(self, session):
        yield session

    @patch.dict(os.environ, {
        "DEVICE_ID": "TEST_DEVICE",
        "DEVICE_ROOM_ID": "1",
        "CLUSTER_ID": "100",
        "ECHO_MODE_TIMEOUT": "30",
        "WEB_SERVER_ADDRESS": "http://localhost",
        "WEB_SERVER_PORT": "8080"
    })
    
    async def test_create_statefile(self, session):
        with patch("main.configuration.configure_state_file.get_session", lambda: self.patched_session(session)):
            await init_state_file()

        result = await session.get(StateFile, 1)

        assert result is not None
        assert result.stateFile_id == 1
        assert result.webapp_assigned_device_id == "TEST_DEVICE"
        assert result.device_room_id == 1
        assert result.cluster_id == 100
        assert result.web_server_address == "http://localhost"
        assert result.web_server_port == 8080
        assert result.echo_mode_timeout == 30
        assert result.echo_mode_settings is False
        assert result.timed_playback_settings is False
        assert result.echo_mode_start == "00:00"
        assert result.echo_mode_end == "00:00"
        assert result.timed_playback_start == "00:00"
        assert result.timed_playback_end == "00:00"
        assert result.cluster_play is False

    @patch.dict(os.environ, {
        "DEVICE_ID": "NEW_DEVICE",
        "DEVICE_ROOM_ID": "5",
        "CLUSTER_ID": "200",
        "ECHO_MODE_TIMEOUT": "15",
        "WEB_SERVER_ADDRESS": "http://newhost",
        "WEB_SERVER_PORT": "9090"
    })
    
    async def test_replace_existing_statefile(self, session):
        old_statefile = StateFile(
            stateFile_id=1,
            webapp_assigned_device_id="OLD_DEVICE",
            device_room_id=2,
            cluster_id=50,
            web_server_address="http://oldhost",
            web_server_port=1234,
            echo_mode_timeout=10,
            echo_mode_settings=False,
            timed_playback_settings=False
        )
        session.add(old_statefile)
        await session.commit()

        with patch("main.configuration.configure_state_file.get_session", lambda: self.patched_session(session)):
            await init_state_file()

        result = await session.get(StateFile, 1)

        assert result is not None
        assert result.webapp_assigned_device_id == "NEW_DEVICE"
        assert result.device_room_id == 5
        assert result.cluster_id == 200
        assert result.web_server_address == "http://newhost"
        assert result.web_server_port == 9090
        assert result.echo_mode_timeout == 15
        assert result.echo_mode_settings is False
        assert result.timed_playback_settings is False
