from sqlalchemy.orm import relationship
from sqlalchemy import Column, Integer, String, Boolean
from main.models.Base import Base

class Room(Base):

    """
    Represents a physical room containing devices.

    Attributes:
        room_id (int): Primary key.
        name (str): Name of the room.

        sensory_station (SensoryStation): 1:1 link to a sensory station.
        speakers (List[Speaker]): 1:n relationship to connected speakers.
    """

    __tablename__ = "room"

    room_id = Column(Integer, primary_key=True)
    name = Column(String, nullable=False)

    sensory_station = relationship("SensoryStation", back_populates="room", uselist=False)

    speakers = relationship("Speaker", back_populates="room")

    def __repr__(self):
        return (
            f"<Room(id={self.room_id}, name='{self.name}', "
            f"nightmode_state={self.nightmode_state})>"
        )
