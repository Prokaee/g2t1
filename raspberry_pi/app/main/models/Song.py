from sqlalchemy.orm import relationship
from sqlalchemy import Column, Integer, String, ForeignKey
from .Base import Base

class Song(Base):
    """
    Represents a single song that belongs to a playlist.

    Attributes:
        song_id (int): Primary key ID of the song.
        song_name (str): Display name of the song.
        song_data (str): Additional metadata or song information.
        song_path (str): Filesystem path or URL to the song file.
        playlist_id (int): Foreign key referencing the Playlist the song belongs to.
        playlist (Playlist): The SQLAlchemy relationship to the Playlist object.
        playlist_position (int): The position/order of the song within its playlist.
    """
    __tablename__ = "song"

    song_id = Column(Integer, primary_key=True)
    song_name = Column(String)
    artist = Column(String)
    seconds = Column(Integer)
    song_path = Column(String)
    playlist_id = Column(Integer, ForeignKey("playlist.playlist_id"))
    playlist = relationship("Playlist", back_populates="songs")
    playlist_position = Column(Integer)

    def __repr__(self):
        return f"<Song(id={self.song_id}, name='{self.song_name}', playlist_id={self.playlist_id})>"
