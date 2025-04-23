import {Card} from "primereact/card";
import {useEffect, useState} from "react";
import {RoomControllerApi, RoomDTO} from "../generated-skeleton-api";
import {Button} from "primereact/button";
import room from "../views/Room";

const RoomManagementComponent = () => {

    const [rooms, setRooms] = useState<RoomDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);
    const [dialogVisible, setDialogVisible] = useState<boolean>(false);
    const [selectedRoom, setSelectedRoom] = useState<RoomDTO| null>(null);
    const [isNewRoom, setIsNewRoom] = useState<boolean>(false);

    /**
     * fetch all rooms on mount
     */
    useEffect(() => {
        const fetchRooms = async () =>{
            setLoading(true);
            try {
                const roomController = new RoomControllerApi();
                const roomData = await roomController.getAllRooms({withCredentials: true}).then(response => response.data);
                console.log(roomData);
                setRooms(roomData);
            } catch (error : any) {
                console.error("Error fetching rooms " + error);
            } finally {
                setLoading(false);
            }
        }

        fetchRooms();
    }, []);

    return (
        <Card title="Room Overview" className="m-4" style={{ height: 'auto'}}>
            {/* Button to create new room */}
            <Button
                icon="pi pi-plus"
                style={{ marginBottom: '10px' }}
                tooltip="Create New Room"
                onClick={() => {
                        setIsNewRoom(true);
                        setSelectedRoom(null);
                        setDialogVisible(true);
                    }
                }
            />

            {/* Loop over all rooms to display info as cards */}
            {rooms.map(room => (
                <div key={room.id} className="p-col-12 p-md-4 p-lg-3">
                    <Card
                        title={
                            <div className="p-d-flex p-ai-center">
                                <span className="p-mr-2">{room.name}  </span>
                            </div>
                        }
                        style={{ width: '100%', marginBottom: '2rem', height: 'auto' }}
                    >
                        {/* TODO: might need to change buttons */}
                        <Button
                            icon="pi pi-pencil"
                            className="p-button-secondary"
                            tooltip="Edit Building"
                            onClick={() => {
                                setSelectedRoom(room);
                                setIsNewRoom(false);
                                setDialogVisible(true);
                            }}
                        />
                    </Card>
                </div>
            ))}
        </Card>
    )
}

export default RoomManagementComponent;