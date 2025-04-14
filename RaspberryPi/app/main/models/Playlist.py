from sqlalchemy.orm import relationship
from sqlalchemy import Column, Integer, String, Boolean
from .Base import Base

class Playlist(Base):
    __tablename__ = "playlist"

    playlist_id = Column(Integer, primary_key=True)
    is_favorite = Column(Boolean, default=False)
    playlist_name = Column(String)

    songs = relationship("Song", back_populates="playlist", cascade="all, delete")

    def __repr__(self):
        return f"<Playlist(id={self.playlist_id}, name='{self.playlist_name}')>"
