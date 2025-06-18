import React, {useState, useEffect, FormEvent, useRef} from 'react';
import {Dialog} from 'primereact/dialog';
import {Toast} from 'primereact/toast';
import {
    AdminControllerApi,
    UserxCreateDTO,
    UserxDTO,
    UserxRole
} from '../../generated-skeleton-api';
import TextInput from '../widgets/TextInput';
import Multiselect from '../widgets/Multiselect';
import GroovyButton from '../widgets/GroovyButton';
import GroovyCheckBox from '../widgets/GroovyCheckBox';
import {beautifyRole} from '../../utilities/userUtilities';

interface NewUserDialogProps {
    visible: boolean;
    onSave: (createdUser: UserxDTO) => void;
    onHide: () => void;
}

/**
 * Initial state for a new user form.
 */
const emptyUser: UserxCreateDTO = {
    username: '',
    password: '',
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    enabled: true,
    roles: []
};

const NewUserDialog: React.FC<NewUserDialogProps> = ({visible, onSave, onHide}) => {
    const [user, setUser] = useState<UserxCreateDTO>(emptyUser);
    const toast = useRef<Toast>(null);

    useEffect(() => setUser(emptyUser), [visible]);

    /**
     * Handles form submission, performs validation and creates the user via API.
     * Shows appropriate toast messages on success or failure.
     */
    const submit = async (event: FormEvent) => {
        event.preventDefault();

        if (!user.username || !user.password) {
            toast.current?.show({
                severity: 'warn',
                summary: 'Missing fields',
                detail: 'Username and password are required.',
                life: 4000
            });
            return;
        }

        try {
            const api = new AdminControllerApi();
            const response = await api.createUser(
                {userxCreateDTO: user},
                {withCredentials: true}
            );

            toast.current?.show({
                severity: 'success',
                summary: 'User Created',
                detail: `User "${response.data.username}" has been created.`,
                life: 3000
            });

            onSave(response.data);
            onHide();
        } catch (error) {
            const payload =
                (error as any)?.response?.data ??
                (error as Error).message ??
                'Unknown error';
            toast.current?.show({
                severity: 'error',
                summary: 'Creation Failed',
                detail: typeof payload === 'string'
                    ? payload
                    : JSON.stringify(payload),
                life: 5000
            });
        }
    };

    /**
     * Utility function to update individual fields in the user object.
     */
    const setField = <K extends keyof UserxCreateDTO>(key: K) => (value: UserxCreateDTO[K]) =>
        setUser(prev => ({...prev, [key]: value}));

    return (
        <>
            <Toast ref={toast}/>
            <Dialog
                header="Create New User"
                visible={visible}
                modal
                onHide={onHide}
                className={"user-dialog"}
                content={() => (
                    <form className="user-dialog-content" onSubmit={submit}>
                        <GroovyCheckBox
                            label="Enabled"
                            checked={user.enabled ?? true}
                            onChange={setField('enabled')}
                            style={{marginBottom: '1rem'}}
                        />

                        <TextInput
                            label="Username"
                            value={user.username ?? ''}
                            onChange={setField('username')}
                            required
                        />
                        <TextInput
                            label="Password"
                            type="password"
                            value={user.password ?? ''}
                            onChange={setField('password')}
                            required
                        />
                        <TextInput
                            label="First Name"
                            value={user.firstName ?? ''}
                            onChange={setField('firstName')}
                        />
                        <TextInput
                            label="Last Name"
                            value={user.lastName ?? ''}
                            onChange={setField('lastName')}
                        />
                        <TextInput
                            label="Email"
                            type="email"
                            value={user.email ?? ''}
                            onChange={setField('email')}
                        />
                        <TextInput
                            label="Phone"
                            type="tel"
                            value={user.phone ?? ''}
                            onChange={setField('phone')}
                        />
                        <Multiselect
                            label="User Roles"
                            value={user.roles ?? []}
                            options={Object.values(UserxRole).map(role => ({
                                label: beautifyRole(role),
                                value: role
                            }))}
                            onChange={e => setField('roles')(e.value)}
                        />

                        <div className="user-dialog-buttons">
                            <GroovyButton inner="Create" type="submit"/>
                            <GroovyButton inner="Cancel" type="button" onClick={onHide}/>
                        </div>
                    </form>
                )}
            />
        </>
    );
};

export default NewUserDialog;
