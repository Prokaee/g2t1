import React, {useEffect, useState} from 'react';
import DataTable from "../widgets/DataTable";
import {NetworkControllerApi, NetworkDTO} from "../../generated-skeleton-api";
import EditButton from "../user-management/EditButton";
import NetworkDialog from "./NetworkDialog";
import GroovyButton from "../widgets/GroovyButton";
import "../../styles/Network.css";
import {Button} from "primereact/button";
import "../../styles/Button.css"

interface NetworkTableProps {
}

const NetworkTable: React.FC<NetworkTableProps> = () => {
    const [networks, setNetworks] = useState<NetworkDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);
    const [dialogVisibility, setDialogVisibility] = useState<boolean>(false);
    const [selectedNetwork, setSelectedNetwork] = useState<NetworkDTO | null>(null);
    const [isNewNetwork, setIsNewNetwork] = useState<boolean>(false);

    /**
     * Fetch the list of networks on component mount
     */
    useEffect(() => {
        const fetchNetworks = async () => {
            try {
                setLoading(true);
                const networkController = new NetworkControllerApi();
                const networkData = await networkController.getNetworks({withCredentials: true}).then(response => response.data);
                console.log(networkData);
                setNetworks(networkData);
            } catch (err) {
                console.log(err);
            } finally {
                setLoading(false);
            }
        };

        fetchNetworks();
    }, []);

    return (
        <div className="network-table-wrapper">
            <DataTable
                header={[
                    {node: 'Network Name', hideWhenSmall: null},
                    {node: 'Amount Users', hideWhenSmall: 600},
                    {node: 'Action', hideWhenSmall: null},
                ]}
                data={networks.map((network) => [
                    network.name,
                    network.users?.length || 0,
                    <Button
                        key={`edit${network.id}`}
                        icon="pi pi-pencil"
                        onClick={() => {
                            setSelectedNetwork(network);
                            setIsNewNetwork(false);
                            setDialogVisibility(true);
                        }}
                        className="custom-button"
                        tooltip="Edit Network"
                    />
                ])}
                topLeft={
                    <GroovyButton
                        inner="+"
                        onClick={() => {
                            setIsNewNetwork(true);
                            setSelectedNetwork(null);
                            setDialogVisibility(true);
                        }}
                        style={{height: '25px'}}
                    />
                }
                filterable={true}
            />

            <NetworkDialog
                dialogVisibility={dialogVisibility}
                setDialogVisibility={setDialogVisibility}
                networks={networks}
                setNetworks={setNetworks}
                selectedNetwork={selectedNetwork}
                isNewNetwork={isNewNetwork}
            />
        </div>
    );
};

export default NetworkTable;