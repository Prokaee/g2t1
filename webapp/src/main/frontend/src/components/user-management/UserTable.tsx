import React, {useEffect, useState} from 'react';
import {
    AdminControllerApi,
    UserxDTO,
    UserxRole,
} from '../../generated-skeleton-api';
import '../../styles/UserManagement.css';
import DataTable from '../widgets/DataTable';
import EditButton from './EditButton';
import {beautifyRole} from '../../utilities/userUtilities';
import UserDialog from './UserDialog';
import NewUserDialog from "./NewUserDialog";
import GroovyButton from "../widgets/GroovyButton";
import {Button} from "primereact/button";
import "../../styles/Button.css"

const UserTable: React.FC = () => {
    const [users, setUsers] = useState<UserxDTO[]>([]);
    const [editUserDialogVisible, setEditUserDialogVisible] = useState<boolean>(false);
    const [selectedUser, setSelectedUser] = useState<UserxDTO | undefined>(
        undefined,
    );
    const [newUserDialogVisible, setNewUserDialogVisible] = useState<boolean>(false);

    const fetchUsers = async () => {
        try {
            const api = new AdminControllerApi();
            const data = await api
                .getAllUsers({withCredentials: true})
                .then((res) => res.data);
            setUsers(data);
        } catch (err) {
            console.error('Error fetching users:', err);
        }
    };

    useEffect(() => {
        fetchUsers().then();
    }, []);

    const mapRoles = (roles?: UserxRole[]): string =>
        roles && roles.length
            ? [...roles].sort((a, b) => a.localeCompare(b)).map(beautifyRole).join(', ')
            : '';

    const openDialog = (user: UserxDTO) => {
        setSelectedUser(user);
        setEditUserDialogVisible(true);
    };

    const saveUser = (dto: UserxDTO) => {
        setUsers((prev) =>
            prev.map((u) => (u.id === dto.id ? {...u, ...dto} : u)),
        );
    };

    const rows = users.map((u) => [
        u.username ?? '',
        u.firstName ?? '',
        u.lastName ?? '',
        u.email ?? '',
        u.phone ?? '',
        mapRoles(u.roles),
        u.enabled ? 'Enabled' : 'Disabled',
        <Button key={`edit${u.id}`} icon="pi pi-pencil" onClick={() => { openDialog(u)}} className="custom-button" tooltip="Edit User" />
    ]);

    return (
        <div className="user-table-wrapper">
            <DataTable
                filterable
                header={[
                    { node: 'Username', hideWhenSmall: null, sortable: true},
                    { node: 'First Name', hideWhenSmall: null, sortable: true},
                    { node: 'Last Name', hideWhenSmall: null, sortable: true},
                    { node: 'Email', hideWhenSmall: 800, sortable: true},
                    { node: 'Phone', hideWhenSmall: 800, sortable: true},
                    { node: 'Roles', hideWhenSmall: 800, sortable: true},
                    { node: 'Enabled', hideWhenSmall: 800, sortable: true},
                    { node: 'Action', hideWhenSmall: null, disableFilter: true, grow: 0.5},
                ]}
                data={rows}
                topLeft={
                    <GroovyButton
                        inner="+"
                        onClick={() => setNewUserDialogVisible(true)}
                        style={{height: '25px'}}
                    />
                }
            />
            <NewUserDialog
                onHide={() => setNewUserDialogVisible(false)}
                visible={newUserDialogVisible}
                onSave={() => {
                    fetchUsers().then();
                }}
            />
            {selectedUser && (
                <UserDialog
                    visible={editUserDialogVisible}
                    value={selectedUser}
                    onHide={() => setEditUserDialogVisible(false)}
                    onSave={(dto) => {
                        saveUser(dto);
                        setEditUserDialogVisible(false);
                    }}
                    onDelete={(userId) => {
                        setUsers((prev) => prev.filter((u) => u.id !== userId));
                    }}
                />
            )}
        </div>
    );
};

export default UserTable;
