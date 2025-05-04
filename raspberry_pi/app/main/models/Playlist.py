from sqlalchemy import Column, Integer, String, Enum, Table, ForeignKey
from sqlalchemy.orm import relationship
from .Base import Base
import enum

class PlaylistVisibility(str, enum.Enum):
    PRIVATE = "PRIVATE"
    INTERN = "INTERN"
    PUBLIC = "PUBLIC"

playlist_songs = Table(
    "playlist_songs", Base.metadata,
    Column("playlist_id", Integer, ForeignKey("playlist.id")),
    Column("song_id", Integer, ForeignKey("song.song_id"))
)

class Playlist(Base):
    __tablename__ = "playlist"

    id = Column(Integer, primary_key=True)
    title = Column(String)
    visibility = Column(Enum(PlaylistVisibility))
    
    songs = relationship("Song", secondary=playlist_songs, back_populates="playlists")
