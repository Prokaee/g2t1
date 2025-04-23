import React, {useEffect, useState} from "react";
import {Dialog} from "primereact/dialog";
import {
    AdminControllerApi,
    NetworkControllerApi,
    NetworkCreateDTO,
    NetworkDTO,
    UserxDTO
} from "../generated-skeleton-api";
import {Button} from "primereact/button";
import {InputText} from "primereact/inputtext";
import {DataTable} from "primereact/datatable";
import {Column} from "primereact/column";
import {MultiSelect} from "primereact/multiselect";

/** Props passed to the NetworkDialog component */
interface NetworkDialogProps {
    dialogVisibility: boolean;
    setDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    networks: NetworkDTO[];
    setNetworks: React.Dispatch<React.SetStateAction<NetworkDTO[]>>;
    selectedNetwork: NetworkDTO | null;
    isNewNetwork: boolean;
}

/** Dialog component for creating or editing a network */
const NetworkDialog : React.FC<NetworkDialogProps> = ({
    dialogVisibility, setDialogVisibility, networks, setNetworks, selectedNetwork, isNewNetwork}) => {

    const [name, setName] = useState<string>("");
    const [resetName, setResetName] = useState<boolean>(false);
    const [allUsers, setAllUsers] = useState<UserxDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);
    const [networkUsers, setNetworkUsers] = useState<UserxDTO[]>([]);
    const [selectedUsers, setSelectedUsers] = useState<UserxDTO[]>([]);

    /** Pre-fill name field when editing or clear it when creating */
    useEffect(() => {
        if (!isNewNetwork && selectedNetwork) {
            setName(selectedNetwork.name || "")
        } else {
            setName("")
        }
    }, [selectedNetwork, isNewNetwork, resetName])

    /** Sync users in network and selected users when selected network changes */
    useEffect(() => {
        if (isNewNetwork) {
            setNetworkUsers([]);
            setSelectedUsers([]);
            setName("");
        } else if (selectedNetwork) {
            setName(selectedNetwork.name || "");
            const matchedUsers = allUsers.filter(user =>
                selectedNetwork.users?.includes(user.id?.valueOf() as number)
            );
            setNetworkUsers(matchedUsers);
            setSelectedUsers(matchedUsers);
        }
    }, [selectedNetwork, allUsers, isNewNetwork, resetName]);

    /** Fetch all existing users on component mount */
    useEffect(() => {
        const fetchAllUsers = async () => {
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

    // TODO: create useEffect hook to fetch members of network
    useEffect(() => {
        const fetchUsersOfNetwork = async () => {
            setLoading(true);
            try {
                // TODO: add fetching logic once the controller is implemented
                setNetworkUsers(allUsers.slice(0, 3));
            } catch (error: any) {
                console.error('Error fetching users of network:', error);
            } finally {
                setLoading(false);
            }
        }

        fetchUsersOfNetwork();
    }, [selectedNetwork, allUsers]);

    /** Handle cancel button: close dialog and reset fields */
    const handleCancel = () => {
        setDialogVisibility(false);
        setResetName(!resetName);
    }

    /** Handle save: create or update a network depending on isNewNetwork */
    const handleSave = async () => {
        const networkController = new NetworkControllerApi();

        /** Create a new network */
        if (isNewNetwork) {
            const newNetworkDTO: NetworkCreateDTO = {
                name: name,
                clusters: [],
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

                setNetworks([...networks, newNetwork]);
            } catch (error) {
                console.error("Error creating network:", error);
                // TODO: Toast message
            }
        } else {
            /** Update existing network */
            if (!selectedNetwork?.id) return;
            console.log("update", selectedNetwork);

            const updatedNetwork: NetworkDTO = {
                id: selectedNetwork.id,
                name: name,
                clusters: [],
                users: selectedUsers.map(user => user.id!)  // map selected users to their ids
            };

            try {
                await networkController.updateNetwork({ id: selectedNetwork.id, networkDTO: updatedNetwork }, {
                    headers: { "Content-Type": "application/json" },
                    withCredentials: true
                });

                setNetworks(
                    networks.map((network) =>
                        network.id === selectedNetwork.id ? updatedNetwork : network
                    )
                );
            } catch (error) {
                console.error("Error updating playlist:", error);
                // TODO: Toast message
            }
        }

        setDialogVisibility(false);
    };


    /** Handle delete: remove a network */
    const handleDelete = async () => {
        console.log("delete", selectedNetwork?.id);
        if (!selectedNetwork?.id) return;

        try {
            const networkController = new NetworkControllerApi();
            await networkController.deleteNetwork({ id: selectedNetwork.id, networkDTO: selectedNetwork });

            setNetworks(networks.filter((network) => network.id !== selectedNetwork.id));
        } catch (error) {
            console.error("Error deleting playlist:", error);
            // TODO: Toast message
        }

        setDialogVisibility(false);
    };

    /** Footer buttons for the Dialog */
    const footer = (
        <div style={{ display: "flex", justifyContent: isNewNetwork ? "flex-end" : "space-between", width: "100%" }}>
            <Button label="Cancel" icon="pi pi-times" className="p-button-text" onClick={handleCancel} />
            {!isNewNetwork && (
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

    /** Custom template for displaying user roles nicely */
    const rolesBodyTemplate = (rowData: UserxDTO) => {
        if (!rowData.roles || rowData.roles.length === 0) return <span style={{ color: '#aaa' }}>No roles</span>;

        return (
            <div style={{ fontSize: '0.85rem', color: '#888' }}>
                {rowData.roles.join(', ')}
            </div>
        );
    };


    return (
        <Dialog
            header={isNewNetwork ? "Create New Network" : "Edit \"" + selectedNetwork?.name + "\"" }
            visible={dialogVisibility}
            style={{ width: "90%", maxWidth: "500px" }}
            footer={footer}
            onHide={handleCancel}
            modal
        >
            {/* Input field for network name */}
            <div className="p-field">
                <InputText
                    id="networkName"
                    value={name}
                    placeholder="Network Name"
                    onChange={(e) => setName(e.target.value)}
                    autoFocus
                    style={{ width: "100%", marginBottom: "10px" }}
                />
            </div>

            {/* temporary logic to display ids of users in network until controller is ready */}
            <div className="p-field">
                {selectedNetwork?.users?.map((user, index) => (
                    <ul key={index}>
                        <li>{user}</li>
                    </ul>
                ))}
            </div>

            {/* TODO: list of all users in network and option to add/remove users */}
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
                    if (!user) return null; // <--- ADD THIS CHECK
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

            {/* TODO: list of all clusters in network */}



        </Dialog>
    )
}

export default NetworkDialog;