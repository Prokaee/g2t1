import os
import pytest
from contextlib import asynccontextmanager
from unittest.mock import patch
from main.configuration.configure_state_file import init_state_file
from main.models import StateFile


@pytest.mark.asyncio
class TestStateFileInit:

    @asynccontextmanager # basicly mock the get_session function
    async def patched_session(self, session):
        yield session


    @patch.dict(os.environ, {  # Mocking environment variables
        "DEVICE_ID": "TEST_DEVICE",
        "DEVICE_ROOM_ID": "ROOM1",
        "CLUSTER_ID": "CLUSTER_A",
        "WEB_SERVER_ADDRESS": "http://localhost"
    })

    async def test_create_statefile(self, session):

        with patch("main.configuration.configure_state_file.get_session", lambda: self.patched_session(session)):
            await init_state_file()

        result = await session.get(StateFile, 1)

        assert result is not None
        assert result.stateFile_id == 1
        assert result.webapp_assigned_device_id == "TEST_DEVICE"
        assert result.device_room_id == "ROOM1"
        assert result.cluster_id == "CLUSTER_A"
        assert result.web_server_address == "http://localhost"
        assert result.is_playing == "off"
        assert result.echo_mode_settings == "off"
        assert result.night_mode_settings == "off"
        assert result.timed_playback_settings == "off"

    @patch.dict(os.environ, {  # Mocking environment new variables
        "DEVICE_ID": "NEW_TEST_DEVICE",
        "DEVICE_ROOM_ID": "NEW_ROOM",
        "CLUSTER_ID": "NEW_CLUSTER",
        "WEB_SERVER_ADDRESS": "http://newlocalhost"
    })

    async def test_replace_existing_statefile(self, session):
        state_file = StateFile(
            stateFile_id=1,
            webapp_assigned_device_id="OLD",
            device_room_id="OLD_ROOM",
            cluster_id="OLD_CLUSTER",
            web_server_address="http://old",
            is_playing="on",
            echo_mode_settings="on",
            night_mode_settings="on",
            timed_playback_settings="on"
        )
        session.add(state_file)
        await session.commit()

        with patch("main.configuration.configure_state_file.get_session", lambda: self.patched_session(session)):
            await init_state_file()

        result = await session.get(StateFile, 1)

        assert result.stateFile_id == 1
        assert result.webapp_assigned_device_id == "NEW_TEST_DEVICE"
        assert result.device_room_id == "NEW_ROOM"
        assert result.cluster_id == "NEW_CLUSTER"
        assert result.web_server_address == "http://newlocalhost"
        assert result.is_playing == "off"
        assert result.echo_mode_settings == "off"
        assert result.night_mode_settings == "off"
        assert result.timed_playback_settings == "off"