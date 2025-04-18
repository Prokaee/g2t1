from sqlalchemy.orm import relationship
from sqlalchemy import Column, Integer, String, Boolean
from .Base import Base

class Room(Base):
    __tablename__ = "room"

    room_id: int = Column(Integer, primary_key=True)
    name: str = Column(String)
    nightmode_state: bool = Column(Boolean)


    # 1-to-many: Room -> Sensory Stations
    sensory_stations = relationship("SensoryStation", back_populates="room")


    # 1-to-many: Room -> Speakers
    speakers = relationship("Speaker", back_populates="room")


    def __repr__(self):
        return f"<Room(id={self.room_id}, name='{self.name}', nightmode_state={self.nightmode_state})>"