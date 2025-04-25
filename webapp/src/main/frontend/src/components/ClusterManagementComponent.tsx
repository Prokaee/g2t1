import {Card} from "primereact/card";
import {Button} from "primereact/button";
import {useEffect, useState} from "react";
import {ClusterControllerApi, ClusterDTO} from "../generated-skeleton-api";
import ClusterDialog from "./ClusterDialog";

const ClusterManagementComponent = () => {

    const [clusters, setClusters] = useState<ClusterDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);
    const [dialogVisibility, setDialogVisibility] = useState<boolean>(false);
    const [isNewCluster, setIsNewCluster] = useState<boolean>(false);
    const [selectedCluster, setSelectedCluster] = useState<ClusterDTO | null>(null);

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

    return (
        <Card title="Cluster Management" className="m-4" style={{ height: 'auto'}}>
            {/* Button to create new cluster */}
            <Button
                icon="pi pi-plus"
                style={{ marginBottom: '10px' }}
                tooltip="Create New Room"
                onClick={() => {
                    setIsNewCluster(true);
                    setSelectedCluster(null);
                    setDialogVisibility(true);
                }
                }
            />

            {/* Cluster dialog for creating/editing clusters */}
            <ClusterDialog
                dialogVisibility={dialogVisibility}
                setDialogVisibility={setDialogVisibility}
                clusters={clusters}
                setClusters={setClusters}
                selectedCluster={selectedCluster}
                isNewCluster={isNewCluster}
            />

            {/* Loop over all clusters to display info as cards */}
            {clusters.map(cluster => (
                <div key={cluster.id} className="p-col-12 p-md-4 p-lg-3">
                    <Card
                        title={
                            <div className="p-d-flex p-ai-center">
                                <span className="p-mr-2">{cluster.name}  </span>
                            </div>
                        }
                        style={{ width: '100%', marginBottom: '2rem', height: 'auto' }}
                    >
                        {/* TODO: might need to change buttons */}
                        <Button
                            icon="pi pi-pencil"
                            className="p-button-secondary"
                            tooltip="Edit Building"
                            onClick={() => {
                                setSelectedCluster(cluster);
                                setIsNewCluster(false);
                                setDialogVisibility(true);
                            }}
                        />
                    </Card>
                </div>
            ))}
        </Card>
    )
}

export default ClusterManagementComponent;