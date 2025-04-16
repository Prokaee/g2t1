from sqlalchemy.orm import declarative_base
from sqlalchemy import Column, Integer, String
from .Base import Base

class StateFile(Base):
    __tablename__ = "statefile"

    stateFile_id = Column(Integer, primary_key=True)

    webapp_assigned_device_id = Column(String)
    device_room_id = Column(Integer)
    cluster_id = Column(Integer)
    web_server_address = Column(String)

    is_playing = Column(String)  
    echo_mode_settings = Column(String)
    night_mode_settings = Column(String)
    timed_playback_settings = Column(String)

    def __repr__(self):
        return f"<StateFile(device_id={self.device_id}, cluster_id='{self.cluster_id}')>"