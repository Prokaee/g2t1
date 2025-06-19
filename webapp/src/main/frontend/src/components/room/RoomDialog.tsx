import React, {useEffect, useRef, useState} from "react";
import {
    BuildingDTO,
    ClusterDTO,
    RoomControllerApi,
    RoomCreateDTO,
    RoomDTO, SensorStationControllerApi, SensorStationDTO, SpeakerControllerApi,
    SpeakerDTO
} from "../../generated-skeleton-api";
import {Dialog} from "primereact/dialog";
import {Button} from "primereact/button";
import {InputText} from "primereact/inputtext";
import {Dropdown} from "primereact/dropdown";
import {Toast} from "primereact/toast";
import {DataTable} from "primereact/datatable";
import {Column} from "primereact/column";
import ModeSettings from "../ModeSettings";

/**
 * Props passed to RoomDialog
 */
interface RoomDialogProps {
    dialogVisibility: boolean;
    setDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    rooms: RoomDTO[];
    setRooms: React.Dispatch<React.SetStateAction<RoomDTO[]>>;
    selectedRoom: RoomDTO | null;
    setSelectedRoom: React.Dispatch<React.SetStateAction<RoomDTO | null>>;
    isNewRoom: boolean;
    clusters: ClusterDTO[];
    buildings: BuildingDTO[];
}

