import React, {useEffect, useState} from "react";
import {
    BuildingDTO,
    ClusterDTO,
    RoomControllerApi,
    RoomCreateDTO,
    RoomDTO,
    SpeakerDTO
} from "../generated-skeleton-api";
import {Dialog} from "primereact/dialog";
import {Button} from "primereact/button";
import {InputText} from "primereact/inputtext";
import {InputSwitch} from "primereact/inputswitch";
import {InputMask} from "primereact/inputmask";
import {Dropdown} from "primereact/dropdown";
import building from "../views/Building";
import Room from "../views/Room";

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
}

const RoomDialog: React.FC<RoomDialogProps> = ({
    dialogVisibility, setDialogVisibility, rooms, setRooms, selectedRoom, isNewRoom }) => {

    const [name, setName] = useState<string>("");
    const [resetName, setResetName] = useState<boolean>(false);
    const [nightMode, setNightMode] = useState<boolean>(false);
    const [startTime, setStartTime] = useState<string>("");
    const [endTime, setEndTime] = useState<string>("");
    const [buildings, setBuildings] = useState<BuildingDTO[]>([])
    const [selectedBuilding, setSelectedBuilding] = useState<BuildingDTO | null>(null);
    const [clusters, setClusters] = useState<ClusterDTO[]>([]);
    const [selectedCluster, setSelectedCluster] = useState<ClusterDTO | null>(null);
    const [ecoModeEnabled, setEcoModeEnabled] = useState<boolean>(false);
    const [timedPlaybackEnabled, setTimedPlaybackEnabled] = useState<boolean>(false);
    const [timedPlaybackStart, setTimedPlaybackStart] = useState<string>("");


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
            setClusters([]);
            setSelectedCluster(null);
            setEcoModeEnabled(false);
            setTimedPlaybackEnabled(false);
            setTimedPlaybackStart("");
        } else if (selectedRoom) {
            setName(selectedRoom.name || "");
            setNightMode(selectedRoom.nightModeEnabled ?? false);
            setStartTime(
                selectedRoom.startTime && selectedRoom.startTime.hour !== undefined && selectedRoom.startTime.minute !== undefined
                    ? `${selectedRoom.startTime.hour.toString().padStart(2, '0')}:${selectedRoom.startTime.minute.toString().padStart(2, '0')}`
                    : ""
            );
            setEndTime(
                selectedRoom.endTime && selectedRoom.endTime.hour !== undefined && selectedRoom.endTime.minute !== undefined
                    ? `${selectedRoom.endTime.hour.toString().padStart(2, '0')}:${selectedRoom.endTime.minute.toString().padStart(2, '0')}`
                    : ""
            );
            setSelectedBuilding(buildings.find(b => b.id === selectedRoom.building) ?? null);
        }
    }, [selectedRoom, resetName]);


    /** Handles dialog cancellation */
    const handleCancel = () => {
        setDialogVisibility(false);
        setResetName(!resetName);
        console.log("Cancel");
    }

    /** Handles room deletion */
    const handleDelete = async () => {
        console.log("Delete", selectedRoom);
        if (!selectedRoom?.id) return;

        try {
            const roomController = new RoomControllerApi();
            await roomController.deleteRoom({id: selectedRoom.id});

            setRooms(rooms.filter(room => room.id !== selectedRoom.id));
        } catch (error : any) {
            console.error("Error deleting room " + error);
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

                setRooms([...rooms, newRoom]);
            } catch (error : any) {
                console.error("Error creating room " + error);
            }
        } else {
            /** Update existing room */
            if (!selectedRoom?.id) return;

            // TODO; figure out how to handle speakers, sensorStations, ecoModeCooldown, timedPlaybackEnabled, timePlaybackStart
            const updatedRoom : RoomDTO = {
                name: name,
                nightModeEnabled: nightMode,
                startTime: startTime ? {  // parse to LocalTime
                    hour: parseInt(startTime.split(':')[0]),
                    minute: parseInt(startTime.split(':')[1]),
                    second: 0,
                    nano: 0
                } : undefined,
                endTime: endTime ? {  // parse to LocalTime
                    hour: parseInt(endTime.split(':')[0]),
                    minute: parseInt(endTime.split(':')[1]),
                    second: 0,
                    nano: 0
                } : undefined,
                building: selectedBuilding ? selectedBuilding.id : undefined,
                cluster: selectedCluster ? selectedCluster.id : undefined,
                speakers: [],
                sensorStations: [],
            };

            try {
                console.log("Update", updatedRoom);
                await roomController.updateRoom({id: selectedRoom.id, roomDTO: updatedRoom},
                    {
                        headers: { "Content-Type": "application/json" },
                        withCredentials: true
                    })
                    .then(response => response.data);

                setRooms(rooms.map(room => room.id === selectedRoom.id ? updatedRoom : room));
            } catch (error : any) {
                console.error("Error updating room " + error);
            }
        }

        setDialogVisibility(false);
    }


    /** Footer buttons for the Dialog */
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
                    {/* TODO: figure out how to handle speakers, sensorStations, ecoModeCooldown, timedPlaybackEnabled, timePlaybackStart */}
                    {/* Night Mode Switch */}
                    <div className="flex items-center gap-3">
                        <label htmlFor="nightMode" className="font-semibold" style={{ marginRight: "10px" }}>
                            Night Mode
                        </label>
                        <InputSwitch id="nightMode" checked={nightMode} onChange={(e) => setNightMode(e.value)} />
                    </div>

                    {/* Show Times only if Night Mode is active */}
                    {nightMode && (
                        <div className="flex flex-col gap-4">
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
                                />
                            </div>

                            <div className="flex flex-col gap-2">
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
                                />
                            </div>
                        </div>
                    )}

                    {/* Eco Mode Switch */}
                    <div className="flex items-center gap-3">
                        <label htmlFor="ecoMode" className="font-semibold" style={{ marginRight: "10px" }}>
                            Eco Mode
                        </label>
                        <InputSwitch id="ecoMode" checked={ecoModeEnabled} onChange={(e) => setEcoModeEnabled(e.value)} />
                    </div>

                    {/* Timed Playback Switch */}
                    <div className="flex items-center gap-3">
                        <label htmlFor="timedPlayback" className="font-semibold" style={{ marginRight: "10px" }}>
                            Timed Playback
                        </label>
                        <InputSwitch id="timedPlayback" checked={timedPlaybackEnabled} onChange={(e) => setTimedPlaybackEnabled(e.value)} />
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
                                />
                            </div>
                        </div>
                    )}
                </>
            )}
        </Dialog>
    )
}

export default RoomDialog;