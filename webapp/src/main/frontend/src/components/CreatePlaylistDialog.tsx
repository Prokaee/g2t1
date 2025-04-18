import {Dialog} from "primereact/dialog";
import {InputText} from "primereact/inputtext";
import {Dropdown} from "primereact/dropdown";
import React, {useState} from "react";
import {Button} from "primereact/button";
import {
    PlaylistControllerApi,
    PlaylistCreateDTO,
    PlaylistCreateDTOPlaylistVisibilityEnum, PlaylistDTO, UserxCreateDTO,
} from '../generated-skeleton-api';

interface CreatePlaylistDialogProps {
    createDialogVisibility: boolean;
    setCreateDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    playlists: PlaylistDTO[];
    setPlaylists: React.Dispatch<React.SetStateAction<PlaylistDTO[]>>;
}

const CreatePlaylistDialog: React.FC<CreatePlaylistDialogProps> =
    ({ createDialogVisibility, setCreateDialogVisibility, playlists, setPlaylists })=> {

    const [newPlaylistName, setNewPlaylistName] = useState<string>("");
    const [newPlaylistVisibility, setNewPlaylistVisibility] = useState<keyof typeof PlaylistCreateDTOPlaylistVisibilityEnum | null>(null);

        const handleCancelCreate = () => {
            setCreateDialogVisibility(false);
        }

        // TODO: implement state management logic
        const handleSaveCreate = async () => {
            // update state
            const newPlaylistDTO: PlaylistCreateDTO = {
                title: newPlaylistName,
                playlistVisibility: newPlaylistVisibility as PlaylistCreateDTOPlaylistVisibilityEnum
            }

            // only temporary logic
            console.log("New Playlist: ", newPlaylistDTO);

            try {
                const playlistController = new PlaylistControllerApi();
                const newPlaylist: PlaylistDTO = await playlistController.createPlaylist({playlistCreateDTO: newPlaylistDTO}).then(response => response.data)
                setPlaylists([...playlists, newPlaylist]);
            }
            catch (error: any) {
                console.error('Error saving user:', error);
                // Add toast message for error
            }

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

        const visibilityOptions = [
            { label: 'INTERN', value: PlaylistCreateDTOPlaylistVisibilityEnum.INTERN },
            { label: 'PUBLIC', value: PlaylistCreateDTOPlaylistVisibilityEnum.PUBLIC },
            { label: 'PRIVATE', value: PlaylistCreateDTOPlaylistVisibilityEnum.PRIVATE },
        ];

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