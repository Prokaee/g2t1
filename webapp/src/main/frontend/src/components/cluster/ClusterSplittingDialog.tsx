import {
    ClusterControllerApi, ClusterCreateDTO,
    ClusterDTO,
    NetworkDTO,
    PlaylistDTO, RaspberryPiControllerApi,
    RaspberryPiDTO,
    RoomControllerApi,
    RoomDTO
} from "../../generated-skeleton-api";
import React, {useEffect, useRef, useState} from "react";
import {Dialog} from "primereact/dialog";
import {Toast} from "primereact/toast";
import {Button} from "primereact/button";
import {Dropdown} from "primereact/dropdown";
import {InputText} from "primereact/inputtext";
import {MultiSelect} from "primereact/multiselect";

interface ClusterSplittingDialog {
    clusters: ClusterDTO[];
    setClusters: React.Dispatch<React.SetStateAction<ClusterDTO[]>>;
    dialogVisibility: boolean;
    setDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    networks: NetworkDTO[];
    playlists: PlaylistDTO[];
}

const ClusterSplittingDialog : React.FC<ClusterSplittingDialog> = ({
    clusters, setClusters, dialogVisibility, setDialogVisibility, networks, playlists}) => {

    const toastRef = useRef<Toast>(null);

    const [selectedCluster, setSelectedCluster] = useState<ClusterDTO | null>(null);
    const [reSync, setReSync] = useState<boolean>(false);
    const [name, setName] = useState<string>("");
    const [playlist1, setPlaylist1] = useState<PlaylistDTO | null>(null);
    const [playlist2, setPlaylist2] = useState<PlaylistDTO | null>(null);
    const [selectedRaspberryPis, setSelectedRaspberryPis] = useState<RaspberryPiDTO[]>([]);
    const [availableRaspberryPis, setAvailableRaspberryPis] = useState<RaspberryPiDTO[]>([]);
    const [selectedRooms, setSelectedRooms] = useState<RoomDTO[]>([]);
    const [availableRooms, setAvailableRooms] = useState<RoomDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);

    /**
     * Reset form fields when the dialog is reopened
     */
    useEffect(() => {
        setSelectedCluster(null);
        setName("");
        setPlaylist1(null);
        setPlaylist2(null);
        setSelectedRaspberryPis([]);
        setSelectedRooms([]);
    }, [reSync]);

    /**
     * Fetch rooms and Raspberry Pis available in the selected cluster
     */
    useEffect(() => {
        const fetchRoomsandRaspberryPis = async () => {
            try {
                setLoading(true);
                if (!selectedCluster) return;

                const roomController = new RoomControllerApi();
                const raspberryController = new RaspberryPiControllerApi();

                const roomData = await roomController.getRoomByCluster({id: selectedCluster.id!}, {withCredentials: true}).then(response => response.data);
                const raspberryData = await raspberryController.getAllRaspberryPiByCluster({id: selectedCluster.id!}, {withCredentials: true}).then((response) => response.data);

                setAvailableRooms(roomData);
                setAvailableRaspberryPis(raspberryData);

                console.log("Raspberry Pis:", raspberryData);
                console.log("Rooms:", roomData);
            } catch (error : any) {
                console.error("Error fetching raspberry pis and rooms " + error);
            } finally {
                setLoading(false);
            }
        }

        fetchRoomsandRaspberryPis();
    }, [selectedCluster]);

    /**
     * Close dialog and reset form
     */
    const handleCancel = () => {
        setDialogVisibility(false);
        setReSync(!reSync);
    }

    /**
     * Save handler – triggers cluster split request
     */
    const handleSave = async () => {
        const clusterController = new ClusterControllerApi();

        if (!selectedCluster) return;
        if (!name || !playlist1 || !playlist2 || !selectedRooms || !selectedRaspberryPis) return;

        try {
            const newCluster : ClusterCreateDTO = {
                name: name,
                playlist1: playlist1.id,
                playlist2: playlist2.id,
                raspberryPis: selectedRaspberryPis
                    .map((pi) => pi.id)
                    .filter((id): id is number => id !== undefined),
                rooms: selectedRooms
                    .map((room) => room.id)
                    .filter((id): id is number => id !== undefined),
                network: selectedCluster.network,
            }

            const clusterData =  await clusterController.splitCluster({id: selectedCluster.id!, clusterCreateDTO: newCluster}).then(response => response.data);

            // update local state
            // CRITICAL: tell backend to return the newly created cluster
            setClusters(prevClusters => prevClusters.map(c => {
                if (c.id === selectedCluster.id) {
                    return {
                        ...c,
                        rooms: c.rooms?.filter(roomId => !selectedRooms.some(selected => selected.id === roomId)) ?? [],
                        raspberryPis: c.raspberryPis?.filter(piId => !selectedRaspberryPis.some(selected => selected.id === piId)) ?? [],
                    };
                }
                return c;
            }).concat(clusterData));

            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'success',
                    summary: 'Clusters Split',
                    detail: `Clusters were splitted successfully. The new cluster is "${clusterData.name}"`,
                    life: 3000
                });
            }
        } catch (error : any) {
            console.error("Error splitting cluster " + error);

            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'error',
                    summary: 'Cluster Split Failed',
                    detail: 'There was an error while splitting the clusters.',
                    life: 3000
                });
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
                label="Split"
                icon='pi pi-arrow-up-right-and-arrow-down-left-from-center'
                onClick={handleSave}
                autoFocus
                disabled={!selectedCluster || !name || !playlist1 || !playlist2 }
            />
        </div>
    );

    return (
        <>
            <Dialog
                header="Split Clusters"
                visible={dialogVisibility}
                style={{ width: "90%", maxWidth: "500px" }}
                footer={footer}
                onHide={handleCancel}
                modal
            >
                {/* Dropdown to select cluster to split */}
                <div className="p-field" style={{ marginTop: "10px" }}>
                    <h3>Select Cluster 1</h3>
                    <Dropdown
                        id="clusters"
                        value={selectedCluster}
                        options={clusters}
                        onChange={(e) => setSelectedCluster(e.value)}
                        placeholder="Select Cluster"
                        className="w-full"
                        optionLabel="name"
                        emptyMessage="No existing clusters found. Please create a new cluster first."
                        filter
                    />
                </div>

                {/* various input fields */}
                {selectedCluster && (
                    <>
                        <div className="p-field" style={{ marginTop: "10px" }}>
                            <p>
                                You are creating a new cluster from <strong>{selectedCluster.name}</strong>.
                                Select a name, playlists, rooms and raspberry pis for the new cluster.
                                The original cluster will keep all unselected rooms and playlists.
                            </p>
                        </div>

                        {/* Input field for cluster name */}
                        <div className="p-field">
                            <h3>New Cluster name</h3>
                            <InputText
                                id="clusterName"
                                value={name}
                                placeholder="Cluster Name"
                                onChange={(e) => setName(e.target.value)}
                                autoFocus
                                style={{ width: "100%", marginBottom: "10px" }}
                            />
                        </div>

                        {/* CRITICAL: assumption, splitted cluster is in the same network as before */}

                        {/* Dropdown to select playlist 1 */}
                        <div className="p-field" style={{ marginTop: "10px" }}>
                            <h3>Select default Playlist 1</h3>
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
                            <h3>Select default Playlist 2</h3>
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

                        {/* Dropdown to select rooms  */}
                        <div className="p-field" style={{ marginTop: "10px" }}>
                            <h3>Select Rooms </h3>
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

                        {/* Dropdown to select raspberry pis  */}
                        <div className="p-field" style={{ marginTop: "10px" }}>
                            <h3>Select Raspberry Pis </h3>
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

export default ClusterSplittingDialog;