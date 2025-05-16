import React, {useEffect, useRef, useState} from "react";
import DataTable from "../widgets/DataTable";
import "../../styles/Playback.css"
import {useUser} from "../../Contexts/AuthenticatedUserContext";
import {Toast} from "primereact/toast";
import {ClusterControllerApi, ClusterDTO} from "../../generated-skeleton-api";

interface PlaybackTableProps {

}

const PlaybackTable: React.FC<PlaybackTableProps> = ({}) => {
    // Get the current user from the context
    const { getCurrentUser } = useUser();
    const user = getCurrentUser();

    // Refs for toast and menu
    const toastRef = useRef<Toast>(null);

    const [clusters, setClusters] = useState<ClusterDTO[]>([]);

    useEffect(() => {
        const fetchData = async () => {
            try {
                const clusterController = new ClusterControllerApi();

                const clusterData = await clusterController.getClustersByUser({id: user.id!}, {withCredentials: true}).then(response => response.data);
                setClusters(clusterData);
            } catch (error: any) {
                console.error(error);
            }
        };
        fetchData().then(r => {});
    }, []);


    return (
        <div className="playback-table-wrapper">
            <DataTable
                header={[
                    {node: 'Cluster', hideWhenSmall: null, sortable: true},
                    {node: 'Current Playlist', hideWhenSmall: null, sortable: true},
                    {node: 'Current Song', hideWhenSmall: null, sortable: true},
                    {node: 'State', hideWhenSmall: null, sortable: true},
                    {node: 'Action', hideWhenSmall: null, disableFilter: true, grow: 0.5},
                ]}
                data={clusters.map((cluster) => [
                    cluster.name,
                    "PLACEHOLDER",
                    "PLACEHOLDER",
                    "PLACEHOLDER",
                    "PLACEHOLDER",
                ])}
            />
        </div>
    )
}

export default PlaybackTable;