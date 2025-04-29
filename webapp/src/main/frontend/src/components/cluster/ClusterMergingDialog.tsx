import {
    ClusterControllerApi, ClusterCreateDTO,
    ClusterDTO,
    NetworkDTO,
    PlaylistDTO, RaspberryPiControllerApi,
    RaspberryPiDTO, RoomControllerApi,
    RoomDTO
} from "../../generated-skeleton-api";
import React, {useEffect, useRef, useState} from "react";
import {Dialog} from "primereact/dialog";
import {Button} from "primereact/button";
import {Dropdown} from "primereact/dropdown";
import {InputText} from "primereact/inputtext";
import {MultiSelect} from "primereact/multiselect";
import {Toast} from "primereact/toast";

interface ClusterMergingDialogProps {
    clusters: ClusterDTO[];
    setClusters: React.Dispatch<React.SetStateAction<ClusterDTO[]>>;
    dialogVisibility: boolean;
    setDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    networks: NetworkDTO[];
    playlists: PlaylistDTO[];
}

const ClusterMergingDialog : React.FC<ClusterMergingDialogProps> = ({clusters, setClusters, dialogVisibility, setDialogVisibility, networks, playlists}) => {

    const toastRef = useRef<Toast>(null);

    const [selectedCluster1, setSelectedCluster1] = useState<ClusterDTO | null>(null);
    const [selectedCluster2, setSelectedCluster2] = useState<ClusterDTO | null>(null);
    const [name, setName] = useState<string>("");
    const [selectedNetwork, setSelectedNetwork] = useState<NetworkDTO | null>(null);
    const [playlist1, setPlaylist1] = useState<PlaylistDTO | null>(null);
    const [playlist2, setPlaylist2] = useState<PlaylistDTO | null>(null);
    const [availableRaspberryPis, setAvailableRaspberryPis] = useState<RaspberryPiDTO[]>([]);
    const [selectedRaspberryPis, setSelectedRaspberryPis] = useState<RaspberryPiDTO[]>([]);
    const [availableRooms, setAvailableRooms] = useState<RoomDTO[]>([]);
    const [selectedRooms, setSelectedRooms] = useState<RoomDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);
    const [reSync, setReSync] = useState<boolean>(false);

    /**
     * Reset form fields when the dialog is reopened
     */
    useEffect(() => {
        setSelectedCluster1(null);
        setSelectedCluster2(null);
        setName("");
        setSelectedNetwork(null);
        setPlaylist1(null);
        setPlaylist2(null);
        setSelectedRaspberryPis([]);
        setSelectedRooms([]);
        setAvailableRaspberryPis([]);
    }, [reSync]);

    /**
     * Fetch Raspberry Pis and Rooms once both clusters are selected
     */
    useEffect(() => {
        const fetchRoomsAndRaspberryPis = async () => {
            setLoading(true);
            if (!selectedCluster1) return;
            if (!selectedCluster2) return;

            try {
                const roomController = new RoomControllerApi();
                const raspberryController = new RaspberryPiControllerApi();

                const roomData1 = await roomController.getRoomByCluster({id: selectedCluster1.id!}, {withCredentials: true}).then(response => response.data);
                const roomData2 = await roomController.getRoomByCluster({id: selectedCluster2.id!}, {withCredentials: true}).then(response => response.data);

                const raspberryData1 = await raspberryController.getAllRaspberryPiByCluster({id: selectedCluster1.id!}, {withCredentials: true}).then((response) => response.data);
                const raspberryData2 = await raspberryController.getAllRaspberryPiByCluster({id: selectedCluster2.id!}, {withCredentials: true}).then((response) => response.data);

                setAvailableRaspberryPis([...raspberryData1, ...raspberryData2]);
                setAvailableRooms([...roomData1, ...roomData2]);

                console.log("Raspberry Pis:", raspberryData1);
                console.log("Rooms:", roomData1);
            } catch (error : any) {
                console.error("Error fetching raspberry pis and rooms " + error);
            } finally {
                setLoading(false);
            }
        }

        fetchRoomsAndRaspberryPis();
    }, [selectedCluster1, selectedCluster2]);

    /**
     * Cancel button handler: close dialog and reset state
     */
    const handleCancel = () => {
        setDialogVisibility(false);
        setReSync(!reSync);
    }

    /**
     * Save (merge) handler: performs auto or manual merge depending on optional fields
     */
    const handleSave = async () => {
        const clusterController = new ClusterControllerApi();

        if (!selectedCluster1) return;
        if (!selectedCluster2) return;

        if (!selectedNetwork || !name || !playlist1 || !playlist2 || !selectedRooms || !selectedRaspberryPis) {  // auto merging into cluster 1
            try {
                const clusterData = await clusterController.autoMergeClusters({id1: selectedCluster1.id!, id2: selectedCluster2.id!}).then(response => response.data);

                // update local state
                setClusters((prevClusters) => [
                    ...prevClusters.filter(
                        (cluster) => cluster.id !== selectedCluster1.id && cluster.id !== selectedCluster2.id
                    ),
                    clusterData,
                ]);

                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'success',
                        summary: 'Clusters Merged',
                        detail: `Clusters were merged successfully. The merged cluster is "${clusterData.name}"`,
                        life: 3000
                    });
                }

            } catch (error : any) {
                console.error("Error merging clusters " + error);

                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'error',
                        summary: 'Cluster Merge Failed',
                        detail: 'There was an error while merging the clusters.',
                        life: 3000
                    });
                }
            }
        } else {  // manual merge
            try {
                const mergedCluster : ClusterCreateDTO = {
                    name: name,
                    network: selectedNetwork.id,
                    playlist1: playlist1.id,
                    playlist2: playlist2.id,
                    raspberryPis: selectedRaspberryPis
                        .map((pi) => pi.id)
                        .filter((id): id is number => id !== undefined),
                    rooms: selectedRooms
                        .map((room) => room.id)
                        .filter((id): id is number => id !== undefined),
                }

                const clusterData = await clusterController.mergeClusters({id1: selectedCluster1.id!, id2: selectedCluster2.id!, clusterCreateDTO: mergedCluster}, {withCredentials: true}).then(response => response.data);

                // update local state
                setClusters((prevClusters) => [
                    ...prevClusters.filter(
                        (cluster) => cluster.id !== selectedCluster1.id && cluster.id !== selectedCluster2.id
                    ),
                    clusterData,
                ]);

                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'success',
                        summary: 'Clusters Merged',
                        detail: `Clusters were merged successfully. The merged cluster is "${clusterData.name}"`,
                        life: 3000
                    });
                }


            } catch (error : any) {
                console.error("Error merging clusters " + error);

                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'error',
                        summary: 'Cluster Merge Failed',
                        detail: 'There was an error while merging the clusters.',
                        life: 3000
                    });
                }
            }
        }

        setReSync(!reSync);
        setDialogVisibility(false);
    }

    /**
     * Footer buttons for the Dialog
     */
    const footer = (
        <div style={{ display: "flex", justifyContent: "space-between", width: "100%" }}>
            <Button label="Cancel" icon="pi pi-times" className="p-button-text" onClick={handleCancel} />
            <Button
                label="Merge"
                icon="pi pi-arrow-down-left-and-arrow-up-right-to-center"
                onClick={handleSave}
                autoFocus
                disabled={!selectedCluster1 || !selectedCluster2}
            />
        </div>
    );

    return (
        <>
            <Dialog
                header="Merge Clusters"
                visible={dialogVisibility}
                style={{ width: "90%", maxWidth: "500px" }}
                footer={footer}
                onHide={handleCancel}
                modal
            >
                {/* Dropdown to select cluster 1 to merge */}
                <div className="p-field" style={{ marginTop: "10px" }}>
                    <h3>Select Cluster 1</h3>
                    <Dropdown
                        id="network"
                        value={selectedCluster1}
                        options={clusters}
                        onChange={(e) => setSelectedCluster1(e.value)}
                        placeholder="Select Cluster"
                        className="w-full"
                        optionLabel="name"
                        emptyMessage="No existing clusters found. Please create a new cluster first."
                        filter
                    />
                </div>

                {/* Dropdown to select cluster 2 to merge */}
                <div className="p-field" style={{ marginTop: "10px" }}>
                    <h3>Select Cluster 2</h3>
                    <Dropdown
                        id="network"
                        value={selectedCluster2}
                        options={clusters}
                        onChange={(e) => setSelectedCluster2(e.value)}
                        placeholder="Select Cluster"
                        className="w-full"
                        optionLabel="name"
                        emptyMessage="No existing clusters found. Please create a new cluster first."
                        filter
                    />
                </div>

                {selectedCluster1 && selectedCluster2 && (
                    <>
                        {/* optional attributes */}
                        <hr />

                        <div className="p-field" style={{ marginTop: "10px" }}>
                            <p>Note: If you do not select any optional attributes (like network, playlists, rooms, or Raspberry Pis), an automatic merge will be performed, and the selected cluster 1 will be the target for the merge. This means that the information from cluster 2 will be merged into cluster 1 without additional customization.</p>
                        </div>

                        {/* Input field for merged cluster name */}
                        <div className="p-field">
                            <h3>Cluster name (optional)</h3>
                            <InputText
                                id="clusterName"
                                value={name}
                                placeholder="Cluster Name"
                                onChange={(e) => setName(e.target.value)}
                                autoFocus
                                style={{ width: "100%", marginBottom: "10px" }}
                            />
                        </div>

                        {/* Dropdown to select network */}
                        <div className="p-field" style={{ marginTop: "10px" }}>
                            <h3>Selected Network (optional) </h3>
                            <Dropdown
                                id="network"
                                value={selectedNetwork}
                                options={networks}
                                onChange={(e) => setSelectedNetwork(e.value)}
                                placeholder="Select network"
                                className="w-full"
                                optionLabel="name"
                                emptyMessage="Create a network first"
                                filter
                            />
                        </div>

                        {/* Dropdown to select playlist 1 */}
                        <div className="p-field" style={{ marginTop: "10px" }}>
                            <h3>Select default Playlist 1 (optional)</h3>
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
                            />
                        </div>

                        {/* Dropdown to select playlist 2 */}
                        <div className="p-field" style={{ marginTop: "10px" }}>
                            <h3>Select default Playlist 2 (optional)</h3>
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
                            />
                        </div>

                        {/* Dropdown to select rooms to merge */}
                        <div className="p-field" style={{ marginTop: "10px" }}>
                            <h3>Select Rooms (optional) </h3>
                            <MultiSelect
                                options={availableRooms}
                                value={selectedRooms}
                                onChange={(e) => setSelectedRooms(e.value)}
                                placeholder="Select Rooms"
                                className="w-full"
                                optionLabel="name"
                                filter
                                loading={loading}
                            />
                        </div>

                        {/* Dropdown to select raspberry pis to merge */}
                        <div className="p-field" style={{ marginTop: "10px" }}>
                            <h3>Select Raspberry Pis (optional) </h3>
                            <MultiSelect
                                options={availableRaspberryPis}
                                value={selectedRaspberryPis}
                                onChange={(e) => setSelectedRaspberryPis(e.value)}
                                placeholder="Select Raspberry Pis"
                                className="w-full"
                                optionLabel="generatedId"
                                filter
                                loading={loading}
                            />
                        </div>
                    </>
                )}

            </Dialog>

            <Toast ref={toastRef} />
        </>
    )
}

export default ClusterMergingDialog;