import {useEffect, useState} from "react";
import {ClusterControllerApi, ClusterDTO, PlaylistControllerApi, PlaylistDTO} from "../../generated-skeleton-api";
import ClusterDialog from "./ClusterDialog";
import DataTable from "../widgets/DataTable";
import EditButton from "../user-management/EditButton";
import GroovyButton from "../widgets/GroovyButton";

const ClusterTable = () => {

    const [clusters, setClusters] = useState<ClusterDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);
    const [dialogVisibility, setDialogVisibility] = useState<boolean>(false);
    const [isNewCluster, setIsNewCluster] = useState<boolean>(false);
    const [selectedCluster, setSelectedCluster] = useState<ClusterDTO | null>(null);
    const [playlists, setPlaylists] = useState<PlaylistDTO[]>([]);

    /**
     * Fetch all clusters from the API on component mount
     */
    useEffect(() => {
        const fetchClusters = async () => {
            setLoading(true);
            try {
                const clusterController = new ClusterControllerApi();
                const clusterData = await clusterController.getAllClusters({withCredentials: true}).then(response => response.data);
                setClusters(clusterData);
                console.log("Clusters ", clusters);
            } catch (error : any) {
                console.log("error fetching custers " + error);
            } finally {
                setLoading(false);
            }
        }

        fetchClusters();
    }, []);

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

    const findPlaylistName = (playlistId?: number) => {
        if (!playlistId) return '';
        const playlist = playlists.find(p => p.id === playlistId);
        return playlist ? playlist.title ?? '' : '';
    };

    return (
        <div className="cluster-table-wrapper">
            <DataTable
                header={[
                    { node: 'Cluster Name', hideWhenSmall: null},
                    {node: 'Playlist 1', hideWhenSmall: 800},
                    {node: 'Playlist 2', hideWhenSmall: 800},
                    { node: 'Action', hideWhenSmall: null},
                ]}
                data={clusters.map((cluster) => [
                    cluster.name,
                    findPlaylistName(cluster.playlist1),
                    findPlaylistName(cluster.playlist2),
                    <EditButton key={cluster.id} onClick={() => {
                        setSelectedCluster(cluster);
                        setIsNewCluster(false);
                        setDialogVisibility(true);
                    }} />,
                ])}
                topLeft={
                    <GroovyButton
                        inner="+"
                        onClick={() => {
                            setSelectedCluster(null);
                            setIsNewCluster(true);
                            setDialogVisibility(true);
                        }}
                        style={{ height: '25px'}}
                    />
                }
                filterable={true}
            />

            {/* Cluster dialog for creating/editing clusters */}
            <ClusterDialog
                dialogVisibility={dialogVisibility}
                setDialogVisibility={setDialogVisibility}
                clusters={clusters}
                setClusters={setClusters}
                selectedCluster={selectedCluster}
                isNewCluster={isNewCluster}
                playlists={playlists}
                setPlaylists={setPlaylists}
            />

        </div>
    )
}

export default ClusterTable;