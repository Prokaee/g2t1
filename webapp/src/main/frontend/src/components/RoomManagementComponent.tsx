import {Card} from "primereact/card";
import {useEffect, useState} from "react";
import {
    BuildingControllerApi, ClusterControllerApi,
    RoomControllerApi,
    RoomDTO, SpeakerControllerApi,
    UserxControllerApi,
    UserxDTO
} from "../generated-skeleton-api";
import {Button} from "primereact/button";
import room from "../views/Room";
import RoomDialog from "./RoomDialog";

const RoomManagementComponent = () => {

    const [rooms, setRooms] = useState<RoomDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);
    const [dialogVisibility, setDialogVisibility] = useState<boolean>(false);
    const [selectedRoom, setSelectedRoom] = useState<RoomDTO| null>(null);
    const [isNewRoom, setIsNewRoom] = useState<boolean>(false);
    const [currentUser, setCurrentUser] = useState<UserxDTO | null>(null);

    /**
     * fetch all rooms on mount
     */
    // TODO: fetch all buildings, clusters, sensorstations and speakers user has access to
    useEffect(() => {
        const fetchCurrentUser = async () => {
            try {
                const userController = new UserxControllerApi();
                const currentUserData = await userController.getCurrentUser({withCredentials: true}).then(response => response.data);
                setCurrentUser(currentUserData);
            } catch (error : any) {
                console.error("Error fetching current user " + error);
            }
        }

        const fetchSpeakers = async () => {
            try {
                const speakerController = new SpeakerControllerApi();
                // TODO: fetch all speakers user has access to
            } catch (error : any) {
                console.error("Error fetching speakers " + error);
            }
        }

        const fetchSensorStations = async () => {
            try {
                // TODO: fetch all sensor stations user has access to
            } catch (error : any) {
                console.error("Error fetching sensor stations " + error);
            }
        }

        const fetchClusters = async () => {
            try {
                const clusterController = new ClusterControllerApi();
                // TODO: fetch all clusters user has access to
            } catch (error : any) {
                console.error("Error fetching clusters " + error);
            }
        }

        const fetchBuildings = async () => {
            try {
                const buildingController = new BuildingControllerApi();
                // TODO: fetch all buildings user has access to

            } catch (error : any) {
                console.error("Error fetching buildings " + error);
            }
        }

        const fetchRooms = async () =>{
            try {
                const roomController = new RoomControllerApi();
                const roomData = await roomController.getAllRooms({withCredentials: true}).then(response => response.data);
                console.log(roomData);
                setRooms(roomData);
            } catch (error : any) {
                console.error("Error fetching rooms " + error);
            }
        }

        setLoading(true);
        fetchCurrentUser();
        fetchRooms();
        fetchClusters();
        fetchBuildings();
        setLoading(false);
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
                        setDialogVisibility(true);
                    }
                }
            />

            <RoomDialog
                dialogVisibility={dialogVisibility}
                setDialogVisibility={setDialogVisibility}
                rooms={rooms}
                setRooms={setRooms}
                selectedRoom={selectedRoom}
                isNewRoom={isNewRoom}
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
                                setDialogVisibility(true);
                            }}
                        />
                    </Card>
                </div>
            ))}
        </Card>
    )
}

export default RoomManagementComponent;