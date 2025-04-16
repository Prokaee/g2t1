from sqlalchemy.orm import relationship
from sqlalchemy import Column, Integer, String, ForeignKey
from .Base import Base

class Speaker(Base):
    __tablename__ = "speaker"

    speaker_id = Column(Integer, primary_key=True)
    room_id = Column(Integer, ForeignKey("room.room_id"))
    room = relationship("Room", back_populates="speakers")

    def __repr__(self):
        return f"<Speaker(id={self.speaker_id}, room_id={self.room_id})>"