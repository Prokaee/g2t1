import React, {useEffect, useState} from "react";
import {RoomDTO} from "../generated-skeleton-api";
import {Dialog} from "primereact/dialog";
import {Button} from "primereact/button";
import {InputText} from "primereact/inputtext";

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


    /**
     * Sync name of room
     */
    useEffect(() => {
        if (isNewRoom) {
            setName("");
        } else if (selectedRoom) {
            setName(selectedRoom.name || "");
        }
    }, [selectedRoom, resetName]);

    const handleCancel = () => {
        setDialogVisibility(false);
        setResetName(!resetName);
        console.log("Cancel");
    }

    const handleDelete = () => {
        console.log("handle delete " + selectedRoom);
    }

    const handleSave = () => {
        console.log("handle save " + name);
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
            header={isNewRoom ? "Create New Room" : "Edit Room"}
            visible={dialogVisibility}
            style={{ width: "90%", maxWidth: "500px" }}
            footer={footer}
            onHide={handleCancel}
            modal
        >
            {/* Input field for building name */}
            <div className="p-field">
                <InputText
                    id="roomName"
                    value={name}
                    placeholder="Room Name"
                    onChange={(e) => setName(e.target.value)}
                    autoFocus
                    style={{ width: "100%", marginBottom: "10px" }}
                />
            </div>

            {/* TODO: implement input fields for nightModeEnabled, startTime, endTime, building, cluster, speakers, sensorStations
            ecoModeEnabled, ecoModeCooldown, timedPlaybackEnabled, timedPlaybackStart,  */}


        </Dialog>
    )
}

export default RoomDialog;