from sqlalchemy import Column, Integer, String, Boolean, ForeignKey, Time, Interval
from sqlalchemy.orm import relationship
from .Base import Base

class Room(Base):
    __tablename__ = "room"

    id = Column(Integer, primary_key=True)
    name = Column(String, unique=True)
    nightModeEnabled = Column(Boolean)
    nightModeisNighttime = Column(Boolean)
    startTime = Column(Time)
    endTime = Column(Time)

    ecoModeEnabled = Column(Boolean)
    ecoModeCooldown = Column(Integer) # in miliseconds
    timedPlaybackEnabled = Column(Boolean)
    timedPlaybackStart = Column(Time)

    isMuted = Column(Boolean)

    cluster_id = Column(Integer, ForeignKey("cluster.id"))
    cluster = relationship("Cluster", back_populates="rooms")

    speakers = relationship("Speaker", back_populates="room", cascade="all, delete-orphan")
    sensorStations = relationship("SensorStation", back_populates="room", cascade="all, delete-orphan")