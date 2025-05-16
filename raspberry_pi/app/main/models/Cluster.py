from sqlalchemy import Column, Integer, String, ForeignKey, Boolean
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

    is_playing=  Column(Boolean, default=False)

    current_song_id = Column(Integer, ForeignKey("song.song_id"))
    current_playlist_id = Column(Integer, ForeignKey("playlist.id"))

    current_song = relationship("Song", foreign_keys=[current_song_id])
    current_playlist = relationship("Playlist", foreign_keys=[current_playlist_id])

    rooms = relationship("Room", back_populates="cluster")
