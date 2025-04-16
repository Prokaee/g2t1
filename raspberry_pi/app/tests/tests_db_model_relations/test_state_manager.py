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
        is_playing="off",
        echo_mode_settings="off",
        night_mode_settings="off",
        timed_playback_settings="off"
    ))
    await session.commit()

    service = StateFileManager(session)

    await service.set("is_playing", "playing")
    await service.set("echo_mode_settings", "on")
    await service.set("timed_playback_settings", "on")
    await service.set("night_mode_settings", "on")

    assert await service.get("is_playing") == "playing"
    assert await service.get("echo_mode_settings") == "on"
    assert await service.get("timed_playback_settings") == "on"
    assert await service.get("night_mode_settings") == "on"
