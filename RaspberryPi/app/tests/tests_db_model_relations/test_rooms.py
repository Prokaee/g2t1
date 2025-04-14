import pytest
from main.models import Room, Speaker, SensoryStation
from sqlalchemy import select
from sqlalchemy.orm import selectinload

@pytest.mark.asyncio
class TestRoomModel:

    async def test_create_room(self, session):
        room = Room(name="Living Room", nightmode_state=True)
        session.add(room)
        await session.commit()

        result = await session.execute(select(Room))
        found = result.scalars().first()

        assert found.name == "Living Room"
        assert found.nightmode_state is True

    async def test_room_with_speakers_and_stations(self, session):
        room = Room(name="Bedroom", nightmode_state=False)
        session.add(room)
        await session.flush() 

        speaker1 = Speaker(room_id=room.room_id)
        speaker2 = Speaker(room_id=room.room_id)
        station1 = SensoryStation(room_id=room.room_id)

        session.add_all([speaker1, speaker2, station1])
        await session.commit()

        result = await session.execute(
            select(Room).options(
                selectinload(Room.speakers),
                selectinload(Room.sensory_stations),
            )
        )
        found = result.scalars().first()

        assert found.name == "Bedroom"
        assert len(found.speakers) == 2
        assert len(found.sensory_stations) == 1
        assert found.speakers[0].room_id == room.room_id
        assert found.speakers[1].room_id == room.room_id
        assert found.sensory_stations[0].room_id == room.room_id

    async def test_remove_speakers_and_stations(self, session):
        room = Room(name="Kitchen", nightmode_state=False)
        session.add(room)
        await session.flush()

        speaker1 = Speaker(room_id=room.room_id)
        speaker2 = Speaker(room_id=room.room_id)
        station1 = SensoryStation(room_id=room.room_id)

        session.add_all([speaker1, speaker2, station1])
        await session.commit()

        await session.delete(speaker1)
        await session.delete(station1)
        await session.commit()

        result = await session.execute(
            select(Room).options(
                selectinload(Room.speakers),
                selectinload(Room.sensory_stations),
            )
        )
        found = result.scalars().first()

        assert len(found.speakers) == 1
        assert len(found.sensory_stations) == 0
        assert found.speakers[0].room_id == room.room_id
        assert found.speakers[0].speaker_id == speaker2.speaker_id
