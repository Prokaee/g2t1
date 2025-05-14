from sqlalchemy import Column, Integer, String, Boolean, ForeignKey
from sqlalchemy.orm import relationship
from main.models.Base import Base

class StateFile(Base):
    __tablename__ = "statefile"

    id = Column(Integer, primary_key=True)
    webapp_assigned_device_id = Column(Integer)
    device_room_id = Column(Integer)
    web_server_address = Column(String)
    web_server_port = Column(Integer)


    cluster_id = Column(Integer, ForeignKey("cluster.id"))
    cluster = relationship("Cluster", backref="statefiles")

    sensor_stations = relationship("SensorStation", back_populates="raspberry_pi", cascade="all, delete-orphan")

    cluster_play = Column(Boolean)
    currently_running_playlist_id = Column(Integer, ForeignKey("playlist.id"), nullable=True)
    currently_running_song_id = Column(Integer, ForeignKey("song.song_id"), nullable=True)

    echomode_timeout = Column(Integer)

    running_playlist = relationship("Playlist", foreign_keys=[currently_running_playlist_id], uselist=False)
    running_song = relationship("Song", foreign_keys=[currently_running_song_id], uselist=False)