const RoomDialog: React.FC<RoomDialogProps> = ({
                                                   dialogVisibility, setDialogVisibility, rooms, setRooms, selectedRoom, setSelectedRoom, isNewRoom, clusters, buildings }) => {

    const toastRef = useRef<Toast>(null);

    const [name, setName] = useState<string>("");
    const [reSync, setReSync] = useState<boolean>(false);
    const [nightMode, setNightMode] = useState<boolean>(false);
    const [startTime, setStartTime] = useState<string>("");
    const [endTime, setEndTime] = useState<string>("");
    const [selectedBuilding, setSelectedBuilding] = useState<BuildingDTO | null>(null);
    const [selectedCluster, setSelectedCluster] = useState<ClusterDTO | null>(null);
    const [ecoModeEnabled, setEcoModeEnabled] = useState<boolean>(false);
    const [timedPlaybackEnabled, setTimedPlaybackEnabled] = useState<boolean>(false);
    const [timedPlaybackStart, setTimedPlaybackStart] = useState<string>("");
    const [loading, setLoading] = useState<boolean>(false);
    const [speakers, setSpeakers] = useState<SpeakerDTO[]>([]);
    const [sensorStations, setSensorStations] = useState<SensorStationDTO[]>([]);
    const [durationString, setDurationString] = useState<string>("");
    const [deleteConfirmationVisible, setDeleteConfirmationVisible] = useState<boolean>(false);


    /**
     * Syncs night mode state from backend for the selected room on mount.
     */
    useEffect(() => {
        const fetchNightMode = async () => {
            if (!selectedRoom) return;
            if (!selectedRoom.id) return;

            try {
                const roomController = new RoomControllerApi();

                const nightModeEnabledData = await roomController.getNightMode({ id: selectedRoom.id}, {withCredentials:true}).then(response => response.data);

                console.log("test", nightModeEnabledData)
                setSelectedRoom(prev => ({
                    ...prev,
                    nightModeEnabled: nightModeEnabledData.isNightModeActive
                }));
            } catch (error : any) {
                console.error("Error fetching nightMode Data from Raspberries", error);

                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'warn',
                        summary: 'Setting Sync Failed',
                        detail: `NightMode Settings could not be fetched.`,
                        life: 3000
                    });
                }
            }
        }

        fetchNightMode();
    }, [dialogVisibility]);


    /**
     * Sync values of room based on selected room or if it's a new room
     */
    useEffect(() => {
        if (isNewRoom) {
            setName("");
            setNightMode(false);
            setStartTime("");
            setEndTime("");
            setSelectedBuilding(null);
            setSelectedCluster(null);
            setEcoModeEnabled(false);
            setTimedPlaybackEnabled(false);
            setTimedPlaybackStart("");
            setDurationString("");
        } else if (selectedRoom) {
            console.log("Selected Room", selectedRoom);
            setName(selectedRoom.name || "");
            setNightMode(selectedRoom.nightModeEnabled ?? false);

            setStartTime(selectedRoom.startTime ? selectedRoom.startTime.toString().slice(0, 5) : "");
            setEndTime(selectedRoom.endTime ? selectedRoom.endTime.toString().slice(0, 5) : "");
            setSelectedBuilding(buildings.find(b => b.id === selectedRoom.building) ?? null);
            setSelectedCluster(clusters.find(c => c.id === selectedRoom.cluster) ?? null);
            setEcoModeEnabled(selectedRoom.ecoModeEnabled ?? false);
            setTimedPlaybackEnabled(selectedRoom.timedPlaybackEnabled ?? false);
            setTimedPlaybackStart(selectedRoom.timedPlaybackStart ? selectedRoom.timedPlaybackStart.toString().slice(0, 5) : "");
            setDurationString(selectedRoom.ecoModeCooldown ? selectedRoom.ecoModeCooldown.toString() : "");
        }

        console.log("Selected Room", selectedRoom);
    }, [selectedRoom, reSync]);

    useEffect(() => {
        const fetchSpeakersAndSensorStations = async () => {
            if (!selectedRoom?.id) return;
            setLoading(true);
            try {
                const speakerController = new SpeakerControllerApi();
                const sensorStationController = new SensorStationControllerApi();
                // fetch speaker data
                const speakerData = await speakerController.getSpeakerByRoom({id: selectedRoom.id!}, {withCredentials: true}).then(response => response.data);
                // fetch sensorStation data
                const sensorStationData = await sensorStationController.getSensorStationByRoom({id: selectedRoom.id!}, {withCredentials: true}).then(response => response.data);

                setSpeakers(speakerData);
                setSensorStations(sensorStationData);
            } catch (error :any ) {
                console.error("Error fetching speakers and sensor stations " + error);
            } finally {
                setLoading(false);
            }
        }
        fetchSpeakersAndSensorStations();
    }, [selectedRoom]);


    /** Handles dialog cancellation */
    const handleCancel = () => {
        setDialogVisibility(false);
        setReSync(!reSync);
        console.log("Cancel");
    }

    /**
     * Handles room deletion
     */
    const confirmDelete = async () => {
        console.log("Delete", selectedRoom);
        if (!selectedRoom?.id) return;

        try {
            const roomController = new RoomControllerApi();
            const roomName = selectedRoom.name;
            await roomController.deleteRoom({id: selectedRoom.id});

            // update state
            setRooms(rooms.filter(room => room.id !== selectedRoom.id));

            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'info',
                    summary: 'Room Deleted',
                    detail: `Room "${roomName}" has been deleted successfully.`,
                    life: 3000
                });
            }

        } catch (error : any) {
            console.error("Error deleting room " + error);

            if (toastRef.current) {
                // eslint-disable-next-line @typescript-eslint/no-var-requires
                const { getDetailedErrorMessage } = require("../../utilities/errorHelpers");
                toastRef.current.show({
                    severity: 'error',
                    summary: 'Room Deletion Failed',
                    detail: getDetailedErrorMessage(error, "Room Deletion Failed"),
                    life: 3000
                });
            }

        }
        setDeleteConfirmationVisible(false);
        setDialogVisibility(false);
    }

    /** Handles room creation or update */
    const handleSave = async () => {
        const roomController = new RoomControllerApi();

        // Create new room
        if (isNewRoom) {
            const newRoomDTO : RoomCreateDTO = {
                name: name,
                building: selectedBuilding ? selectedBuilding.id : undefined,
                cluster: selectedCluster ? selectedCluster.id : undefined,
            };
            try {
                console.log("Create", newRoomDTO);
                const newRoom = await roomController.createRoom({roomCreateDTO: newRoomDTO},
                    {
                        headers: { "Content-Type": "application/json" },
                        withCredentials: true

                    })
                    .then(response => response.data);

                // update state
                setRooms([...rooms, newRoom]);

                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'success',
                        summary: 'Room Created',
                        detail: `Room "${newRoom.name}" has been created successfully.`,
                        life: 3000
                    });
                }

            } catch (error : any) {
                console.error("Error creating room " + error);

                if (toastRef.current) {
                    // eslint-disable-next-line @typescript-eslint/no-var-requires
                    const { getDetailedErrorMessage } = require("../../utilities/errorHelpers");
                    toastRef.current.show({
                        severity: 'error',
                        summary: 'Room Creation Failed',
                        detail: getDetailedErrorMessage(error, "Room Creation Failed"),
                        life: 3000
                    });
                }

            }
        } else {
            // Update existing room
            if (!selectedRoom?.id) return;

            try {
                const updatedRoom: RoomDTO = {
                    ...selectedRoom,
                    name: name,
                    cluster: selectedCluster ? selectedCluster.id : undefined,
                    building: selectedBuilding ? selectedBuilding.id : undefined,
                };

                console.log("Update", updatedRoom);
                await roomController.updateRoom({id: selectedRoom.id, roomDTO: updatedRoom},
                    {
                        headers: { "Content-Type": "application/json" },
                        withCredentials: true
                    })
                    .then(response => response.data);

                // update state
                setRooms(rooms.map(room => room.id === selectedRoom.id ? updatedRoom : room));

                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'success',
                        summary: 'Room Updated',
                        detail: `Room "${updatedRoom.name}" has been updated successfully.`,
                        life: 3000
                    });
                }

            } catch (error : any) {
                console.error("Error updating room " + error);

                if (toastRef.current) {
                    // eslint-disable-next-line @typescript-eslint/no-var-requires
                    const { getDetailedErrorMessage } = require("../../utilities/errorHelpers");
                    toastRef.current.show({
                        severity: 'error',
                        summary: 'Room Update Failed',
                        detail: getDetailedErrorMessage(error, "Room Update Failed"),
                        life: 3000
                    });
                }

            }
        }

        setDialogVisibility(false);
    }


    /**
     * Footer buttons for the Dialog
     */
    const footer = (
        <div style={{ display: "flex", justifyContent: isNewRoom ? "flex-end" : "space-between", width: "100%" }}>
            <Button label="Cancel" icon="pi pi-times" className="p-button-text" onClick={handleCancel} />
            {!isNewRoom && (
                <Button label="Delete" icon="pi pi-trash" className="p-button-danger" onClick={() => setDeleteConfirmationVisible(true)} />
            )}
            <Button
                label={isNewRoom ? "Create" : "Save"}
                icon="pi pi-save"
                onClick={handleSave}
                disabled={!name}
                autoFocus
            />
        </div>
    );

    const deleteConfirmationFooter = (
        <>
            <Button label="No" icon="pi pi-times" className="p-button-text" onClick={() => setDeleteConfirmationVisible(false)} />
            <Button label="Yes" icon="pi pi-check" className="p-button-danger" onClick={confirmDelete} autoFocus />
        </>
    );


    return (
        <>
            <Dialog
                header={isNewRoom ? "Create New Room" : "Edit \"" + selectedRoom?.name + "\""}
                visible={dialogVisibility}
                style={{ width: "90%", maxWidth: "500px" }}
                footer={footer}
                onHide={handleCancel}
                modal
            >
                {/* Input field for building name */}
                <div className="p-field">
                    <h3>Room name</h3>
                    <InputText
                        id="roomName"
                        value={name}
                        placeholder="Room Name"
                        onChange={(e) => setName(e.target.value)}
                        autoFocus
                        style={{ width: "100%", marginBottom: "10px" }}
                    />
                </div>

                {/* Dropdown to select building */}
                <div className="p-field" style={{ marginTop: "10px" }}>
                    <h3>Selected Building</h3>
                    <Dropdown
                        id="building"
                        value={selectedBuilding}
                        options={buildings}
                        onChange={(e) => setSelectedBuilding(e.value)}
                        placeholder="Select a Building"
                        className="w-full"
                        optionLabel="name"
                        emptyMessage="Create a building first"
                    />
                </div>

                {/* Dropdown to select cluster */}
                <div className="p-field" style={{ marginTop: "10px" }}>
                    <h3>Selected Cluster</h3>
                    <Dropdown
                        id="cluster"
                        value={selectedCluster}
                        options={clusters}
                        onChange={(e) => setSelectedCluster(e.value)}
                        placeholder="Select a Cluster"
                        className="w-full"
                        optionLabel="name"
                        emptyMessage="Create a cluster first"
                    />
                </div>

                {!isNewRoom && (
                    <>
                        <hr />
                        {/* display connected devices in a table */}
                        <h3>Connected Devices</h3>
                        <div className="p-field" style={{ marginTop: "10px" }}>
                            <h4>Speakers in Room</h4>
                            <DataTable value={speakers} tableStyle={{ minWidth: '100%' }} size="small" loading={loading} emptyMessage="No Speakers in Room">
                                <Column field="id" header="ID" />
                            </DataTable>
                        </div>
                        <div className="p-field" style={{ marginTop: "10px" }}>
                            <h4>Sensor Stations in Room</h4>
                            <DataTable value={sensorStations} tableStyle={{ minWidth: '100%' }} size="small" loading={loading} emptyMessage="No sensor stations in Room">
                                <Column field="generatedId" header="ID" />
                            </DataTable>
                        </div>

                        <hr />
                        <h3>Active Settings</h3>
                        <p>Note: The settings can be changed in the cluster or network menu</p>

                        <ModeSettings
                            nightMode={nightMode}
                            setNightMode={setNightMode}
                            ecoModeEnabled={ecoModeEnabled}
                            setEcoModeEnabled={setEcoModeEnabled}
                            timedPlaybackEnabled={timedPlaybackEnabled}
                            setTimedPlaybackEnabled={setTimedPlaybackEnabled}
                            timedPlaybackStart={timedPlaybackStart}
                            setTimedPlaybackStart={setTimedPlaybackStart}
                            startTime={startTime}
                            setStartTime={setStartTime}
                            endTime={endTime}
                            setEndTime={setEndTime}
                            disabled={true}
                            input={false}
                            durationString={durationString}
                        />
                    </>
                )}
            </Dialog>

            <Dialog
                header="Confirm Deletion"
                visible={deleteConfirmationVisible}
                style={{ width: '350px' }}
                modal
                footer={deleteConfirmationFooter}
                onHide={() => setDeleteConfirmationVisible(false)}
            >
                <div className="confirmation-content" style={{ display: 'flex', alignItems: 'center' }}>
                    <i className="pi pi-exclamation-triangle p-mr-3" style={{ fontSize: '2rem', marginRight: '1rem' }} />
                    <span>Are you sure you want to delete the room "{selectedRoom?.name}"?</span>
                </div>
            </Dialog>

            <Toast ref={toastRef} />
        </>
    )
}

export default RoomDialog;