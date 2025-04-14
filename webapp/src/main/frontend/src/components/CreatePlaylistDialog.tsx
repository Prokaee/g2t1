import {Dialog} from "primereact/dialog";
import {InputText} from "primereact/inputtext";
import {Dropdown} from "primereact/dropdown";
import React, {useState} from "react";
import {Button} from "primereact/button";

interface CreatePlaylistDialogProps {
    createDialogVisibility: boolean;
    setCreateDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
}

const CreatePlaylistDialog: React.FC<CreatePlaylistDialogProps> =
    ({ createDialogVisibility, setCreateDialogVisibility })=> {

    const [newPlaylistName, setNewPlaylistName] = useState<string>("");
    const [newPlaylistVisibility, setNewPlaylistVisibility] = useState(null);

    /*
    different types of visibility levels of playlist
     */
        const visibilityOptions = [
            { label: 'INTERN', value: 'INTERN' },
            { label: 'PUBLIC', value: 'PUBLIC' },
            { label: 'PRIVATE', value: 'PRIVATE' }
        ];


        const handleCancelCreate = () => {
            setCreateDialogVisibility(false);
        }

        // TODO: implement state management logic
        const handleSaveCreate = () => {
            // update state

            // only temporary logic
            console.log("New Playlist: ", newPlaylistName, newPlaylistVisibility);

            setNewPlaylistName("");
            setNewPlaylistVisibility(null);
            setCreateDialogVisibility(false);
        }

        /*
        footer for playlist create dialog
        */
        const footer = (
            <div className="p-d-flex p-jc-between" style={{ width: "100%" }}>
                <Button label="Cancel" icon="pi pi-times" onClick={handleCancelCreate} className="p-button-text" />
                <Button label="Create" icon="pi pi-check" onClick={handleSaveCreate} autoFocus disabled={!newPlaylistName || !newPlaylistVisibility} />
            </div>
        );

    return (
        <Dialog
            header="Create New Playlist"
            visible={createDialogVisibility}
            style={{ width: "90%", maxWidth: "500px" }}
            footer={footer}
            onHide={handleCancelCreate}
            modal
        >
        {/* input field for playlist name */}
        <div className="p-field">
            <InputText
                id="playlistName"
                value={newPlaylistName}
                placeholder="Playlist Name"
                onChange={(e) => setNewPlaylistName(e.target.value)}
                autoFocus
                style={{ width: '100%', marginBottom: '10px' }}
            />
        </div>
        {/* dropdown menu for playlist visibility */}
        <div className="p-field">
            <Dropdown
                id="playlistVisibility"
                value={newPlaylistVisibility}
                options={visibilityOptions}
                onChange={(e) => setNewPlaylistVisibility(e.value)}
                placeholder="Select visibility"
                style={{ width: '100%' }}
            />
        </div>
            {/* TODO: multiselect for choosing songs */}
    </Dialog>
    )
}

export default CreatePlaylistDialog;