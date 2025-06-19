import React, {useEffect, useRef, useState} from "react";
import { Dialog } from "primereact/dialog";
import { InputText } from "primereact/inputtext";
import { Dropdown } from "primereact/dropdown";
import { Button } from "primereact/button";
import {
    PlaylistControllerApi,
    PlaylistCreateDTO,
    PlaylistCreateDTOPlaylistVisibilityEnum,
    PlaylistDTO, SongControllerApi, SongDTO, UserxDTO
} from "../../generated-skeleton-api";
import {DataTable} from "primereact/datatable";
import {Column} from "primereact/column";
import {MultiSelect} from "primereact/multiselect";
import {Toast} from "primereact/toast";
import {ConfirmDialog, confirmDialog} from "primereact/confirmdialog";

interface PlaylistDialogProps {
    dialogVisibility: boolean;
    setDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    playlists: PlaylistDTO[];
    setPlaylists: React.Dispatch<React.SetStateAction<PlaylistDTO[]>>;
    selectedPlaylist: PlaylistDTO | null;
    isNewPlaylist: boolean;
    currentUser: UserxDTO;
}

const PlaylistDialog: React.FC<PlaylistDialogProps> = ({
                                                           dialogVisibility,
                                                           setDialogVisibility,
                                                           playlists,
                                                           setPlaylists,
                                                           selectedPlaylist,
                                                           isNewPlaylist,
                                                           currentUser
                                                       }) => {

    const toastRef = useRef<Toast>(null);

    const [title, setTitle] = useState<string>("");
    const [visibility, setVisibility] = useState<PlaylistCreateDTOPlaylistVisibilityEnum | null>(null);
    const [allSongs, setAllSongs] = useState<SongDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);
    const [playlistSongs, setPlaylistSongs] = useState<SongDTO[]>([]);
    const [selectedSongs, setSelectedSongs] = useState<number[]>([]);

    /**
     * useEffect hook to fetch all available songs when component mounts
     */
    useEffect(() => {
        const fetchAllSongs = async () => {
            setLoading(true);
            try {
                const songController = new SongControllerApi();
                const response = await songController.getAllSongs({withCredentials: true});
                const songData = Array.from(response.data);
                setAllSongs(songData);
                console.log("Songs:", songData);
            } catch (error : any) {
                console.error("Error fetching songs" + error);
            } finally {
                setLoading(false);
            }
        }

        fetchAllSongs();
    }, []);

    /**
     * useEffect hook to update the dialog fields when selectedPlaylist or isNewPlaylist changes
     */
    useEffect(() => {
        if (!isNewPlaylist && selectedPlaylist) {
            // For editing an existing playlist, set state from selected playlist
            setTitle(selectedPlaylist.title || "");
            setVisibility(selectedPlaylist.playlistVisibility || null);

            // extract song ids from songs in playlist
            const songIds = Array.isArray(selectedPlaylist.Songs)
                ? selectedPlaylist.Songs.map((s: any) => typeof s === 'number' ? s : s.id)
                : [];

            setSelectedSongs(songIds);

            const fullSongData = allSongs.filter(song => songIds.includes(song.id));
            setPlaylistSongs(fullSongData);
        } else if (isNewPlaylist) {
            // For creating a new playlist, reset fields
            setTitle("");
            setVisibility(null);
            setPlaylistSongs([]);
            setSelectedSongs([]);
        }
    }, [selectedPlaylist, isNewPlaylist, dialogVisibility]);

    /**
     * Handle cancel action and close the dialog
     */
    const handleCancel = () => {
        setDialogVisibility(false);// Set the label for the song to be displayed
    };

    /**
     * Handle saving a new or updated playlist
     */
    const handleSave = async () => {
        const playlistController = new PlaylistControllerApi();

        if (isNewPlaylist) {
            // Creating a new playlist
            const newPlaylistDTO: PlaylistCreateDTO = {
                title: title,
                playlistVisibility: visibility as PlaylistCreateDTOPlaylistVisibilityEnum,
                songs: selectedSongs
            };

            try {
                const newPlaylist = await playlistController
                    .createPlaylist({ playlistCreateDTO: newPlaylistDTO })
                    .then((response) => response.data);

                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'success',
                        summary: 'Playlist Created',
                        detail: `Playlist "${newPlaylist.title}" has been created successfully.`,
                        life: 3000
                    });
                }

                setPlaylists([...playlists, newPlaylist]);
            } catch (error) {
                console.error("Error creating playlist:", error);
                if (toastRef.current) {
                    // eslint-disable-next-line @typescript-eslint/no-var-requires
                    const { getDetailedErrorMessage } = require("../../utilities/errorHelpers");
                    toastRef.current.show({
                        severity: 'error',
                        summary: 'Playlist Creation Failed',
                        detail: getDetailedErrorMessage(error, "Playlist Creation Failed"),
                        life: 3000
                    });
                }
            }
        } else {
            // Updating an existing playlist
            if (!selectedPlaylist?.id) return;

            const updatedPlaylist: PlaylistDTO = {
                ...selectedPlaylist,
                title: title,
                playlistVisibility: visibility as PlaylistCreateDTOPlaylistVisibilityEnum,
                Songs: selectedSongs
            };

            try {
                await playlistController.updatePlaylist({ id: selectedPlaylist.id, playlistDTO: updatedPlaylist });

                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'success',
                        summary: 'Playlist Updated',
                        detail: `Playlist "${updatedPlaylist.title}" has been updated successfully.`,
                        life: 3000
                    });
                }

                setPlaylists(
                    playlists.map((playlist) =>
                        playlist.id === selectedPlaylist.id ? updatedPlaylist : playlist
                    )
                );
            } catch (error) {
                console.error("Error updating playlist:", error);
                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'error',
                        summary: 'Playlist Update Failed',
                        detail: 'There was an error while updating the playlist.',
                        life: 3000
                    });
                }
            }
        }

        setDialogVisibility(false);
    };

    /**
     * Open confirmation dialog before deletion.
     */
    const confirmDelete = () => {
        if (!selectedPlaylist?.id) return;
        confirmDialog({
            message: `Are you sure you want to delete Playlist (Name: ${selectedPlaylist.title})? This action cannot be undone.`,
            header: 'Confirm Deletion',
            icon: 'pi pi-exclamation-triangle',
            acceptClassName: 'p-button-danger',
            accept: handleDelete,
        });
    };

    /**
     * Handle deleting a playlist
     */
    const handleDelete = async () => {
        console.log("delete", selectedPlaylist?.id);
        if (!selectedPlaylist?.id) return;

        try {
            const playlistName = selectedPlaylist.title;
            const playlistController = new PlaylistControllerApi();
            await playlistController.deletePlaylist({ id: selectedPlaylist.id });

            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'info',
                    summary: 'Playlist Deleted',
                    detail: `Playlist "${playlistName}" has been deleted successfully.`,
                    life: 3000
                });
            }


            setPlaylists(playlists.filter((playlist) => playlist.id !== selectedPlaylist.id));
        } catch (error) {
            console.error("Error deleting playlist:", error);

            const status = (error as any)?.response?.status;  // get status of error
            const backendMessage = ((error as any)?.response?.data) ?? "";

            if (status === 409) {
                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'warn',
                        summary: 'Conflict',
                        detail: backendMessage ?? 'Playlist cannot be deleted because it is a default playlist.',
                        life: 4000
                    });
                }
            } else {
                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'error',
                        summary: 'Playlist Deletion Failed',
                        detail: 'There was an error while deleting the playlist.',
                        life: 3000
                    });
                }
            }

        }

        setDialogVisibility(false);
    };

    /**
     * Options for selecting playlist visibility (Intern, Public, Private)
     */
    const visibilityOptions = [
        { label: "INTERN", value: PlaylistCreateDTOPlaylistVisibilityEnum.INTERN },
        { label: "PUBLIC", value: PlaylistCreateDTOPlaylistVisibilityEnum.PUBLIC },
        { label: "PRIVATE", value: PlaylistCreateDTOPlaylistVisibilityEnum.PRIVATE }
    ];

    /**
     * Check if the current user has permission to edit the playlist
     */
    const canEditPlaylist =
        isNewPlaylist ||
        selectedPlaylist?.createdBy === currentUser.id ||
        currentUser.roles?.includes("SYSTEM_ADMIN") ||
        currentUser.roles?.includes("NET_ADMIN");

    /**
     * Dialog footer with buttons for Cancel, Delete, Save/Create
     */
    const footer = (
        <div style={{ display: "flex", justifyContent: isNewPlaylist ? "flex-end" : "space-between", width: "100%" }}>
            <Button label="Cancel" icon="pi pi-times" className="p-button-text" onClick={handleCancel} />
            {!isNewPlaylist && canEditPlaylist && (
                <Button label="Delete" icon="pi pi-trash" className="p-button-danger" onClick={confirmDelete} />
            )}
            {canEditPlaylist && (
                <Button
                    label={isNewPlaylist ? "Create" : "Save"}
                    icon="pi pi-check"
                    onClick={handleSave}
                    disabled={!title || !visibility || !(selectedSongs.length > 0)}
                    autoFocus
                />
            )}
        </div>
    );

    return (
        <>
            {/* Dialog for creating or editing a playlist */}
            <Dialog
                header={isNewPlaylist ? "Create New Playlist" : `Edit "${selectedPlaylist?.title}"`}
                visible={dialogVisibility}
                style={{ width: "90%", maxWidth: "500px" }}
                footer={footer}
                onHide={handleCancel}
                modal
            >
                {/* Form fields for playlist name and visibility */}
                <div className="p-field">
                    <h3>Playlist Name</h3>
                    <InputText
                        id="playlistName"
                        value={title}
                        placeholder="Playlist Name"
                        onChange={(e) => setTitle(e.target.value)}
                        autoFocus
                        style={{ width: "100%", marginBottom: "10px" }}
                        disabled={!canEditPlaylist}
                    />
                </div>
                <div className="p-field">
                    <h3>Playlist Visibility</h3>
                    <Dropdown
                        id="playlistVisibility"
                        value={visibility}
                        options={visibilityOptions}
                        onChange={(e) => setVisibility(e.value)}
                        placeholder="Select Visibility"
                        style={{ width: "100%" }}
                        disabled={!canEditPlaylist}
                    />
                </div>

                {/* Overview of songs in playlist */}
                {!isNewPlaylist && (
                    <div className="p-field" style={{ marginTop: "20px" }}>
                        <h3>Songs in Playlist:</h3>
                        {playlistSongs && playlistSongs.length > 0 ? (
                            <DataTable value={playlistSongs} tableStyle={{ minWidth: '100%' }} size="small" loading={loading}>
                                <Column field="title" header="Title" />
                                <Column field="artist" header="Artist" />
                            </DataTable>
                        ) : (
                            <p>No songs in this playlist.</p>
                        )}
                    </div>

                )}

                {/* Multiselect for choosing songs */}
                <div className="p-field">
                    <h3>Select songs</h3>
                    <MultiSelect
                        value={selectedSongs}
                        options={allSongs}
                        onChange={(e) => setSelectedSongs(e.value)}
                        style={{ width: "100%" }}
                        placeholder="Select Songs"
                        filter={true}
                        filterPlaceholder="Search Songs"
                        optionLabel="title"
                        optionValue="id"
                        disabled={!canEditPlaylist}
                    />
                </div>
            </Dialog>

            <Toast ref={toastRef} />
            <ConfirmDialog />
        </>
    );
};

export default PlaylistDialog;