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
    const [deleteConfirmationVisible, setDeleteConfirmationVisible] = useState<boolean>(false);

    useEffect(() => {
        const fetchAllSongs = async () => {
            setLoading(true);
            try {
                const songController = new SongControllerApi();
                const response = await songController.getAllSongs({withCredentials: true});
                const songData = Array.from(response.data);
                setAllSongs(songData);
            } catch (error : any) {
                console.error("Error fetching songs" + error);
            } finally {
                setLoading(false);
            }
        }

        fetchAllSongs();
    }, []);

    useEffect(() => {
        if (!isNewPlaylist && selectedPlaylist) {
            setTitle(selectedPlaylist.title || "");
            setVisibility(selectedPlaylist.playlistVisibility || null);

            const songIds = Array.isArray(selectedPlaylist.Songs)
                ? selectedPlaylist.Songs.map((s: any) => typeof s === 'number' ? s : s.id)
                : [];

            setSelectedSongs(songIds);

            const fullSongData = allSongs.filter(song => songIds.includes(song.id));
            setPlaylistSongs(fullSongData);
        } else if (isNewPlaylist) {
            setTitle("");
            setVisibility(null);
            setPlaylistSongs([]);
            setSelectedSongs([]);
        }
    }, [selectedPlaylist, isNewPlaylist, dialogVisibility, allSongs]);

    const handleCancel = () => {
        setDialogVisibility(false);
    };

    const handleSave = async () => {
        const playlistController = new PlaylistControllerApi();

        if (isNewPlaylist) {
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

    const confirmDelete = async () => {
        setDeleteConfirmationVisible(false);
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
            setDialogVisibility(false);
        } catch (error) {
            console.error("Error deleting playlist:", error);

            const status = (error as any)?.response?.status;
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
    };

    const visibilityOptions = [
        { label: "INTERN", value: PlaylistCreateDTOPlaylistVisibilityEnum.INTERN },
        { label: "PUBLIC", value: PlaylistCreateDTOPlaylistVisibilityEnum.PUBLIC },
        { label: "PRIVATE", value: PlaylistCreateDTOPlaylistVisibilityEnum.PRIVATE }
    ];

    const canEditPlaylist =
        isNewPlaylist ||
        selectedPlaylist?.createdBy === currentUser.id ||
        currentUser.roles?.includes("SYSTEM_ADMIN") ||
        currentUser.roles?.includes("NET_ADMIN");

    const footer = (
        <div style={{ display: "flex", justifyContent: isNewPlaylist ? "flex-end" : "space-between", width: "100%" }}>
            <Button label="Cancel" icon="pi pi-times" className="p-button-text" onClick={handleCancel} />
            {!isNewPlaylist && canEditPlaylist && (
                <Button label="Delete" icon="pi pi-trash" className="p-button-danger" onClick={() => setDeleteConfirmationVisible(true)} />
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

    const deleteConfirmationFooter = (
        <>
            <Button label="No" icon="pi pi-times" className="p-button-text" onClick={() => setDeleteConfirmationVisible(false)} />
            <Button label="Yes" icon="pi pi-check" className="p-button-danger" onClick={confirmDelete} autoFocus />
        </>
    );

    return (
        <>
            <Dialog
                header={isNewPlaylist ? "Create New Playlist" : `Edit "${selectedPlaylist?.title}"`}
                visible={dialogVisibility}
                style={{ width: "90%", maxWidth: "500px" }}
                footer={footer}
                onHide={handleCancel}
                modal
            >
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

            <Dialog
                header="Confirm Deletion"
                visible={deleteConfirmationVisible}
                onHide={() => setDeleteConfirmationVisible(false)}
                style={{ width: '350px' }}
                modal
                footer={deleteConfirmationFooter}
            >
                <div className="confirmation-content" style={{ display: 'flex', alignItems: 'center' }}>
                    <i className="pi pi-exclamation-triangle p-mr-3" style={{ fontSize: '2rem', marginRight: '1rem' }} />
                    <span>Are you sure you want to delete the playlist "{selectedPlaylist?.title}"?</span>
                </div>
            </Dialog>

            <Toast ref={toastRef} />
        </>
    );
};

export default PlaylistDialog;