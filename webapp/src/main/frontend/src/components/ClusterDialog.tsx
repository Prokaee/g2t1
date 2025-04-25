import {
    ClusterControllerApi, ClusterCreateDTO,
    ClusterDTO,
    NetworkControllerApi,
    NetworkDTO,
    PlaylistControllerApi,
    PlaylistDTO
} from "../generated-skeleton-api";
import {Dialog} from "primereact/dialog";
import {Button} from "primereact/button";
import {useEffect, useRef, useState} from "react";
import {InputText} from "primereact/inputtext";
import {Dropdown} from "primereact/dropdown";
import {Toast} from "primereact/toast";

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
}

const ClusterDialog : React.FC<RoomDialogProps> = ({
    dialogVisibility, setDialogVisibility, clusters, setClusters, selectedCluster, isNewCluster }) => {

    const toastRef = useRef<Toast>(null);

    const [name, setName] = useState<string>("");
    const [reSync, setReSync] = useState<boolean>(false);
    const [playlists, setPlaylists] = useState<PlaylistDTO[]>([]);
    const [playlist1, setPlaylist1] = useState<PlaylistDTO | null>(null);
    const [playlist2, setPlaylist2] = useState<PlaylistDTO | null>(null);
    const [availableNetworks, setAvailableNetworks] = useState<NetworkDTO[]>([]);
    const [selectedNetwork, setSelectedNetwork] = useState<NetworkDTO | null>(null);
    const [loading, setLoading] = useState<boolean>(false);


    /**
     * Initialize form fields when the dialog opens.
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
    }, [selectedCluster, reSync]);


    // WARNING: remove temporary logic and only work if service class method is modified
    // TODO: change method call
    /**
     * Fetch available playlists from the backend.
     */
    useEffect(() => {
        const fetchPlaylists = async () => {
            setLoading(true);
            try {
                const playlistController = new PlaylistControllerApi();
                const playlistData = await playlistController.getAllPlaylists({withCredentials: true}).then(response => response.data);
                setPlaylists(playlistData);
                console.log("Playlists:", playlistData);
            } catch (error : any) {
                console.error("Error fetching playlists" + error);
            } finally {
                setLoading(false);
            }
        }

        fetchPlaylists();
    }, []);

    // WARNING: remove temporary logic and only work if service class method is modified
    // TODO: change method call
    /**
     * Fetch available networks from the backend.
     */
    useEffect(() => {
        const fetchAvailableNetworks = async () => {
            setLoading(true);
            try {
                const networkController = new NetworkControllerApi();
                const networkData = await networkController.getNetworks({withCredentials: true}).then(response => response.data);
                setAvailableNetworks(networkData);
                console.log("Networks:", networkData);
            } catch (error : any) {
                console.error("Error fetching networks" + error);
            } finally {
                setLoading(false);
            }
        }

        fetchAvailableNetworks();
    }, []);

    // TODO:: figure out how to handle room, maybe set rooms in room management component and initialize with empty array?

    // TODO: figure out how to handle raspberry pies

    // WARNING: check used parameters in creation logic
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

            console.log("newClusterDTO:", newClusterDTO);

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
        console.log("delete", selectedCluster?.id);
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
                        invalid={name.trim().length === 0}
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
                        invalid={playlist1 === playlist2}
                        loading={loading}
                    />
                </div>


                {/* TODO: add all other relevant input fields for cluster creation */}

            </Dialog>

            <Toast ref={toastRef} />
        </>
    )
}

export default ClusterDialog;
