import React, {useEffect, useRef, useState} from 'react';
import '../../styles/Setup.css';
import DataTable from "../widgets/DataTable";
import {
    SensorStationControllerApi,
    SensorStationDTO,
    RoomControllerApi,
    RoomDTO,
    RaspberryPiControllerApi,
    RaspberryPiDTO,
    ClusterControllerApi,
    ClusterDTO
} from "../../generated-skeleton-api";
import {useUser} from "../../Contexts/AuthenticatedUserContext";
import {Menu} from "primereact/menu";
import {Button} from "primereact/button";
import NewSensorStationDialog from "./NewSensorStationDialog";
import EditSensorStationDialog from "./EditSensorStationDIalog";

interface SensorStationTableProps {
    swapTable: () => void;
}

const SensorStationTable = ({swapTable}: SensorStationTableProps) => {
    const {getCurrentUser} = useUser();
    const user = getCurrentUser();
    const currentUserId = user?.id;

    const menuRef = useRef<Menu>(null);
    const [newSensorStationDialogVisibility, setNewSensorStationDialogVisibility] = useState<boolean>(false);

    const [currentSensorStationToEdit, setCurrentSensorStationToEdit] = useState<SensorStationDTO | null>(null);
    const [editSensorStationDialogVisibility, setEditSensorStationDialogVisibility] = useState<boolean>(false);

    const [sensorStations, setSensorStations] = useState<SensorStationDTO[]>([]);
    const [rooms, setRooms] = useState<RoomDTO[]>([]);
    const [raspberryPis, setRaspberryPis] = useState<RaspberryPiDTO[]>([]);
    const [clusters, setClusters] = useState<ClusterDTO[]>([]);

    const sensorStationApi = new SensorStationControllerApi();
    const roomApi = new RoomControllerApi();
    const raspberryPiApi = new RaspberryPiControllerApi();
    const clusterApi = new ClusterControllerApi();

    /**
     * Fetches all required data (sensor stations, rooms, Raspberry Pis, and clusters).
     * If the user ID is not present, sets state to empty and logs a warning.
     */
    const fetchAllData = async () => {
        if (!currentUserId) {
            console.warn("SensorStationTable: User ID not available. Data fetch skipped.");
            setSensorStations([]);
            setRooms([]);
            setRaspberryPis([]);
            setClusters([]);
            return;
        }
        try {
            // Fetch all visible sensor stations
            const ssResponse = await sensorStationApi.getVisibleSensorStations1(
                {withCredentials: true}
            );
            setSensorStations(ssResponse.data || []);

            // Fetch all visible rooms for mapping names
            const roomResponse = await roomApi.getVisibleRooms(
                {withCredentials: true}
            );
            setRooms(roomResponse.data || []);

            // Fetch all visible Raspberry Pis for mapping generated IDs
            const piResponse = await raspberryPiApi.getVisibleSensorStations2(
                {withCredentials: true}
            );
            setRaspberryPis(piResponse.data || []);

            // Fetch all visible clusters for mapping
            const clusterResponse = await clusterApi.getAllClusters(
                {withCredentials: true}
            );
            setClusters(clusterResponse.data || []);

        } catch (error) {
            console.error("Error fetching data for SensorStationTable:", error);
            setSensorStations([]);
            setRooms([]);
            setRaspberryPis([]);
            setClusters([]);
        }
    };

    /**
     * useEffect hook to fetch all data on component mount or when user ID changes.
     */
    useEffect(() => {
        if (!currentUserId) {
            console.warn("SensorStationTable: User ID not available on mount. Data fetch skipped.");
            setSensorStations([]);
            setRooms([]);
            setRaspberryPis([]);
            setClusters([]);
            return;
        }
        fetchAllData().then();
    }, [currentUserId]);

    /**
     * Finds and returns the name of a room based on its ID.
     * @param roomId - ID of the room.
     * @returns Room name or fallback label.
     */
    const findRoomName = (roomId?: number): string => {
        if (roomId === undefined || roomId === null) {
            return 'N/A';
        }
        const room = rooms.find(r => r.id === roomId);
        return room?.name ?? `Room ID: ${roomId}`;
    };

    /**
     * Finds and returns the generated ID of a Raspberry Pi based on its database ID.
     * @param raspberryPiId - Database ID of the Raspberry Pi.
     * @returns Generated ID or fallback label.
     */
    const findRaspberryPiGeneratedId = (raspberryPiId?: number): string | number => {
        if (raspberryPiId === undefined || raspberryPiId === null) {
            return 'N/A';
        }
        const pi = raspberryPis.find(p => p.id === raspberryPiId);
        // Display generatedId if available, otherwise the database ID
        return pi?.generatedId !== undefined ? pi.generatedId : (pi?.id !== undefined ? `DB ID: ${pi.id}` : 'N/A');
    };

    /**
     * Menu items for the overflow menu.
     */
    const menu_items = [
        {
            label: 'View Raspberry Pis',
            icon: 'pi pi-desktop',
            command: () => {
                swapTable();
            }
        },
        {
            label: 'New Sensor Station',
            icon: 'pi pi-plus',
            command: () => {
                setNewSensorStationDialogVisibility(true);
            }
        }
    ];

    return (
        <div className="sensor-station-table-wrapper">
            <NewSensorStationDialog
                dialogVisibility={newSensorStationDialogVisibility}
                onHide={() => {
                    fetchAllData().then(_ => {});
                    setNewSensorStationDialogVisibility(false);
                }}
                availableRooms={rooms}
                availableRaspberryPis={raspberryPis}
                availableClusters={clusters}
            />
            <EditSensorStationDialog
                availableClusters={clusters}
                availableRooms={rooms}
                availableRaspberryPis={raspberryPis}
                dialogVisibility={editSensorStationDialogVisibility}
                onHide={() => {
                    fetchAllData().then(_ => {});
                    setEditSensorStationDialogVisibility(false);
                    setCurrentSensorStationToEdit(null);
                }}
                sensorStationToEdit={currentSensorStationToEdit}
            />

            <DataTable
                header={[
                    {node: "Sensor Station Id", hideWhenSmall: null, sortable: true},
                    {node: "Room", hideWhenSmall: null, sortable: true},
                    {node: "Managing Raspberry Pi (Id)", hideWhenSmall: null, sortable: true},
                    {node: 'Actions', hideWhenSmall: null, disableFilter: true, center_items: true},
                ]}
                data={sensorStations.map((ss : SensorStationDTO) => [
                    ss.generatedId,
                    '' + ss.room + ' - ' + findRoomName(ss.room),
                    findRaspberryPiGeneratedId(ss.raspberryPi),
                    <Button
                        key={`edit${ss.id}`}
                        icon="pi pi-pencil"
                        onClick={() => {
                            setCurrentSensorStationToEdit(ss);
                            setEditSensorStationDialogVisibility(true);
                        }}
                        className="list-button"
                        tooltip="Edit Sensor Station"
                    />
                ])}
                filterable={true}
                topLeft={<>
                    <Menu model={menu_items} popup ref={menuRef}/>
                    <Button
                        icon="pi pi-ellipsis-v"
                        className="custom-button"
                        onClick={(event) => menuRef.current?.toggle(event)}
                        style={{
                            backgroundColor: 'white',
                            borderColor: '#ddd',
                            color: '#333',
                            padding: '8px',
                            width: '40px',
                            height: '40px',
                            borderRadius: '4px',
                        }}
                    />
                </>}
            />
        </div>
    );
};

export default SensorStationTable;