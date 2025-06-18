import React, {useState, FormEvent, useEffect, useRef} from 'react';
import {Dialog} from 'primereact/dialog';
import {AdminControllerApi, UserxDTO, UserxRole} from '../../generated-skeleton-api';
import TextInput from "../widgets/TextInput";
import Multiselect from "../widgets/Multiselect";
import {beautifyRole} from "../../utilities/userUtilities";
import GroovyButton from "../widgets/GroovyButton";
import GroovyCheckBox from "../widgets/GroovyCheckBox";
import {Toast} from "primereact/toast";

interface UserDialogProps {
    visible: boolean;
    value: UserxDTO;
    onSave: (dto: UserxDTO) => void;
    onDelete: (userId: number) => void;
    onHide: () => void;
}

const UserDialog: React.FC<UserDialogProps> = ({visible, value, onSave, onDelete, onHide}) => {
    const [user, setUser] = useState<UserxDTO>(value);
    const [password, setPassword] = useState<string>('');
    const toast = useRef<Toast>(null);

    /**
     * Reset local user and password when props change.
     */
    useEffect(() => {
        setUser(value);
        setPassword('');
    }, [value]);

    /**
     * Submit handler for updating user.
     */
    const submit = async (event: FormEvent) => {
        event.preventDefault();

        if (!user || user.id === undefined) {
            toast.current?.show({
                severity: 'error',
                summary: 'Something went wrong',
                detail: 'User or user.id is missing. Cannot submit user.',
                life: 4000
            });
            return;
        }

        // TODO: Password submitting, no valid api call yet?
        const userToSubmit: UserxDTO = { ...user };

        if (password.trim() !== '') {
            toast.current?.show({
                severity: 'warn',
                summary: 'Password submitting failedO',
                detail: 'Password submitting is still TODO.',
                life: 4000
            });
        }

        try {
            const api = new AdminControllerApi();
            const response = await api.updateUser({
                id: user.id,
                userxDTO: userToSubmit
            }, { withCredentials: true });

            toast.current?.show({
                severity: 'success',
                summary: 'User changed',
                detail: 'User has been edited successfully.',
                life: 3000
            });

            const updatedUser = response.data;
            onSave(updatedUser);
            onHide();
        } catch (error) {
            const payload =
                (error as any)?.response?.data ??
                (error as Error).message ??
                'Unknown error';
            toast.current?.show({
                severity: 'error',
                summary: 'Updating failed',
                detail: typeof payload === 'string'
                    ? payload
                    : JSON.stringify(payload),
                life: 5000
            });
            console.error('Error updating user:', error);
        }
    };

    /**
     * Handler for deleting the current user.
     */
    const deleteUser = async () => {
        if (!user || user.id === undefined) {
            console.error("Cannot delete: User data or ID is missing.");
            return;
        }
        try {
            const api = new AdminControllerApi();
            await api.deleteUser({
                id: user.id,
            }, { withCredentials: true });

            toast.current?.show({
                severity: 'success',
                summary: 'User deleted',
                detail: 'User has been deleted successfully.',
                life: 3000
            });

            onDelete(user.id);
            onHide();
        } catch (error) {
            const payload =
                (error as any)?.response?.data ??
                (error as Error).message ??
                'Unknown error';
            toast.current?.show({
                severity: 'error',
                summary: 'Deleting failed',
                detail: typeof payload === 'string'
                    ? payload
                    : JSON.stringify(payload),
                life: 5000
            });
            console.error('Error deleting user:', error);
        }
    }

    /** Individual field update handlers */
    const changeUsername = (value: string) => {
        setUser(prev => ({
            ...prev,
            username: value
        }));
    }

    const changeFirstname = (value: string) => {
        setUser(prev => ({
            ...prev,
            firstName: value
        }));
    }

    const changeLastname = (value: string) => {
        setUser(prev => ({
            ...prev,
            lastName: value
        }));
    }

    const changeEmail = (value: string) => {
        setUser(prev => ({
            ...prev,
            email: value
        }));
    }

    const changePhone = (value: string) => {
        setUser(prev => ({
            ...prev,
            phone: value
        }))
    }

    const changePassword = (value: string) => {
        setPassword(value)
    }

    const changeEnabled = (value: boolean) => {
        setUser(prev => ({
            ...prev,
            enabled: value
        }))
    }

    return (
        <>
            <Toast ref={toast} />
            <Dialog header="Edit User" visible={visible} onHide={onHide} modal className={"user-dialog"} // Added header
                    content={({}) => (
                        <form className="user-dialog-content" onSubmit={submit}>
                            <GroovyCheckBox
                                label="Enabled"
                                checked={user.enabled?.valueOf() ?? false}
                                onChange={changeEnabled}
                                style={{marginBottom: '1rem'}}
                            />
                            <TextInput
                                label="User-Id"
                                keyfilter="int"
                                value={user.id?.toString() ?? ''}
                                onChange={(_) => {}}
                                changeable={false}
                            />
                            <TextInput
                                label="Username"
                                value={user.username ?? ''}
                                onChange={changeUsername}
                                required
                            />
                            <TextInput
                                label="First Name"
                                value={user.firstName ?? ''}
                                onChange={changeFirstname}
                            />
                            <TextInput
                                label="Last Name"
                                value={user.lastName ?? ''}
                                onChange={changeLastname}
                            />
                            <TextInput
                                label="Email"
                                value={user.email ?? ''}
                                onChange={changeEmail}
                                type="email"
                            />
                            <TextInput
                                label="Phone"
                                value={user.phone ?? ''}
                                onChange={changePhone}
                                type="tel"
                            />
                            <TextInput
                                label="New Password"
                                placeholder="Leave blank to keep current"
                                value={password}
                                onChange={changePassword}
                                type="password"
                            />
                            <Multiselect
                                label="User Roles"
                                value={user.roles ?? []}
                                options={Object.values(UserxRole).map((roleValue: UserxRole) => ({
                                    label: beautifyRole(roleValue), value: roleValue
                                }))}
                                onChange={(e) => {
                                    setUser(prev => ({
                                        ...prev,
                                        roles: e.value
                                    }))
                                }}
                            />
                            <div className="user-dialog-buttons">
                                <GroovyButton
                                    inner="Delete"
                                    type="button"
                                    style={{backgroundColor: "crimson", color: "white"}}
                                    onClick={deleteUser}
                                />
                            </div>
                            <div className="user-dialog-buttons">
                                <GroovyButton
                                    inner="Submit"
                                    type="submit"
                                />
                                <GroovyButton
                                    inner="Cancel"
                                    type="button"
                                    onClick={onHide}
                                />
                            </div>
                        </form>
                    )}
            />
        </>
    );
};

export default UserDialog;