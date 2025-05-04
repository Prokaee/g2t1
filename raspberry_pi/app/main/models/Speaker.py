from sqlalchemy import Column, Integer, ForeignKey
from sqlalchemy.orm import relationship
from .Base import Base

class Speaker(Base):
    __tablename__ = "speaker"

    id = Column(Integer, primary_key=True)

    room_id = Column(Integer, ForeignKey("room.id"))
    room = relationship("Room", back_populates="speakers")

    sensorStation_id = Column(Integer, ForeignKey("sensor_station.id"))
    sensorStation = relationship("SensorStation", back_populates="speakers")