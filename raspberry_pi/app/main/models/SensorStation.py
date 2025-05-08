from sqlalchemy import Column, Integer, ForeignKey
from sqlalchemy.orm import relationship
from .Base import Base

class SensorStation(Base):
    __tablename__ = "sensor_station"

    id = Column(Integer, primary_key=True)
    generateId = Column(Integer, unique=True)

    room_id = Column(Integer, ForeignKey("room.id"))
    room = relationship("Room", back_populates="sensorStations")

    raspberry_pi_id = Column(Integer, ForeignKey("statefile.id"))
    raspberry_pi = relationship("StateFile", back_populates="sensor_stations")

    speakers = relationship("Speaker", back_populates="sensorStation")
