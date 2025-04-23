from sqlalchemy.orm import relationship
from sqlalchemy import Column, Integer, String, Boolean, ForeignKey
from .Base import Base

class StateFile(Base):
    """
    Represents the current configuration and playback state of a Raspberry Pi device.

    Attributes:
        stateFile_id (int): Primary key, shuld be always set to 1.
        
        # Device-wide settings
        webapp_assigned_device_id (str): Unique ID assigned to the device by the web app.
        device_room_id (int): ID of the room this device is assigned to.
        web_server_address (str): Address of the backend server.
        web_server_port (int): Port of the backend server.

        # Cluster-wide settings
        cluster_id (int): ID of the cluster this device belongs to.
        cluster_play (bool): Indicates if the cluster is currently in play mode.

        # Eco mode configuration
        echo_mode_settings (bool): Whether eco mode is enabled.
        echo_mode_start (str): ISO 8601 start time of eco mode.
        echo_mode_end (str): ISO 8601 end time of eco mode.
        echo_mode_timeout (int): Timeout in seconds for staying in eco mode.

        # Timed playback configuration
        timed_playback_settings (bool): Whether timed playback is active.
        timed_playback_start (str): ISO 8601 start time for timed playback.
        timed_playback_end (str): ISO 8601 end time for timed playback.

        # Linked playlist and song IDs
        default_playlist_id (int): ID of the default playlist (1:1 relation).
        currently_running_playlist_id (int): ID of the currently running playlist (1:1 relation).
        currently_running_song_id (int): ID of the currently playing song (1:1 relation).

        # Relationships
        default_playlist (Playlist): The default playlist object.
        running_playlist (Playlist): The currently active playlist object.
        running_song (Song): The currently playing song object.
    """
    __tablename__ = "statefile"
    stateFile_id = Column(Integer, primary_key=True)
    webapp_assigned_device_id = Column(String)
    device_room_id = Column(Integer)
    web_server_address = Column(String)
    web_server_port = Column(Integer)
    cluster_id = Column(Integer)
    cluster_play = Column(Boolean)
    echo_mode_settings = Column(Boolean)
    echo_mode_start = Column(String)
    echo_mode_end = Column(String)
    echo_mode_timeout = Column(Integer)
    timed_playback_settings = Column(Boolean)
    timed_playback_start = Column(String)
    timed_playback_end = Column(String)
    default_playlist_id = Column(Integer, ForeignKey("playlist.playlist_id"), unique=True)
    currently_running_playlist_id = Column(Integer, ForeignKey("playlist.playlist_id"), unique=True)
    currently_running_song_id = Column(Integer, ForeignKey("song.song_id"), unique=True)
    default_playlist = relationship("Playlist", foreign_keys=[default_playlist_id], uselist=False)
    running_playlist = relationship("Playlist", foreign_keys=[currently_running_playlist_id], uselist=False)
    running_song = relationship("Song", foreign_keys=[currently_running_song_id], uselist=False)



    def __repr__(self):
        return f"<StateFile(device_id={self.device_id}, cluster_id='{self.cluster_id}')>"
