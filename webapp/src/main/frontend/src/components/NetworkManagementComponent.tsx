import {Card} from "primereact/card";
import {Button} from "primereact/button";
import {useEffect, useState} from "react";
import {NetworkControllerApi, NetworkDTO} from "../generated-skeleton-api";
import {Tooltip} from "primereact/tooltip";
import NetworkDialog from "./NetworkDialog";

const NetworkManagementComponent = () => {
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
        <Card title="Network Overview" className="m-4" style={{ height: 'auto'}}>

            {/* Button to open dialog for creating a new network */}
            <Button
                icon="pi pi-plus"
                style={{ marginBottom: '10px' }}
                tooltip="Create new Network"
                onClick={() => {
                    setIsNewNetwork(true);
                    setSelectedNetwork(null);
                    setDialogVisibility(true);
                }
                }
            />

            {/* Dialog for creating/editing a network */}
            <NetworkDialog
                dialogVisibility={dialogVisibility}
                setDialogVisibility={setDialogVisibility}
                networks={networks}
                setNetworks={setNetworks}
                selectedNetwork={selectedNetwork}
                isNewNetwork={isNewNetwork}
            />

            {/* Loop over network to display information as cards */}
            {networks.map(network => (
                <div key={network.id} className="p-col-12 p-md-4 p-lg-3">
                    <Card
                        title={
                            <div className="p-d-flex p-ai-center">
                                <span className="p-mr-2">{network.name}  </span>
                            </div>
                        }
                        style={{ width: '100%', marginBottom: '2rem', height: 'auto' }}
                    >
                        {/* Edit button for a specific network */}
                        <Button icon="pi pi-pencil" className="p-button-secondary" tooltip="Edit Network" onClick={() => {
                            setSelectedNetwork(network);
                            setIsNewNetwork(false);
                            setDialogVisibility(true);
                        }} />
                    </Card>
                </div>

            ))}

        </Card>
    )
}

export default NetworkManagementComponent;