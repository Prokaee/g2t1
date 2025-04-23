from sqlalchemy.orm import relationship
from sqlalchemy import Column, Integer, ForeignKey, Boolean, TIMESTAMP, String
from .Base import Base


class SensoryStation(Base):

    """
    Represents a hardware sensory station (e.g. Arduino) linked to a room.

    Attributes:
        sensory_station_id (int): Primary key.
        room_id (int): 1:1 foreign key to the associated room.
        room (Room): Relationship to the Room object.

        room_play (bool): Whether room-wide playback is active.
        nightmode_state (bool): Whether NightMode is currently active.
        nightmode_start_time (str): NightMode start time (as ISO 8601 string).
        nightmode_end_time (str): NightMode end time (as ISO 8601 string).

        last_update (TIMESTAMP): Last update time sent from the device.
    """

    __tablename__ = "sensory_station"

    # Room-wide play configuration from Arduino 
    room_play = Column(Boolean, default=False)

    # NightMode configuration from Arduino
    nightmode_state = Column(Boolean, default=False)
    nightmode_start_time = Column(String)
    nightmode_end_time = Column(String)

    sensory_station_id = Column(Integer, primary_key=True)
    last_update = Column(TIMESTAMP) # Depends How my beloved Aaron wants this Datatype, i just used Timestamp for now
    room_id = Column(Integer, ForeignKey("room.room_id"), unique=True)
    room = relationship("Room", back_populates="sensory_station")


    def __repr__(self):
        return f"<SensoryStation(id={self.sensory_station_id}, room_id={self.room_id})>"
