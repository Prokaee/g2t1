import React, {useEffect, useState} from "react";
import {PlaylistControllerApi, PlaylistCreateDTOPlaylistVisibilityEnum, PlaylistDTO} from "../generated-skeleton-api";
import {Dialog} from "primereact/dialog";
import {Button} from "primereact/button";
import {InputText} from "primereact/inputtext";

interface EditPlaylistDialogProps {
    editDialogVisibility: boolean;
    setEditDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    selectedPlaylist: PlaylistDTO;
    playlists: PlaylistDTO[];
    setPlaylists: React.Dispatch<React.SetStateAction<PlaylistDTO[]>>;
}

const EditPlaylistDialog: React.FC<EditPlaylistDialogProps> =
    ({ editDialogVisibility, setEditDialogVisibility, selectedPlaylist, playlists, setPlaylists })=> {

    const [editedTitle, setEditedTitle] = useState<string>("");

    useEffect(() => {
        if (selectedPlaylist?.title) {
            setEditedTitle(selectedPlaylist.title);
        }
        }, [selectedPlaylist, editDialogVisibility]);


    const handleCancelEdit = () => {
        setEditDialogVisibility(false);
    }

    const handleEdit = async () => {
        if (!selectedPlaylist?.id) return;

        try {
            const playlistController = new PlaylistControllerApi();
            const updatedPlaylist: PlaylistDTO = {
                ...selectedPlaylist,
                title: editedTitle,
            };
            console.log("to update", updatedPlaylist);
            await playlistController.updatePlaylist({id: selectedPlaylist.id, playlistDTO: updatedPlaylist});

            // Update playlists in local state
            setPlaylists(
                playlists.map((playlist) =>
                        playlist.id === selectedPlaylist.id ? { ...playlist, title: editedTitle } : playlist
                )
            );
        } catch (error) {
            console.error("Error updating playlist:", error);
            // TODO: Add toast message for error
        }
        setEditDialogVisibility(false);
    };

    const handleDeletePlaylist = async () => {
        if (!selectedPlaylist) return;

        const playlistToDelete = selectedPlaylist as PlaylistDTO;

        if (playlistToDelete.id === undefined) return;

        try {
            const playlistController = new PlaylistControllerApi();
            console.log("deleting:", playlistToDelete);
            await playlistController.deletePlaylist({id: playlistToDelete.id});
            setPlaylists(playlists.filter(playlist => playlist.id !== selectedPlaylist.id));
        } catch (error) {
            console.error('Error deleting user:', error);
            // TODO: Add toast message for error
        }
        setEditDialogVisibility(false);
    };

    const footer = (
        <div style={{ display: 'flex', justifyContent: 'space-between', width: '100%' }}>
            <Button
                label="Cancel"
                icon="pi pi-times"
                className="p-button-text"
                onClick={handleCancelEdit}
            />
            <Button
                label="Save"
                icon="pi pi-check"
                onClick={handleEdit}
            />
            <Button
                label="Delete"
                icon="pi pi-trash"
                className="p-button-danger"
                onClick={handleDeletePlaylist}
            />
        </div>
    );

    return (
        <Dialog
            header={`Edit "${selectedPlaylist.title}"`}
            visible={editDialogVisibility}
            style={{ width: "90%", maxWidth: "500px" }}
            onHide={handleCancelEdit}
            footer={footer}
        >
            {/* input field for playlist name */}
            <div className="p-field">
                <InputText
                    id="playlistName"
                    value={editedTitle}
                    onChange={(e) => setEditedTitle(e.target.value)}
                    autoFocus
                    style={{ width: "100%", marginBottom: "10px" }}
                />
            </div>

            {/* TODO: create option to modify visibility */}

            {/* TODO: create overview of songs in playlist with modification options like adding and deleting */}

        </Dialog>
    )
}

export default EditPlaylistDialog;