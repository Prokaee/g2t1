from sqlalchemy import Column, Integer, String, ForeignKey
from sqlalchemy.orm import relationship
from .Base import Base

class Cluster(Base):
    __tablename__ = "cluster"

    id = Column(Integer, primary_key=True)
    name = Column(String)

    playlist1_id = Column(Integer, ForeignKey("playlist.id"))
    playlist2_id = Column(Integer, ForeignKey("playlist.id"))
    playlist1 = relationship("Playlist", foreign_keys=[playlist1_id])
    playlist2 = relationship("Playlist", foreign_keys=[playlist2_id])

    
    rooms = relationship("Room", back_populates="cluster")
