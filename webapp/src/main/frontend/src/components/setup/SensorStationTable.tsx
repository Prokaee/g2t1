import React, {useEffect, useRef, useState} from 'react';
import '../../styles/Setup.css'; // Assuming this style can be reused or adapted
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

    const findRoomName = (roomId?: number): string => {
        if (roomId === undefined || roomId === null) {
            return 'N/A';
        }
        const room = rooms.find(r => r.id === roomId);
        return room?.name ?? `Room ID: ${roomId}`;
    };

    const findRaspberryPiGeneratedId = (raspberryPiId?: number): string | number => {
        if (raspberryPiId === undefined || raspberryPiId === null) {
            return 'N/A';
        }
        const pi = raspberryPis.find(p => p.id === raspberryPiId);
        // Display generatedId if available, otherwise the database ID
        return pi?.generatedId !== undefined ? pi.generatedId : (pi?.id !== undefined ? `DB ID: ${pi.id}` : 'N/A');
    };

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
                    {node: 'Actions', hideWhenSmall: null, disableFilter: true},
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
                        className="custom-button"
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