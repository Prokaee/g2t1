import {Card} from "primereact/card";
import {Button} from "primereact/button";
import {useEffect, useState} from "react";
import {NetworkControllerApi, NetworkDTO} from "../generated-skeleton-api";
import {Tooltip} from "primereact/tooltip";

const NetworkManagementComponent = () => {
    const [networks, setNetworks] = useState<NetworkDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);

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
            <Button
                icon="pi pi-plus"
                style={{ marginBottom: '10px' }}
                tooltip="Create new Network"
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
                        {/* TODO: might need to change buttons */}
                        <Button icon="pi pi-pencil" className="p-button-secondary" tooltip="Edit Network" />
                    </Card>
                </div>

            ))}

        </Card>
    )
}

export default NetworkManagementComponent;