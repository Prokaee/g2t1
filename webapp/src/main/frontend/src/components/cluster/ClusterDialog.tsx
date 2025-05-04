import {
    ClusterControllerApi,
    ClusterCreateDTO,
    ClusterDTO,
    EcoModeSettingsDTO,
    LocalTime,
    NetworkDTO,
    NightModeSettingsDTO,
    PlaylistDTO,
    RaspberryPiControllerApi,
    RaspberryPiDTO,
    RoomControllerApi,
    RoomDTO,
    SettingsControllerApi,
    TimedPlaybackDTO,
    UserxDTO
} from "../../generated-skeleton-api";
import {Dialog} from "primereact/dialog";
import {Button} from "primereact/button";
import React, {useEffect, useRef, useState} from "react";
import {InputText} from "primereact/inputtext";
import {Dropdown} from "primereact/dropdown";
import {Toast} from "primereact/toast";
import {DataTable} from "primereact/datatable";
import {Column} from "primereact/column";
import ModeSettings from "../ModeSettings";
import {validateModes} from "../../utilities/modeValidation";

/**
 * Props passed to ClusterDialog
 */
interface RoomDialogProps {
    dialogVisibility: boolean;
    setDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    clusters: ClusterDTO[];
    setClusters: React.Dispatch<React.SetStateAction<ClusterDTO[]>>;
    selectedCluster: ClusterDTO | null;
    isNewCluster: boolean;
    playlists: PlaylistDTO[];
    user: UserxDTO;
    availableNetworks: NetworkDTO[];
    setAvailableNetworks: React.Dispatch<React.SetStateAction<NetworkDTO[]>>;
}

