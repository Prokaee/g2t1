from sqlalchemy.orm import relationship
from sqlalchemy import Column, Integer, String, ForeignKey
from .Base import Base

class SensoryStation(Base):
    __tablename__ = "sensory_station"

    sensory_station_id = Column(Integer, primary_key=True)

    room_id = Column(Integer, ForeignKey("room.room_id"))
    room = relationship("Room", back_populates="sensory_stations")


    def __repr__(self):
        return f"<SensoryStation(id={self.sensory_station_id}, room_id={self.room_id})>"