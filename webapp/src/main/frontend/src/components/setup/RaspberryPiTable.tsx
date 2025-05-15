import React, {useEffect, useRef, useState} from 'react';
import '../../styles/Setup.css';
import DataTable from "../widgets/DataTable";
import {ClusterControllerApi, ClusterDTO, RaspberryPiControllerApi, RaspberryPiDTO} from "../../generated-skeleton-api";
import {useUser} from "../../Contexts/AuthenticatedUserContext";
import {Menu} from "primereact/menu";
import {Button} from "primereact/button";
import NewRaspberryPiDialog from "./NewRaspberryPiDialog";
import EditRaspberryPiDialog from "./EditRaspberryPiDialog";

interface RaspberryPiTableProps {
    swapTable: () => void;
}

const RaspberryPiTable = ({swapTable}: RaspberryPiTableProps) => {
    const {getCurrentUser} = useUser();
    const user = getCurrentUser();
    const currentUserId = user?.id;

    const menuRef = useRef<Menu>(null);
    const [newRaspberryPiDialogVisibility, setNewRaspberryPiDialogVisibility] = useState<boolean>(false);

    const [pis, setPis] = useState<RaspberryPiDTO[]>([]);
    const [clusters, setClusters] = useState<ClusterDTO[]>([]);

    const piApi = new RaspberryPiControllerApi();
    const clusterApi = new ClusterControllerApi();

    const [editPiDialogVisibility, setEditPiDialogVisibility] = useState<boolean>(false);
    const [currentPiToEdit, setCurrentPiToEdit] = useState<RaspberryPiDTO | null>(null);

    const openEditPiDialog = (raspberryPi: RaspberryPiDTO) => {
        setCurrentPiToEdit(raspberryPi);
        setEditPiDialogVisibility(true);
    };

    const fetchAllData = async () => {
        if (!currentUserId) {
            console.warn("fetchAllData: User ID not available. Data fetch skipped.");
            setPis([]);
            setClusters([]);
            return;
        }
        try {
            const clusterResponse = await clusterApi.getClustersByUser(
                {id: currentUserId},
                {withCredentials: true}
            );
            const fetchedClusters = clusterResponse.data || [];
            setClusters(fetchedClusters);

            const piFetchPromises = fetchedClusters.map(async (cluster) => {
                if (!cluster.id) {
                    return [];
                }
                try {
                    const piResponse = await piApi.getAllRaspberryPiByCluster(
                        {id: cluster.id},
                        {withCredentials: true}
                    );
                    return piResponse.data || [];
                } catch (error) {
                    console.error(`Error fetching Raspberry Pis for cluster ${cluster.id}:`, error);
                    return [];
                }
            });

            const pisArrays = await Promise.all(piFetchPromises);
            setPis(pisArrays.flat());

        } catch (error) {
            console.error("Error fetching data for RaspberryPiTable:", error);
            setPis([]);
            setClusters([]);
        }
    };

    useEffect(() => {
        if (!currentUserId) {
            console.warn("RaspberryPiTable: User ID not available on mount. Data fetch skipped.");
            setPis([]);
            setClusters([]);
            return;
        }
        fetchAllData();
    }, [currentUserId]);

    /**
     * Helper function to find the name of a cluster based on its ID.
     *
     * @param clusterId - The ID of the cluster to look up.
     * @returns The name of the cluster if found, or an empty string otherwise.
     */
    const findClusterName = (clusterId?: number): string => {
        if (clusterId === undefined || clusterId === null) {
            return '';
        }
        const cluster = clusters.find(c => c.id === clusterId);
        return cluster?.name ?? '';
    };

    const menu_items = [
        {
            label: 'View Sensor Stations',
            icon: 'pi pi-desktop',
            command: () => {
                swapTable();
            }
        },
        {
            label: 'Raspberry Pi',
            icon: 'pi pi-plus',
            command: () => {
                setNewRaspberryPiDialogVisibility(true);
            }
        }
    ];

    return (
        <div className="raspberry-pi-table-wrapper">
            <NewRaspberryPiDialog
                dialogVisibility={newRaspberryPiDialogVisibility}
                onHide={() => {
                    fetchAllData().then(r => {
                    });
                    setNewRaspberryPiDialogVisibility(false);
                }}
                availableClusters={clusters}
            />
            <EditRaspberryPiDialog
                dialogVisibility={editPiDialogVisibility}
                onHide={() => {
                    setEditPiDialogVisibility(false);
                    setCurrentPiToEdit(null);
                    fetchAllData();
                }}
                raspberryPiToEdit={currentPiToEdit}
                availableClusters={clusters}
            />
            <DataTable
                header={[
                    {node: "Raspberry Pi Id", hideWhenSmall: null, sortable: true},
                    {node: "Cluster", hideWhenSmall: null, sortable: true},
                    {node: "Amount Sensor-stations", hideWhenSmall: null, sortable: true, grow: 0.45},
                    {node: 'Actions', hideWhenSmall: null, grow: 0.45, disableFilter: true},
                ]}
                data={pis.map((pi) => [
                    pi.generatedId,
                    findClusterName(pi.cluster),
                    pi.sensorStations?.length || 0,
                    <Button
                        key={`edit${pi.id}`}
                        icon="pi pi-pencil"
                        onClick={() => {
                            openEditPiDialog(pi);
                        }}
                        className="custom-button"
                        tooltip="Edit Raspberry Pi"
                    />
                ])}
                filterable={true}
                topLeft={<>
                    <Menu model={menu_items} popup ref={menuRef}/>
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
                </>}
            />
        </div>
    );
};

export default RaspberryPiTable;