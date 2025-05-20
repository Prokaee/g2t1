import {Card} from "primereact/card";
import {useEffect, useState} from "react";
import {
    BuildingControllerApi, BuildingDTO, ClusterControllerApi, ClusterDTO,
    RoomControllerApi,
    RoomDTO, SpeakerControllerApi,
    UserxControllerApi,
    UserxDTO
} from "../../generated-skeleton-api";
import {Button} from "primereact/button";
import '../../styles/Room.css';
import RoomDialog from "./RoomDialog";
import DataTable from "../widgets/DataTable";
import GroovyButton from "../widgets/GroovyButton";
import {useUser} from "../../Contexts/AuthenticatedUserContext";
import "../../styles/Button.css"

const RoomTable = () => {

    const [rooms, setRooms] = useState<RoomDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);
    const [dialogVisibility, setDialogVisibility] = useState<boolean>(false);
    const [selectedRoom, setSelectedRoom] = useState<RoomDTO| null>(null);
    const [isNewRoom, setIsNewRoom] = useState<boolean>(false);
    const [buildings, setBuidlings] = useState<BuildingDTO[]>([]);
    const [clusters, setClusters] = useState<ClusterDTO[]>([]);

    // Get the current user from the context
    const { getCurrentUser } = useUser();
    const user = getCurrentUser();


    /**
     * fetch all rooms, buildings and cluster user has acces to on mount
     */
    useEffect(() => {
        const fetchAllData = async () => {
            try {
                setLoading(true);
                const roomController = new RoomControllerApi();
                const buildingController = new BuildingControllerApi();
                const clusterController = new ClusterControllerApi();

                const roomData = await roomController.getVisibleRooms({withCredentials: true}).then((response) => response.data);

                const buildingData = await buildingController.getVisibleBuildings({withCredentials: true}).then((response) => response.data);

                if (user.roles?.some(role => role === "SYSTEM_ADMIN")) {  // SYSTEM_ADMIN gets al clusters
                    const clusterData = await clusterController.getAllClusters({withCredentials: true}).then(response => response.data);
                    setClusters(clusterData);
                } else {
                    const clusterData = await clusterController.getClustersByUser({id: user.id!}, {withCredentials: true}).then((response) => response.data);
                    setClusters(clusterData);
                }


                // set local state
                setRooms(roomData);
                setBuidlings(buildingData);
            } catch (error : any) {
                console.error("Error fetching rooms, clusters and buildings" + error);
            } finally {
                setLoading(false);
            }
        }

        fetchAllData();
    }, []);

    /**
     * Helper function to find the name of a building based on its ID.
     *
     * @param buildingId - The ID of the building to look up.
     * @returns The name of the building if found, or an empty string otherwise.
     */
    const findBuildingName = (buildingId?: number): string => {
        if (!buildingId) return '';
        const building = buildings.find(b => b.id === buildingId);
        return building ? building.name ?? '' : '';
    };

    /**
     * Helper function to find the name of a cluster based on its ID.
     *
     * @param clusterId - The ID of the cluster to look up.
     * @returns The name of the cluster if found, or an empty string otherwise.
     */
    const findClusterName = (clusterId?: number): string => {
        if (!clusterId) return '';
        const cluster = clusters.find(c => c.id === clusterId);
        return cluster ? cluster.name ?? '' : '';
    };


    return (
        <div className="room-table-wrapper">
            <DataTable
                header={[
                    { node: 'Room Name', hideWhenSmall: null, sortable: true},
                    { node: 'Cluster', hideWhenSmall: 800,  sortable: true},
                    { node: 'Building', hideWhenSmall: 800,  sortable: true},
                    { node: 'Action', hideWhenSmall: null, disableFilter: true, grow: 0.5},
                ]}
                data={rooms.map((room) => [
                    room.name,
                    findClusterName(room.cluster),
                    findBuildingName(room.building),
                    <Button
                        key={`edit-${room.id}`}
                        icon="pi pi-pencil"
                        onClick={() => {
                            setSelectedRoom(room);
                            setIsNewRoom(false);
                            setDialogVisibility(true);
                        }}
                        className="custom-button"
                        tooltip="Edit room"
                    />

                ])}
                topLeft={
                    <GroovyButton
                        inner="+"
                        onClick={() => {
                            setIsNewRoom(true);
                            setSelectedRoom(null);
                            setDialogVisibility(true);
                        }}
                        style={{height: '25px'}}
                    />
                }
                filterable={true}
            />

            <RoomDialog
                dialogVisibility={dialogVisibility}
                setDialogVisibility={setDialogVisibility}
                rooms={rooms}
                setRooms={setRooms}
                selectedRoom={selectedRoom}
                setSelectedRoom={setSelectedRoom}
                isNewRoom={isNewRoom}
                clusters={clusters}
                buildings={buildings}
            />

        </div>
    )
}

export default RoomTable;