from sqlalchemy import Column, Integer, String, Boolean, ForeignKey, Time, Interval
from sqlalchemy.orm import relationship
from sqlalchemy.types import JSON
from .Base import Base

class Room(Base):
    __tablename__ = "room"

    id = Column(Integer, primary_key=True)
    name = Column(String, unique=True)
    nightModeEnabled = Column(Boolean)
    nightModeisNighttime = Column(Boolean, default=False)
    startTime = Column(Time)
    endTime = Column(Time)

    ecoModeEnabled = Column(Boolean)
    ecoModeCooldown = Column(Integer)
    timedPlaybackEnabled = Column(Boolean)
    timedPlaybackStart = Column(Time)

    isMuted = Column(Boolean, default=False)

    cluster_id = Column(Integer, ForeignKey("cluster.id"))
    cluster = relationship("Cluster", back_populates="rooms")

    sensorStationGeneratedId = Column(JSON, nullable=False, default=list)
    sensorStations = relationship("SensorStation", back_populates="room", cascade="all, delete-orphan")

    speakers = relationship("Speaker", back_populates="room", cascade="all, delete-orphan")