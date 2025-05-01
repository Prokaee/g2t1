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
import {InputSwitch} from "primereact/inputswitch";
import {InputMask} from "primereact/inputmask";
import {Dropdown} from "primereact/dropdown";
import building from "../../views/Building";
import Room from "../../views/Room";
import {Toast} from "primereact/toast";
import {DataTable} from "primereact/datatable";
import {Column} from "primereact/column";

/**
 * Props passed to RoomDialog
 */
interface RoomDialogProps {
    dialogVisibility: boolean;
    setDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    rooms: RoomDTO[];
    setRooms: React.Dispatch<React.SetStateAction<RoomDTO[]>>;
    selectedRoom: RoomDTO | null;
    isNewRoom: boolean;
    clusters: ClusterDTO[];
    buildings: BuildingDTO[];
}

const RoomDialog: React.FC<RoomDialogProps> = ({
    dialogVisibility, setDialogVisibility, rooms, setRooms, selectedRoom, isNewRoom, clusters, buildings }) => {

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
    const handleDelete = async () => {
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
                toastRef.current.show({
                    severity: 'error',
                    summary: 'Room Deletion Failed',
                    detail: 'There was an error while deleting the room.',
                    life: 3000
                });
            }

        }

        setDialogVisibility(false);
    }

    // TODO: finish saving logic for creating and updating room
    /** Handles room creation or update */
    const handleSave = async () => {
        const roomController = new RoomControllerApi();

        /** Create new room */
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
                    toastRef.current.show({
                        severity: 'error',
                        summary: 'Room Creation Failed',
                        detail: 'There was an error while creating the room.',
                        life: 3000
                    });
                }

            }
        } else {
            /** Update existing room */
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
                    toastRef.current.show({
                        severity: 'error',
                        summary: 'Room Update Failed',
                        detail: 'There was an error while updating the room.',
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
                <Button label="Delete" icon="pi pi-trash" className="p-button-danger" onClick={handleDelete} />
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
                                <Column field="id" header="ID" />
                            </DataTable>
                        </div>

                        <hr />
                        <h3>Active Settings</h3>
                        <p>Note: The settings can be changed in the cluster or network menu</p>
                        {/* TODO: figure out how to handle speakers, sensorStations, ecoModeCooldown, timedPlaybackEnabled, timePlaybackStart and restyle */}
                        {/* Night Mode Switch */}
                        <div className="flex items-center gap-2 mb-4">
                            <h4 style={{marginBottom: "5pt"}}>Night Mode Settings</h4>
                            <label
                                htmlFor="nightMode"
                                className="text-sm font-medium text-gray-800"
                            >
                                Night Mode
                            </label>
                            <InputSwitch
                                id="nightMode"
                                checked={nightMode}
                                onChange={(e) => setNightMode(e.value)}
                                className="!mt-0"
                                disabled={true}
                            />
                        </div>

                        {/* Show Times only if Night Mode is active */}
                        {nightMode && (
                            <div className="flex flex-col gap-4" style={{marginTop: "5pt"}}>
                                <div className="flex flex-col gap-2">
                                    <label htmlFor="startTime" className="font-semibold" style={{ marginRight: "10px" }}>
                                        Start Time
                                    </label>
                                    <InputMask
                                        id="startTime"
                                        mask="99:99"
                                        placeholder="HH:MM"
                                        value={startTime}
                                        onChange={(e) => setStartTime(e.target.value || "")}
                                        slotChar="__"
                                        className="w-full"
                                        disabled={true}
                                    />
                                </div>

                                <div className="flex flex-col gap-2" style={{ marginTop: "5pt", marginBottom: "10pt"}}>
                                    <label htmlFor="endTime" className="font-semibold" style={{ marginRight: "10px" }}>
                                        End Time
                                    </label>
                                    <InputMask
                                        id="endTime"
                                        mask="99:99"
                                        placeholder="HH:MM"
                                        value={endTime}
                                        onChange={(e) => setEndTime(e.target.value || "")}
                                        slotChar="__"
                                        className="w-full"
                                        disabled={true}
                                    />
                                </div>
                            </div>
                        )}

                        {/* Eco Mode Switch */}
                        <div className="flex items-center gap-3">
                            <h4 style={{marginBottom: "5pt"}}>Eco Mode Settings</h4>
                            <label htmlFor="ecoMode" className="font-semibold" style={{ marginRight: "10px" }}>
                                Eco Mode
                            </label>
                            <InputSwitch id="ecoMode" disabled={true} checked={ecoModeEnabled} onChange={(e) => setEcoModeEnabled(e.value)} />
                        </div>

                        {/* Timed Playback Switch */}
                        <div className="flex items-center gap-3">
                            <h4 style={{marginBottom: "5pt"}}>Timed Playback Settings</h4>
                            <label htmlFor="timedPlayback" className="font-semibold" style={{ marginRight: "10px" }}>
                                Timed Playback
                            </label>
                            <InputSwitch id="timedPlayback" disabled={true} checked={timedPlaybackEnabled} onChange={(e) => setTimedPlaybackEnabled(e.value)} />
                        </div>

                        {/* Show Time only if Timed Playback is active */}
                        {timedPlaybackEnabled && (
                            <div className="flex flex-col gap-4">
                                <div className="flex flex-col gap-2">
                                    <label htmlFor="startTime" className="font-semibold" style={{ marginRight: "10px" }}>
                                        Start Time
                                    </label>
                                    <InputMask
                                        id="startTime"
                                        mask="99:99"
                                        placeholder="HH:MM"
                                        value={timedPlaybackStart}
                                        onChange={(e) => setTimedPlaybackStart(e.target.value || "")}
                                        slotChar="__"
                                        className="w-full"
                                        disabled={true}
                                    />
                                </div>
                            </div>
                        )}
                    </>
                )}
            </Dialog>

            <Toast ref={toastRef} />
        </>
    )
}

export default RoomDialog;