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
