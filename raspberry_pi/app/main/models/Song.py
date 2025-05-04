from sqlalchemy import Column, Integer, String, ForeignKey
from sqlalchemy.orm import relationship
from .Base import Base

class Song(Base):
    __tablename__ = "song"

    song_id = Column(Integer, primary_key=True)
    song_name = Column(String)
    artist = Column(String)
    seconds = Column(Integer)
    song_path = Column(String)
    playlist_position = Column(Integer)

    playlist_id = Column(Integer, ForeignKey("playlist.id"))
    playlists = relationship("Playlist", secondary="playlist_songs", back_populates="songs")

    playlist_position = Column(Integer)

    def __repr__(self):
        return f"<Song(id={self.song_id}, name='{self.song_name}', playlist_id={self.playlist_id})>"
