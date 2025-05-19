import React, {useEffect, useRef, useState} from "react";
import {
    ClusterControllerApi,
    ClusterDTO,
    NetworkControllerApi, NetworkDTO,
    PlaylistControllerApi,
    PlaylistDTO, UserxRole
} from "../../generated-skeleton-api";
import ClusterDialog from "./ClusterDialog";
import DataTable from "../widgets/DataTable";
import {useUser} from "../../Contexts/AuthenticatedUserContext";
import {Menu} from "primereact/menu";
import {Button} from "primereact/button";
import ClusterMergingDialog from "./ClusterMergingDialog";
import ClusterSplittingDialog from "./ClusterSplittingDialog";
import "../../styles/Button.css"
import NightModeSettings from "../NightModeSettings";
import EcoModeSettings from "../EcoModeSettings";
import TimedPlaybackSettings from "../TimedPlaybackSettings";

const isAdmin = (roles: UserxRole[]): boolean => {
    return roles.some(role => {
        switch (role) {
            case UserxRole.SYSTEM_ADMIN:
                return true;
            default:
                return false;
        }
    });
};

const ClusterTable = () => {

    const [clusters, setClusters] = useState<ClusterDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);
    const [editDialogVisibility, setEditDialogVisibility] = useState<boolean>(false);
    const [mergeDialogVisibility, setMergeDialogVisibility] = useState<boolean>(false);
    const [splitDialogVisibility, setSplitDialogVisibility] = useState<boolean>(false);
    const [isNewCluster, setIsNewCluster] = useState<boolean>(false);
    const [selectedCluster, setSelectedCluster] = useState<ClusterDTO | null>(null);
    const [playlists, setPlaylists] = useState<PlaylistDTO[]>([]);
    const [availableNetworks, setAvailableNetworks] = useState<NetworkDTO[]>([]);
    const [nightModeDialogVisibility, setNightModeDialogVisibility] = useState<boolean>(false);
    const [ecoModeDialogVisibility, setEcoModeDialogVisibility] = useState<boolean>(false);
    const [timedPlaybackDialogVisibility, setTimedPlaybackDialogVisibility] = useState<boolean>(false);

    const menuRef = useRef<Menu>(null);

    // Get the current user from the context
    const { getCurrentUser } = useUser();
    const user = getCurrentUser();


    /**
     * Fetch all clusters from the API on component mount
     */
    useEffect(() => {
        const fetchClusters = async () => {
            setLoading(true);
            try {
                const clusterController = new ClusterControllerApi();
                if (user.roles?.some(role => role === "SYSTEM_ADMIN")) {  // SYSTEM_ADMIN gets all clusters
                    const clusterData = await clusterController.getAllClusters({withCredentials: true}).then(response => response.data);
                    setClusters(clusterData);
                } else {
                    const clusterData = await clusterController.getClustersByUser({id: user.id!}, {withCredentials: true}).then(response => response.data);
                    setClusters(clusterData);
                }

                console.log("Clusters ", clusters);
            } catch (error : any) {
                console.log("error fetching clusters " + error);
            } finally {
                setLoading(false);
            }
        }

        fetchClusters();
    }, []);

    /**
     * Fetch available networks from the backend.
     */
    useEffect(() => {
        const fetchAvailableNetworks = async () => {
            setLoading(true);
            try {
                const networkController = new NetworkControllerApi();
                if (user.roles?.some(role => role === "SYSTEM_ADMIN")) {  // SYSTEM_ADMIN gets all networks
                    const networkData = await networkController.getNetworks({withCredentials: true}).then(response => response.data);
                    setAvailableNetworks(networkData)
                } else {
                    const networkData = await networkController.getNetworksOfUser({withCredentials: true}).then(response => response.data);
                    setAvailableNetworks(networkData);
                }

            } catch (error : any) {
                console.error("Error fetching networks " + error);
            } finally {
                setLoading(false);
            }
        }

        fetchAvailableNetworks();
    }, []);


    /**
     * Fetch available playlists from the backend.
     */
    useEffect(() => {
        const fetchPlaylists = async () => {
            setLoading(true);
            try {
                const playlistController = new PlaylistControllerApi();
                const playlistData = await playlistController.getVisiblePlaylists({withCredentials: true}).then(response => response.data);
                setPlaylists(playlistData);
            } catch (error : any) {
                console.error("Error fetching playlists" + error);
            } finally {
                setLoading(false);
            }
        }

        fetchPlaylists();
    }, []);

    /**
     * Helper function to find the name of a playlist based on its ID.
     * @param playlistId - The ID of the playlist.
     * @returns The playlist name, or an empty string if not found.
     */
    const findPlaylistName = (playlistId?: number) => {
        if (!playlistId) return '';
        const playlist = playlists.find(p => p.id === playlistId);
        return playlist ? playlist.title ?? '' : '';
    };

    /**
     * Menu items for creating a new cluster, merging clusters, and splitting clusters.
     */
    const items = [
        {
            label: 'New cluster',
            icon: 'pi pi-plus',
            command: () => {
                setSelectedCluster(null);
                setIsNewCluster(true);
                setEditDialogVisibility(true);
            }
        },
        {
            label: 'Merge',
            icon: 'pi pi-arrow-down-left-and-arrow-up-right-to-center',
            command: () => {
                setMergeDialogVisibility(true);
            }
        },
        {
            label: 'Split',
            icon: 'pi pi-arrow-up-right-and-arrow-down-left-from-center',
            command: () => {
                setSplitDialogVisibility(true);
            }
        }
    ];

    return (
        <div className="cluster-table-wrapper">
            <DataTable
                header={[
                    { node: 'Cluster Name', hideWhenSmall: null, sortable: true},
                    { node: 'Playlist 1', hideWhenSmall: 800, sortable: true},
                    { node: 'Playlist 2', hideWhenSmall: 800, sortable: true},
                    { node: 'Actions', hideWhenSmall: null, disableFilter: true, grow: 0.5},
                ]}
                data={clusters.map((cluster) => [
                    cluster.name,
                    findPlaylistName(cluster.playlist1),
                    findPlaylistName(cluster.playlist2),
                    <>
                        <Button
                            key={`edit${cluster.id}`}
                            icon="pi pi-pencil"
                            onClick={() => {
                                setSelectedCluster(cluster);
                                setIsNewCluster(false);
                                setEditDialogVisibility(true);
                            }}
                            className="custom-button"
                            tooltip="Edit Cluster"
                        />
                        <Button
                            key={`nightMode-${cluster.id}`}
                            icon="pi pi-moon"
                            className="custom-button"
                            tooltip="Night Mode"
                            onClick={() => {
                                setSelectedCluster(cluster);
                                setNightModeDialogVisibility(true);
                            }}
                        />
                        <Button
                            key={`ecoMode-${cluster.id}`}
                            icon="pi pi-bolt"
                            className="custom-button"
                            tooltip="Eco Mode"
                            onClick={() => {
                                setSelectedCluster(cluster);
                                setEcoModeDialogVisibility(true);
                            }}
                        />
                        <Button
                            key={`timedPlayback-${cluster.id}`}
                            icon="pi pi-clock"
                            className="custom-button"
                            tooltip="Timed Playback"
                            onClick={() => {
                                setSelectedCluster(cluster);
                                setTimedPlaybackDialogVisibility(true);
                            }}
                        />
                    </>
                ])}
                topLeft={
                    <>
                        <Menu model={items} popup ref={menuRef} />
                        <Button
                            icon="pi pi-ellipsis-v"
                            className="custom-button"
                            onClick={(event) => menuRef.current?.toggle(event)}
                            style={{
                                backgroundColor: 'white',
                                borderColor: '#ddd',
                                color: '#333',
                                padding: '8px',
                                width: '40px',
                                height: '40px',
                                borderRadius: '4px',
                            }}
                        />
                    </>
                }
                filterable={true}
            />

            {/* Cluster dialog for creating/editing clusters */}
            <ClusterDialog
                dialogVisibility={editDialogVisibility}
                setDialogVisibility={setEditDialogVisibility}
                clusters={clusters}
                setClusters={setClusters}
                selectedCluster={selectedCluster}
                isNewCluster={isNewCluster}
                playlists={playlists}
                user={user}
                availableNetworks={availableNetworks}
                setAvailableNetworks={setAvailableNetworks}
            />

            {/* dialog for merging clusters */}
            <ClusterMergingDialog
                clusters={clusters}
                dialogVisibility={mergeDialogVisibility}
                setDialogVisibility={setMergeDialogVisibility}
                networks={availableNetworks}
                playlists={playlists}
                setClusters={setClusters}
            />

            {/* dialog for splitting clusters */}
            <ClusterSplittingDialog
                clusters={clusters}
                setClusters={setClusters}
                dialogVisibility={splitDialogVisibility}
                setDialogVisibility={setSplitDialogVisibility}
                networks={availableNetworks}
                playlists={playlists}
                />

            {/* Dialog for Night mode settings */}
            {selectedCluster && (
                <NightModeSettings
                    dialogVisibility={nightModeDialogVisibility}
                    setDialogVisibility={setNightModeDialogVisibility}
                    cluster={selectedCluster}
                />
            )}

            {/* Dialog for EcoMode settings */}
            {selectedCluster && (
                <EcoModeSettings
                    dialogVisibility={ecoModeDialogVisibility}
                    setDialogVisibility={setEcoModeDialogVisibility}
                    cluster={selectedCluster}
                />
            )}

            {/* Dialog for timed Playback */}
            {selectedCluster && (
                <TimedPlaybackSettings
                    dialogVisibility={timedPlaybackDialogVisibility}
                    setDialogVisibility={setTimedPlaybackDialogVisibility}
                    cluster={selectedCluster}
                />
            )}
        </div>
    )
}

export default ClusterTable;