const ClusterDialog : React.FC<RoomDialogProps> = ({
    dialogVisibility, setDialogVisibility, clusters, setClusters, selectedCluster, isNewCluster, playlists, user, availableNetworks, setAvailableNetworks }) => {

    const toastRef = useRef<Toast>(null);

    const [name, setName] = useState<string>("");
    const [reSync, setReSync] = useState<boolean>(false);
    const [playlist1, setPlaylist1] = useState<PlaylistDTO | null>(null);
    const [playlist2, setPlaylist2] = useState<PlaylistDTO | null>(null);
    const [selectedNetwork, setSelectedNetwork] = useState<NetworkDTO | null>(null);
    const [loading, setLoading] = useState<boolean>(false);
    const [rooms, setRooms] = useState<RoomDTO[]>([]);
    const [raspberries, setRaspberries] = useState<RaspberryPiDTO[]>([]);
    const [nightMode, setNightMode] = useState<boolean>(false);
    const [startTime, setStartTime] = useState<string>("");
    const [endTime, setEndTime] = useState<string>("");
    const [ecoModeEnabled, setEcoModeEnabled] = useState<boolean>(false);
    const [timedPlaybackEnabled, setTimedPlaybackEnabled] = useState<boolean>(false);
    const [timedPlaybackStart, setTimedPlaybackStart] = useState<string>("");
    const [ecoModeTimeout, setEcoModeTimeout] = useState<string>("");


    /**
     * Initialize form fields when the dialog opens and resets mode settings to default values
     */
    useEffect(() => {
        if (isNewCluster) {
            setName("");
            setSelectedNetwork(null);
            setPlaylist1(null);
            setPlaylist2(null);
        } else if (selectedCluster) {
            setName(selectedCluster.name || "");
            setSelectedNetwork(availableNetworks.find(network => network.id === selectedCluster.network) || null);
            setPlaylist1(playlists.find(playlist => playlist.id === selectedCluster.playlist1) || null);
            setPlaylist2(playlists.find(playlist => playlist.id === selectedCluster.playlist2) || null);
        }
        setNightMode(false);
        setStartTime("");
        setEndTime("");
        setEcoModeEnabled(false);
        setTimedPlaybackEnabled(false);
        setTimedPlaybackStart("");
        setEcoModeTimeout("");
    }, [selectedCluster, reSync]);


    /**
     * Fetch raspberry pis and rooms for selected cluster
     */
    useEffect(() => {
        const fetchRaspberriesAndRooms = async () => {
            if (!selectedCluster) return;
            setLoading(true);
            try {
                const roomController = new RoomControllerApi();
                const raspberryController = new RaspberryPiControllerApi();
                const roomData = await roomController.getRoomByCluster({id: selectedCluster.id! }, {withCredentials: true}).then(response => response.data);
                const raspberryData = await raspberryController.getAllRaspberryPiByCluster({id: selectedCluster.id! }, {withCredentials: true}).then(response => response.data);
                console.log("Raspberry Pis:", raspberryData);
                console.log("Rooms:", roomData);
                setRooms(roomData);
                setRaspberries(raspberryData);
            } catch (error : any) {
                console.error("Error fetching raspberry pis and rooms " + error);
            } finally {
                setLoading(false);
            }
        }

        fetchRaspberriesAndRooms();
    }, [selectedCluster]);

    /**
     * Handles saving/updating a cluster.
     */
    const handleSave = async () => {
        const clusterController = new ClusterControllerApi();

        if (!selectedNetwork) return;
        if (!selectedNetwork.id) return;
        if (!playlist1) return;
        if (!playlist2) return;


        if (isNewCluster) {
            // create new cluster

            const  newClusterDTO: ClusterCreateDTO = {
                name: name,
                network: selectedNetwork.id,
                playlist1: playlist1.id,
                playlist2: playlist2.id,
                raspberryPis: [],
                rooms: []
            };

            try {
                const newCluster = await clusterController.createCluster({clusterCreateDTO: newClusterDTO}).then(response => response.data);

                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'success',
                        summary: 'Cluster Created',
                        detail: `Cluster "${newCluster.name}" has been created successfully.`,
                        life: 3000
                    });
                }


                setClusters([...clusters, newCluster]);
            } catch (error : any) {
                console.error("Error creating cluster:", error);
                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'error',
                        summary: 'Cluster Creation Failed',
                        detail: 'There was an error while creating the cluster.',
                        life: 3000
                    });
                }

            }
        } else {
            // update existing cluster
            if (!selectedCluster?.id) return;

            // validate mode settings
            if (!validateModes({
                nightMode,
                startTime,
                endTime,
                ecoModeEnabled,
                ecoModeTimeout,
                timedPlaybackEnabled,
                timedPlaybackStart,
                showToast: ({ summary, detail }) => {
                    toastRef.current?.show({ severity: 'warn', summary, detail, life: 3000 });
                }
            })) {
                return;
            }

            const updatedCluster : ClusterDTO = {
                ...selectedCluster,
                name: name,
                network: selectedNetwork.id,
                playlist1: playlist1.id,
                playlist2: playlist2.id,
                raspberryPis: selectedCluster.raspberryPis || [],
                rooms: selectedCluster.rooms || []
            };

            try {
                const settingsController = new SettingsControllerApi();

                // handle night mode
                if (nightMode) {  // activate night mode
                    const updatedNightMode : NightModeSettingsDTO = {
                        startTime: startTime as LocalTime,
                        endTime: endTime as LocalTime,
                    }
                    await clusterController.activateNightMode1({id: selectedCluster.id!}, {withCredentials: true});
                    await settingsController.configureNightMode1({id: selectedCluster.id!, nightModeSettingsDTO: updatedNightMode}, {withCredentials: true});
                } else {  // deactivate night mode
                    await clusterController.deactivateNightMode1({id: selectedCluster.id!}, {withCredentials: true});
                }

                if (ecoModeEnabled) {  // activate eco mode
                    const updatedEcoMode : EcoModeSettingsDTO = {
                        timeout: ecoModeTimeout as LocalTime,
                    }
                    await clusterController.activateEcoMode1({id: selectedCluster.id!}, {withCredentials: true});
                    await settingsController.configureEcoMode1({id: selectedCluster.id!, ecoModeSettingsDTO: updatedEcoMode}, {withCredentials: true});
                } else {  // deactivate eco mode
                    await clusterController.deactivateEcoMode1({id: selectedCluster.id!}, {withCredentials: true});
                }

                if (timedPlaybackEnabled) {  // activate timed playback
                    const newTimedPlayback : TimedPlaybackDTO = {
                        startTime: timedPlaybackStart as LocalTime,
                    }
                    await clusterController.activateTimedPlayback1({id: selectedCluster.id!}, {withCredentials: true});
                    await settingsController.configureTimedPlayback1({id: selectedCluster.id!, timedPlaybackDTO: newTimedPlayback}, {withCredentials: true});
                } else {  // deactivate timed playback
                    await clusterController.deactivateTimedPlayback1({id: selectedCluster.id!}, {withCredentials: true});
                }

                await clusterController.updateCluster({id: selectedCluster.id, clusterDTO: updatedCluster});


                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'success',
                        summary: 'Cluster Updated',
                        detail: `Cluster "${updatedCluster.name}" has been updated successfully.`,
                        life: 3000
                    });
                }

                setClusters(clusters.map((cluster) =>
                    cluster.id === selectedCluster.id ? updatedCluster : cluster
                ));
            } catch (error : any) {
                console.error("error updating cluster:", error);
                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'error',
                        summary: 'Cluster Update Failed',
                        detail: 'There was an error while updating the cluster.',
                        life: 3000
                    });
                }

            }
        }

        setDialogVisibility(false);
        setReSync(!reSync);
    }

    /**
     * Handles deleting the selected cluster.
     */
    const handleDelete = async () => {
        if (!selectedCluster?.id) return;

        try {
            const clusterName = selectedCluster.name;
            const clusterController = new ClusterControllerApi();
            await clusterController.deleteCluster({id: selectedCluster.id});

            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'info',
                    summary: 'Cluster Deleted',
                    detail: `Cluster "${clusterName}" has been deleted successfully.`,
                    life: 3000
                });
            }

            setClusters(clusters.filter((cluster) => cluster.id !== selectedCluster.id));
        } catch (error : any) {
            console.error("Error deleting cluster " + error);
            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'error',
                    summary: 'Cluster Deletion Failed',
                    detail: 'There was an error while deleting the cluster.',
                    life: 3000
                });
            }
        }

        setDialogVisibility(false);
    }

    /**
     * Cancels dialog and resets relevant state.
     */
    const handleCancel = () => {
        setReSync(!reSync);
        setDialogVisibility(false);
    }

    /**
     * Footer buttons for the Dialog
     */
    const footer = (
        <div style={{ display: "flex", justifyContent: isNewCluster ? "flex-end" : "space-between", width: "100%" }}>
            <Button label="Cancel" icon="pi pi-times" className="p-button-text" onClick={handleCancel} />
            {!isNewCluster && (
                <Button label="Delete" icon="pi pi-trash" className="p-button-danger" onClick={handleDelete} />
            )}
            <Button
                label={isNewCluster ? "Create" : "Save"}
                icon="pi pi-save"
                onClick={handleSave}
                disabled={!name || !selectedNetwork || !playlist1 || !playlist2 || (playlist1 === playlist2)}
                autoFocus
            />
        </div>
    );


    return (
        <>
            <Dialog
                header={isNewCluster ? "New Cluster" : "Edit \" "+ selectedCluster?.name + "\""}
                visible={dialogVisibility}
                style={{ width: "90%", maxWidth: "500px" }}
                footer={footer}
                onHide={handleCancel}
                modal
            >
                {!isNewCluster && (
                    <div className="p-3 mt-4 text-sm text-yellow-800 bg-yellow-100 border border-yellow-300 rounded-lg">
                        <strong>Note:</strong> All mode settings are initialized with empty values.
                        If you click <strong>Save</strong>, any settings that have not been modified
                        will be stored as <code>null</code> or left with default values.
                        Please review all settings carefully before saving.
                    </div>

                )}

                {/* Input field for building name */}
                <div className="p-field">
                    <h3>Cluster name</h3>
                    <InputText
                        id="clusterName"
                        value={name}
                        placeholder="Cluster Name"
                        onChange={(e) => setName(e.target.value)}
                        autoFocus
                        style={{ width: "100%", marginBottom: "10px" }}
                        invalid={!(name === "") && name.trim().length === 0}
                    />
                </div>

                {/* Dropdown to select network */}
                <div className="p-field" style={{ marginTop: "10px" }}>
                    <h3>Selected Network</h3>
                    <Dropdown
                        id="network"
                        value={selectedNetwork}
                        options={availableNetworks}
                        onChange={(e) => setSelectedNetwork(e.value)}
                        placeholder="Select network"
                        className="w-full"
                        optionLabel="name"
                        emptyMessage="Create a network first"
                        filter
                        loading={loading}
                    />
                </div>

                {/* Dropdown to select playlist 1 */}
                <div className="p-field" style={{ marginTop: "10px" }}>
                    <h3>Selected default Playlist 1</h3>
                    <Dropdown
                        id="playlist1"
                        value={playlist1}
                        options={playlists}
                        onChange={(e) => setPlaylist1(e.value)}
                        placeholder="Select default Playlist 1"
                        className="w-full"
                        optionLabel="title"
                        emptyMessage="Create a playlist first"
                        filter
                        loading={loading}
                    />
                </div>

                {/* Dropdown to select playlist 2 */}
                <div className="p-field" style={{ marginTop: "10px" }}>
                    <h3>Selected default Playlist 2</h3>
                    <Dropdown
                        id="playlist2"
                        value={playlist2}
                        options={playlists}
                        onChange={(e) => setPlaylist2(e.value)}
                        placeholder="Select default Playlist 2"
                        className="w-full"
                        optionLabel="title"
                        emptyMessage="Create a playlist first"
                        filter
                        invalid={(playlist1 === playlist2) && (playlist1 !== null && playlist2 !== null)}
                        loading={loading}
                    />
                </div>


                {/* Displays rooms and raspberry pis for existing clusters - cannot be edited */}
                {!isNewCluster && (
                    <>
                        <div className="p-field" style={{ marginTop: "10px" }}>
                            <h3>Rooms in Cluster</h3>
                            <DataTable value={rooms} tableStyle={{ minWidth: '100%' }} size="small" loading={loading} emptyMessage="No Rooms in Cluster">
                                <Column field="name" header="Name" />
                            </DataTable>
                        </div>

                        <div className="p-field" style={{ marginTop: "10px" }}>
                            <h3>Raspberry Pis in Cluster</h3>
                            <DataTable value={raspberries || []} tableStyle={{ minWidth: '100%' }} size="small" loading={loading} emptyMessage="No Raspberry Pis in Cluster">
                                <Column field="generatedId" header="Generated ID" />
                            </DataTable>
                        </div>

                        {/* displays current settings of cluster */}
                        <hr />
                        <h3>Settings</h3>

                        <ModeSettings
                            nightMode={nightMode}
                            setNightMode={setNightMode}
                            ecoModeEnabled={ecoModeEnabled}
                            setEcoModeEnabled={setEcoModeEnabled}
                            timedPlaybackEnabled={timedPlaybackEnabled}
                            setTimedPlaybackEnabled={setTimedPlaybackEnabled}
                            timedPlaybackStart={timedPlaybackStart}
                            setTimedPlaybackStart={setTimedPlaybackStart}
                            startTime={startTime}
                            setStartTime={setStartTime}
                            endTime={endTime}
                            setEndTime={setEndTime}
                            disabled={false}
                            input={true}
                            durationString={ecoModeTimeout}
                            setDurationString={setEcoModeTimeout}
                        />
                    </>
                )}

            </Dialog>

            <Toast ref={toastRef} />
        </>
    )
}

export default ClusterDialog;
