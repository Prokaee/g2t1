import React, { useEffect, useState } from "react";
import { Dialog } from "primereact/dialog";
import { InputText } from "primereact/inputtext";
import { Dropdown } from "primereact/dropdown";
import { Button } from "primereact/button";
import {
    PlaylistControllerApi,
    PlaylistCreateDTO,
    PlaylistCreateDTOPlaylistVisibilityEnum,
    PlaylistDTO
} from "../generated-skeleton-api";

interface PlaylistDialogProps {
    dialogVisibility: boolean;
    setDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    playlists: PlaylistDTO[];
    setPlaylists: React.Dispatch<React.SetStateAction<PlaylistDTO[]>>;
    selectedPlaylist: PlaylistDTO | null;
    isNewPlaylist: boolean;
}

const PlaylistDialog: React.FC<PlaylistDialogProps> = ({
                                                           dialogVisibility,
                                                           setDialogVisibility,
                                                           playlists,
                                                           setPlaylists,
                                                           selectedPlaylist,
                                                           isNewPlaylist
                                                       }) => {
    const [title, setTitle] = useState<string>("");
    const [visibility, setVisibility] = useState<PlaylistCreateDTOPlaylistVisibilityEnum | null>(null);


    useEffect(() => {
        if (!isNewPlaylist && selectedPlaylist) {
            setTitle(selectedPlaylist.title || "");
            setVisibility(selectedPlaylist.playlistVisibility || null);
        } else {
            setTitle("");
            setVisibility(null);
        }
    }, [selectedPlaylist, isNewPlaylist, dialogVisibility]);

    const handleCancel = () => {
        setDialogVisibility(false);
    };

    const handleSave = async () => {
        const playlistController = new PlaylistControllerApi();

        if (isNewPlaylist) {
            const newPlaylistDTO: PlaylistCreateDTO = {
                title: title,
                playlistVisibility: visibility as PlaylistCreateDTOPlaylistVisibilityEnum,
                Songs: []  // initialize with empty song array
            };
            try {
                const newPlaylist = await playlistController
                    .createPlaylist({ playlistCreateDTO: newPlaylistDTO })
                    .then((response) => response.data);

                setPlaylists([...playlists, newPlaylist]);
            } catch (error) {
                console.error("Error creating playlist:", error);
                // TODO: Toast message
            }
        } else {
            if (!selectedPlaylist?.id) return;

            const updatedPlaylist: PlaylistDTO = {
                ...selectedPlaylist,
                title: title,
                playlistVisibility: visibility as PlaylistCreateDTOPlaylistVisibilityEnum,
                Songs: selectedPlaylist.Songs
            };

            try {
                await playlistController.updatePlaylist({ id: selectedPlaylist.id, playlistDTO: updatedPlaylist });

                setPlaylists(
                    playlists.map((playlist) =>
                        playlist.id === selectedPlaylist.id ? updatedPlaylist : playlist
                    )
                );
            } catch (error) {
                console.error("Error updating playlist:", error);
                // TODO: Toast message
            }
        }

        setDialogVisibility(false);
    };

    const handleDelete = async () => {
        console.log("delete", selectedPlaylist?.id);
        if (!selectedPlaylist?.id) return;

        try {
            const playlistController = new PlaylistControllerApi();
            await playlistController.deletePlaylist({ id: selectedPlaylist.id });

            setPlaylists(playlists.filter((playlist) => playlist.id !== selectedPlaylist.id));
        } catch (error) {
            console.error("Error deleting playlist:", error);
            // TODO: Toast message
        }

        setDialogVisibility(false);
    };

    const visibilityOptions = [
        { label: "INTERN", value: PlaylistCreateDTOPlaylistVisibilityEnum.INTERN },
        { label: "PUBLIC", value: PlaylistCreateDTOPlaylistVisibilityEnum.PUBLIC },
        { label: "PRIVATE", value: PlaylistCreateDTOPlaylistVisibilityEnum.PRIVATE }
    ];

    const footer = (
        <div style={{ display: "flex", justifyContent: isNewPlaylist ? "flex-end" : "space-between", width: "100%" }}>
            <Button label="Cancel" icon="pi pi-times" className="p-button-text" onClick={handleCancel} />
            {!isNewPlaylist && (
                <Button label="Delete" icon="pi pi-trash" className="p-button-danger" onClick={handleDelete} />
            )}
            <Button
                label={isNewPlaylist ? "Create" : "Save"}
                icon="pi pi-check"
                onClick={handleSave}
                disabled={!title || !visibility}
                autoFocus
            />
        </div>
    );

    return (
        <Dialog
            header={isNewPlaylist ? "Create New Playlist" : `Edit "${selectedPlaylist?.title}"`}
            visible={dialogVisibility}
            style={{ width: "90%", maxWidth: "500px" }}
            footer={footer}
            onHide={handleCancel}
            modal
        >
            <div className="p-field">
                <InputText
                    id="playlistName"
                    value={title}
                    placeholder="Playlist Name"
                    onChange={(e) => setTitle(e.target.value)}
                    autoFocus
                    style={{ width: "100%", marginBottom: "10px" }}
                />
            </div>
            <div className="p-field">
                <Dropdown
                    id="playlistVisibility"
                    value={visibility}
                    options={visibilityOptions}
                    onChange={(e) => setVisibility(e.value)}
                    placeholder="Select Visibility"
                    style={{ width: "100%" }}
                />
            </div>
            {/* TODO: Multiselect for choosing songs */}
            {/* TODO: Overview of songs with options to add/delete */}
        </Dialog>
    );
};

export default PlaylistDialog;