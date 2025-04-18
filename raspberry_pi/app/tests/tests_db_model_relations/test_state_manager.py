import pytest
from main.models import StateFile
from main.manager.state_manager import StateFileManager


@pytest.mark.asyncio
async def test_playback_settings(session):
    session.add(StateFile(
        stateFile_id=1,
        webapp_assigned_device_id="test_dev",
        device_room_id=0,
        cluster_id=0,
        web_server_address="http://localhost",
        is_playing=False,
        echo_mode_settings=False,
        echo_mode_start="T12:00:00",
        echo_mode_end="T13:00:00",
        timed_playback_settings=False,
        timed_playback_start="T14:00:00",
        timed_playback_end="T18:00:00"
    ))
    await session.commit()

    service = StateFileManager(session)

    await service.set("is_playing", True)
    await service.set("echo_mode_settings", True)
    await service.set("timed_playback_settings", True)

    assert await service.get("is_playing") == True
    assert await service.get("echo_mode_settings") == True
    assert await service.get("timed_playback_settings") == True
