import React, {useEffect, useRef, useState} from "react";
import { Dialog } from "primereact/dialog";
import { InputText } from "primereact/inputtext";
import { Dropdown } from "primereact/dropdown";
import { Button } from "primereact/button";
import {
    PlaylistControllerApi,
    PlaylistCreateDTO,
    PlaylistCreateDTOPlaylistVisibilityEnum,
    PlaylistDTO, SongControllerApi, SongDTO
} from "../generated-skeleton-api";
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
}

const PlaylistDialog: React.FC<PlaylistDialogProps> = ({
                                                           dialogVisibility,
                                                           setDialogVisibility,
                                                           playlists,
                                                           setPlaylists,
                                                           selectedPlaylist,
                                                           isNewPlaylist
                                                       }) => {

    const toastRef = useRef<Toast>(null);

    const [title, setTitle] = useState<string>("");
    const [visibility, setVisibility] = useState<PlaylistCreateDTOPlaylistVisibilityEnum | null>(null);
    const [allSongs, setAllSongs] = useState<SongDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);
    const [playlistSongs, setPlaylistSongs] = useState<SongDTO[]>([]);
    const [selectedSongs, setSelectedSongs] = useState<SongDTO[]>([]);

    /**
     * fetches all available songs on mount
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
     * fetches all songs of selected playlist
     */
    useEffect(() => {
        const fetchSongsOfPlaylist = async () => {
            setLoading(true);
            try {
                // TODO: needs specific controller
            } catch (error : any) {
                console.error("Error fetching songs" + error);
            } finally {
                setLoading(false);
            }
        }

        fetchSongsOfPlaylist();
    }, [selectedPlaylist]);


    useEffect(() => {
        if (!isNewPlaylist && selectedPlaylist) {
            setTitle(selectedPlaylist.title || "");
            setVisibility(selectedPlaylist.playlistVisibility || null);
            // TODO: set songs correctly for existing playlist
            // setPlaylistSongs(selectedPlaylist.Songs || []);
        } else {
            setTitle("");
            setVisibility(null);
            setPlaylistSongs([]);
        }
    }, [selectedPlaylist, isNewPlaylist, dialogVisibility]);

    const handleCancel = () => {
        setDialogVisibility(false);// Set the label for the song to be displayed
    };

    const handleSave = async () => {
        const playlistController = new PlaylistControllerApi();

        if (isNewPlaylist) {
            const newPlaylistDTO: PlaylistCreateDTO = {
                title: title,
                playlistVisibility: visibility as PlaylistCreateDTOPlaylistVisibilityEnum,
                songs: []  // initialize with empty song array
            };
            console.log("create", newPlaylistDTO);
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
                    toastRef.current.show({
                        severity: 'error',
                        summary: 'Playlist Creation Failed',
                        detail: 'There was an error while creating the playlist.',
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
                Songs: selectedSongs as number[]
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
                    />
                </div>

                {/* Overview of songs in playlist */}
                {!isNewPlaylist && (
                    <div className="p-field" style={{ marginTop: "20px" }}>
                        <h3>Songs in Playlist:</h3>
                        {playlistSongs && playlistSongs.length > 0 ? (
                            <DataTable value={playlistSongs} tableStyle={{ minWidth: '100%' }} size="small" loading={loading}>
                                <Column field="seconds" header="Length" />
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
                    />
                </div>
            </Dialog>

            <Toast ref={toastRef} />
        </>
    );
};

export default PlaylistDialog;