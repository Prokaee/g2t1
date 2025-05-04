import React, {useEffect, useRef, useState} from "react";
import {Dialog} from "primereact/dialog";
import {
    AdminControllerApi, EcoModeSettingsDTO, LocalTime,
    NetworkControllerApi,
    NetworkCreateDTO,
    NetworkDTO, NightModeSettingsDTO, SettingsControllerApi, TimedPlaybackDTO, UserxControllerApi,
    UserxDTO
} from "../../generated-skeleton-api";
import {Button} from "primereact/button";
import {InputText} from "primereact/inputtext";
import {DataTable} from "primereact/datatable";
import {Column} from "primereact/column";
import {MultiSelect} from "primereact/multiselect";
import {Toast} from "primereact/toast";
import ModeSettings from "../ModeSettings";
import {validateModes} from "../../utilities/modeValidation";

/** Props passed to the NetworkDialog component */
interface NetworkDialogProps {
    dialogVisibility: boolean;
    setDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    networks: NetworkDTO[];
    setNetworks: React.Dispatch<React.SetStateAction<NetworkDTO[]>>;
    selectedNetwork: NetworkDTO | null;
    isNewNetwork: boolean;
    isSysAdmin: boolean;
}

/**
 * Dialog component for creating or editing a network
 */
const NetworkDialog : React.FC<NetworkDialogProps> = ({
    dialogVisibility, setDialogVisibility, networks, setNetworks, selectedNetwork, isNewNetwork, isSysAdmin}) => {

    const toastRef = useRef<Toast>(null);

    const [name, setName] = useState<string>("");
    const [reSync, setReSync] = useState<boolean>(false);
    const [allUsers, setAllUsers] = useState<UserxDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);
    const [networkUsers, setNetworkUsers] = useState<UserxDTO[]>([]);
    const [selectedUsers, setSelectedUsers] = useState<UserxDTO[]>([]);
    const [nightMode, setNightMode] = useState<boolean>(false);
    const [startTime, setStartTime] = useState<string>("");
    const [endTime, setEndTime] = useState<string>("");
    const [ecoModeEnabled, setEcoModeEnabled] = useState<boolean>(false);
    const [timedPlaybackEnabled, setTimedPlaybackEnabled] = useState<boolean>(false);
    const [timedPlaybackStart, setTimedPlaybackStart] = useState<string>("");
    const [ecoModeTimeout, setEcoModeTimeout] = useState<string>("");

    /**
     * Sync network name and users based on selected network and creation mode and resets mode settings to default values
     */
    useEffect(() => {
        if (isNewNetwork) {
            setName("");
            setNetworkUsers([]);
            setSelectedUsers([]);
        } else if (selectedNetwork) {
            const networkName = selectedNetwork.name || "";
            setName(networkName);

            const matchedUsers = allUsers.filter(user =>
                selectedNetwork.users?.includes(user.id?.valueOf() as number)
            );
            setNetworkUsers(matchedUsers);
            setSelectedUsers(matchedUsers);
        }
        setNightMode(false);
        setStartTime("");
        setEndTime("");
        setEcoModeEnabled(false);
        setTimedPlaybackEnabled(false);
        setTimedPlaybackStart("");
        setEcoModeTimeout("");
    }, [selectedNetwork, isNewNetwork, allUsers, reSync]);

    /**
     * Fetch all existing users on component mount
     */
    useEffect(() => {
        const fetchAllUsers = async () => {
            setLoading(true);
            try {
                const adminController = new AdminControllerApi();
                const allUsersData = await adminController.getAllUsers({withCredentials: true}).then(response => response.data);
                console.log(allUsersData);
                setAllUsers(allUsersData);
            } catch (error: any) {
                console.error('Error fetching users:', error);
            } finally {
                setLoading(false);
            }
        }

        fetchAllUsers();
    }, []);


    /**
     * useEffect to fetch users associated with a network
     */
    useEffect(() => {
        const fetchUsersOfNetwork = async () => {
            setLoading(true);
            try {
                if (!selectedNetwork) return;
                if (!selectedNetwork.id) return;
                const userController = new UserxControllerApi();
                const userData = await userController.getUserByNetworkId({id: selectedNetwork.id}).then(response => response.data);
                setNetworkUsers(Array.from(userData));
            } catch (error: any) {
                console.error('Error fetching users of network:', error);
            } finally {
                setLoading(false);
            }
        }

        fetchUsersOfNetwork();
    }, [selectedNetwork, allUsers]);

    /**
     * Handles cancel action: closes dialog and resets name input
     */
    const handleCancel = () => {
        setDialogVisibility(false);
        setReSync(!reSync);
    }

    /**
     * Validates the network form before saving
     */
    const validate = (): boolean => {
        const hasNetAdmin = selectedUsers.some(user => user.roles?.includes("NET_ADMIN"));
        if (!hasNetAdmin) {
            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'warn',
                    summary: 'Validation Error',
                    detail: 'Please select at least one user with the role "NET_ADMIN".',
                    life: 3000
                });
            }
            return false;
        }
        return true;
    };

    /**
     * Handle saveRoom: create or update a network depending on isNewNetwork
     */
    const handleSave = async () => {
        if (!validate()) return;

        const networkController = new NetworkControllerApi();

        if (isNewNetwork) {
            // create a new network
            const newNetworkDTO: NetworkCreateDTO = {
                name: name,
                users: selectedUsers.map(user => user.id!)  // map selected users to their ids
            };
            try {
                console.log("create", newNetworkDTO);
                const newNetwork = await networkController
                    .createNetwork({ networkCreateDTO: newNetworkDTO },
                        {
                            headers: { "Content-Type": "application/json" },
                            withCredentials: true
                        })
                    .then((response) => response.data);

                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'success',
                        summary: 'Network Created',
                        detail: `Network "${newNetwork.name}" has been created successfully.`,
                        life: 3000
                    });
                }

                setNetworks([...networks, newNetwork]);
            } catch (error) {
                console.error("Error creating network:", error);
                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'error',
                        summary: 'Network Creation Failed',
                        detail: 'There was an error while creating the network.',
                        life: 3000
                    });
                }
            }
        } else {
            // Update existing network
            if (!selectedNetwork?.id) return;

            // validate mode settings
            if (!validateModes({
                nightMode,
                startTime,
                endTime,
                ecoModeEnabled,
                ecoModeTimeout,
                timedPlaybackEnabled,
                timedPlaybackStart,
                showToast: ({ summary, detail }) => {
                    toastRef.current?.show({ severity: 'warn', summary, detail, life: 3000 });
                }
            })) {
                return;
            }

            const updatedNetwork: NetworkDTO = {
                id: selectedNetwork.id,
                name: name,
                users: selectedUsers.map(user => user.id!)  // map selected users to their ids
            };

            try {
                const settingsController = new SettingsControllerApi();

                if (nightMode) {  // activate night mode
                    const updatedNightMode : NightModeSettingsDTO = {
                        startTime: startTime as LocalTime,
                        endTime: endTime as LocalTime
                    }
                    await networkController.activateNightMode({id: selectedNetwork.id!}, {withCredentials: true});
                    await settingsController.configureNightMode({id: selectedNetwork.id!, nightModeSettingsDTO: updatedNightMode}, {withCredentials: true});
                } else {  // deactivate night mode
                    await networkController.deactivateNightMode({id: selectedNetwork.id!}, {withCredentials: true});
                }

                if (ecoModeEnabled) {  // activate eco mode
                    const updatedEcoMode : EcoModeSettingsDTO = {
                        timeout: ecoModeTimeout as LocalTime,
                    }
                    await networkController.activateEcoMode({id: selectedNetwork.id!}, {withCredentials: true});
                    await settingsController.configureEcoMode({id: selectedNetwork.id!, ecoModeSettingsDTO: updatedEcoMode}, {withCredentials: true});
                } else {  // deactivate eco mode
                    await networkController.deactivateEcoMode({id: selectedNetwork.id!}, {withCredentials: true});
                }

                if (timedPlaybackEnabled) {  // activate timed playback
                    const newTimedPlayback : TimedPlaybackDTO = {
                        startTime: timedPlaybackStart as LocalTime,
                    }
                    await networkController.activateTimedPlayback({id: selectedNetwork.id!}, {withCredentials: true});
                    await settingsController.configureTimedPlayback({id: selectedNetwork.id!, timedPlaybackDTO: newTimedPlayback}, {withCredentials: true});
                } else {  // deactivate timed playback
                    await networkController.deactivateTimedPlayback({id: selectedNetwork.id!}, {withCredentials: true});
                }

                await networkController.updateNetwork({ id: selectedNetwork.id, networkDTO: updatedNetwork }, {withCredentials: true});

                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'success',
                        summary: 'Network Updated',
                        detail: `Network "${updatedNetwork.name}" has been updated successfully.`,
                        life: 3000
                    });
                }

                setNetworks(
                    networks.map((network) =>
                        network.id === selectedNetwork.id ? updatedNetwork : network
                    )
                );
            } catch (error) {
                console.error("Error updating network:", error);
                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'error',
                        summary: 'Network Update Failed',
                        detail: 'There was an error while updating the network.',
                        life: 3000
                    });
                }
            }
        }

        setDialogVisibility(false);
    };


    /**
     * Handle delete: remove a network
     */
    const handleDelete = async () => {
        if (!isSysAdmin) return;
        if (!selectedNetwork?.id) return;

        try {
            const networkName = selectedNetwork.name || "";
            const networkController = new NetworkControllerApi();
            await networkController.deleteNetwork({ id: selectedNetwork.id });

            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'info',
                    summary: 'Network Deleted',
                    detail: `Network "${networkName}" has been deleted successfully.`,
                    life: 3000
                });
            }

            setNetworks(networks.filter((network) => network.id !== selectedNetwork.id));
        } catch (error) {
            console.error("Error deleting playlist:", error);
            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'error',
                    summary: 'Network Deletion Failed',
                    detail: 'There was an error while deleting the network.',
                    life: 3000
                });
            }

        }

        setDialogVisibility(false);
    };

    /**
     * Footer buttons for the Dialog
     */
    const footer = (
        <div style={{ display: "flex", justifyContent: isNewNetwork ? "flex-end" : "space-between", width: "100%" }}>
            <Button label="Cancel" icon="pi pi-times" className="p-button-text" onClick={handleCancel} />
            {!isNewNetwork && isSysAdmin && (
                <Button label="Delete" icon="pi pi-trash" className="p-button-danger" onClick={handleDelete} />
            )}
            <Button
                label={isNewNetwork ? "Create" : "Save"}
                icon="pi pi-save"
                onClick={handleSave}
                disabled={!name}
                autoFocus
            />
        </div>
    );

    /**
     * Template for displaying user roles
     */
    const rolesBodyTemplate = (rowData: UserxDTO) => {
        if (!rowData.roles || rowData.roles.length === 0) return <span style={{ color: '#aaa' }}>No roles</span>;

        return (
            <div style={{ fontSize: '0.85rem', color: '#888' }}>
                {rowData.roles.join(', ')}
            </div>
        );
    };


    return (
        <>
            {/* Dialog for creating or editing network */}
            <Dialog
                header={isNewNetwork ? "Create New Network" : "Edit \"" + selectedNetwork?.name + "\"" }
                visible={dialogVisibility}
                style={{ width: "90%", maxWidth: "500px" }}
                footer={footer}
                onHide={handleCancel}
                modal
            >

                {!isNewNetwork && (
                    <div className="p-3 mt-4 text-sm text-yellow-800 bg-yellow-100 border border-yellow-300 rounded-lg">
                        <strong>Note:</strong> All mode settings are initialized with empty values.
                        If you click <strong>Save</strong>, any settings that have not been modified
                        will be stored as <code>null</code> or left with default values.
                        Please review all settings carefully before saving.
                    </div>
                )}

                {/* Input field for network name */}
                <div className="p-field">
                    <h3>Network name</h3>
                    <InputText
                        id="networkName"
                        value={name}
                        placeholder="Network Name"
                        onChange={(e) => setName(e.target.value)}
                        autoFocus
                        style={{ width: "100%", marginBottom: "10px" }}
                        disabled={!isSysAdmin}
                    />
                </div>

                {/* list of all users in network */}
                {!isNewNetwork && (
                    <div className="p-field" style={{ marginTop: "20px" }}>
                        <h3>Users in Network:</h3>
                        {networkUsers && networkUsers.length > 0 ? (
                            <DataTable value={networkUsers} tableStyle={{ minWidth: '100%' }} size="small" loading={loading}>
                                <Column field="firstName" header="First Name" />
                                <Column field="lastName" header="Last Name" />
                                <Column header="Roles" body={rolesBodyTemplate} />
                            </DataTable>
                        ) : (
                            <p>No users in this network.</p>
                        )}
                    </div>
                )}

                {/* multiselect to add/remove users of network */}
                <div className="p-field" >
                    <h3>Select users</h3>
                    <MultiSelect
                        value={selectedUsers}
                        options={allUsers}
                        onChange={(e) => setSelectedUsers(e.value)}
                        itemTemplate={(user) => (
                            <div>
                                <div><strong>{user.username}</strong></div>
                                <small style={{ color: '#888' }}>{user.roles?.join(', ')}</small>
                            </div>
                        )}
                        selectedItemTemplate={(user) => {
                            if (!user) return null;
                            return (
                                <div style={{ display: 'flex', alignItems: 'center' }}>
                                    <span>{user.username}</span>
                                    <small style={{ marginLeft: 5, color: '#aaa' }}>
                                        ({user.roles?.join(', ')})
                                    </small>
                                </div>
                            );
                        }}
                        placeholder="Select users"
                        display="chip"
                        loading={loading}
                        style={{ width: '100%', marginTop: '10px' }}
                        filter
                    />
                </div>

                {!isNewNetwork && (
                    <>
                        {/* displays current settings of network */}
                        <hr />
                        <h3>Settings</h3>

                        <ModeSettings
                            nightMode={nightMode}
                            setNightMode={setNightMode}
                            ecoModeEnabled={ecoModeEnabled}
                            setEcoModeEnabled={setEcoModeEnabled}
                            timedPlaybackEnabled={timedPlaybackEnabled}
                            setTimedPlaybackEnabled={setTimedPlaybackEnabled}
                            timedPlaybackStart={timedPlaybackStart}
                            setTimedPlaybackStart={setTimedPlaybackStart}
                            startTime={startTime}
                            setStartTime={setStartTime}
                            endTime={endTime}
                            setEndTime={setEndTime}
                            disabled={false}
                            input={true}
                            durationString={ecoModeTimeout}
                            setDurationString={setEcoModeTimeout}
                        />
                    </>
                )}

            </Dialog>

            <Toast ref={toastRef} />
        </>
    )
}

export default NetworkDialog;