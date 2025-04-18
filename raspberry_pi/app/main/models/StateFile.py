from sqlalchemy.orm import declarative_base
from sqlalchemy import Column, Integer, String, Boolean
from .Base import Base

class StateFile(Base):
    __tablename__ = "statefile"

    stateFile_id = Column(Integer, primary_key=True)

    webapp_assigned_device_id = Column(String)
    device_room_id = Column(Integer)
    cluster_id = Column(Integer)
    web_server_address = Column(String)

    is_playing = Column(Boolean) 

    # Dates in ISO 8601 format
    echo_mode_settings = Column(Boolean)
    echo_mode_start = Column(String)
    echo_mode_end = Column(String)

    timed_playback_settings = Column(Boolean)
    timed_playback_start = Column(String)
    timed_playback_end = Column(String)



    def __repr__(self):
        return f"<StateFile(device_id={self.device_id}, cluster_id='{self.cluster_id}')>"