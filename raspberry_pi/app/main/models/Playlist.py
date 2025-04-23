from sqlalchemy.orm import relationship
from sqlalchemy import Column, Integer, String, Boolean
from .Base import Base

class Playlist(Base):
    """
    Represents a music playlist.

    Attributes:
        playlist_id (int): Primary key.
        is_favorite (bool): Marks the playlist as a favorite.
        playlist_name (str): Name of the playlist.
        songs (List[Song]): List of songs in this playlist.
    """

    __tablename__ = "playlist"

    playlist_id = Column(Integer, primary_key=True)
    is_favorite = Column(Boolean, default=False)
    playlist_name = Column(String)

    songs = relationship("Song", back_populates="playlist", cascade="all, delete")

    def __repr__(self):
        return f"<Playlist(id={self.playlist_id}, name='{self.playlist_name}')>"