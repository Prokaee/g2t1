import React, {useEffect, useState} from 'react';
import DataTable from "../widgets/DataTable";
import {NetworkControllerApi, NetworkDTO, UserxRole} from "../../generated-skeleton-api";
import NetworkDialog from "./NetworkDialog";
import GroovyButton from "../widgets/GroovyButton";
import "../../styles/Network.css";
import {Button} from "primereact/button";
import "../../styles/Button.css"
import {useUser} from "../../Contexts/AuthenticatedUserContext";
import NightModeSettings from "../NightModeSettings";
import EcoModeSettings from "../EcoModeSettings";
import TimedPlaybackSettings from "../TimedPlaybackSettings";

interface NetworkTableProps {
}

const NetworkTable: React.FC<NetworkTableProps> = () => {
    const [networks, setNetworks] = useState<NetworkDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);
    const [dialogVisibility, setDialogVisibility] = useState<boolean>(false);
    const [selectedNetwork, setSelectedNetwork] = useState<NetworkDTO | null>(null);
    const [isNewNetwork, setIsNewNetwork] = useState<boolean>(false);
    const [isSysAdmin, setIsSysAdmin] = useState<boolean>(false);
    const [nightModeDialogVisibility, setNightModeDialogVisibility] = useState<boolean>(false);
    const [ecoModeDialogVisibility, setEcoModeDialogVisibility] = useState<boolean>(false);
    const [timedPlaybackDialogVisibility, setTimedPlaybackDialogVisibility] = useState<boolean>(false);

    // gets current user from context
    const { getCurrentUser } = useUser();
    const user = getCurrentUser();

    /**
     * Fetch the list of networks on component mount
     */
    useEffect(() => {
        const fetchNetworks = async () => {
            try {
                setLoading(true);
                const networkController = new NetworkControllerApi();

                // if user is system admin fetch all networks
                if (user.roles?.some((r) => r === UserxRole.SYSTEM_ADMIN)) {
                    setIsSysAdmin(true);
                    const networkData = await networkController.getNetworks({withCredentials: true}).then(response => response.data);
                    setNetworks(networkData);
                } else {  // if user is net admin fetch available networks
                    setIsSysAdmin(false);
                    const networkData = await networkController.getNetworksOfUser({withCredentials: true}).then(response => response.data);
                    setNetworks(networkData);
                }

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
                    {node: 'Network Name', hideWhenSmall: null, sortable: true},
                    {node: 'Amount Users', hideWhenSmall: 600, sortable: true},
                    {node: 'Action', hideWhenSmall: null, disableFilter: true, grow: 0.5, center_items: true},
                ]}
                data={networks.map((network) => [
                    network.name,
                    network.users?.length || 0,
                    <>
                        <Button
                            key={`edit${network.id}`}
                            icon="pi pi-pencil"
                            onClick={() => {
                                setSelectedNetwork(network);
                                setIsNewNetwork(false);
                                setDialogVisibility(true);
                            }}
                            className="list-button"
                            tooltip="Edit Network"
                        />
                        <Button
                            key={`nightMode-${network.id}`}
                            icon="pi pi-moon"
                            className="list-button"
                            tooltip="Night Mode"
                            onClick={() => {
                                setSelectedNetwork(network);
                                setNightModeDialogVisibility(true);
                            }}
                        />
                        <Button
                            key={`ecoMode-${network.id}`}
                            icon="pi pi-bolt"
                            className="list-button"
                            tooltip="Eco Mode"
                            onClick={() => {
                                setSelectedNetwork(network);
                                setEcoModeDialogVisibility(true);
                            }}
                        />
                        <Button
                            key={`timedPlayback-${network.id}`}
                            icon="pi pi-clock"
                            className="list-button"
                            tooltip="Timed Playback"
                            onClick={() => {
                                setSelectedNetwork(network);
                                setTimedPlaybackDialogVisibility(true);
                            }}
                        />
                    </>
                ])}
                topLeft={
                    isSysAdmin && (
                        <GroovyButton
                            inner="+"
                            onClick={() => {
                                setIsNewNetwork(true);
                                setSelectedNetwork(null);
                                setDialogVisibility(true);
                            }}
                            style={{height: '25px'}}
                        />
                    )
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
                isSysAdmin={isSysAdmin}
            />

            {/* Dialog for Night mode settings */}
            {selectedNetwork && (
                <NightModeSettings
                    dialogVisibility={nightModeDialogVisibility}
                    setDialogVisibility={setNightModeDialogVisibility}
                    network={selectedNetwork}
                />
            )}

            {/* Dialog for EcoMode settings */}
            {selectedNetwork && (
                <EcoModeSettings
                    dialogVisibility={ecoModeDialogVisibility}
                    setDialogVisibility={setEcoModeDialogVisibility}
                    network={selectedNetwork}
                />
            )}

            {/* Dialog for timed Playback */}
            {selectedNetwork && (
                <TimedPlaybackSettings
                    dialogVisibility={timedPlaybackDialogVisibility}
                    setDialogVisibility={setTimedPlaybackDialogVisibility}
                    network={selectedNetwork}
                />
            )}
        </div>
    );
};

export default NetworkTable;