import {useState} from "react";
import {LoginCrud} from "../utilities/LoginCrud";
import {InputText} from "primereact/inputtext";
import {Password} from "primereact/password";
import {Button} from "primereact/button";
import {FloatLabel} from 'primereact/floatlabel';
import '../styles/Login.css';

import {useNavigate} from 'react-router-dom';
import {useUser} from "../Contexts/AuthenticatedUserContext";

/**
 * Login component
 */

const Login = () => {

    // States
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');

    const navigate = useNavigate();

    // use the user context to set the current user
    const {login} = useUser();

    /**
     * Handle login event and send login request to the server
     * @param e Form event
     *
     * Sets error message if login fails
     * Redirects to home page if login is successful
     *
     */
    const handleLogin = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        try {
            const response = await LoginCrud.tryUserLogin({username, password});

            login(response.data.bearerToken);

            // If login was successful, get the user data
            // (see https://developer.mozilla.org/en-US/docs/Web/HTTP/Status)
            if (response.status === 200) {
                // Redirect to home page
                navigate('/');
            } else {
                setError('Login fehlgeschlagen. Bitte versuchen Sie es erneut.');
            }
        } catch (error: any) {
            console.error('Login fehlgeschlagen:', error);
            setError('Login fehlgeschlagen. Bitte versuchen Sie es erneut.');
        }
    };

    /**
     * Heavily inspired by https://codepen.io/Mohuth/pen/QWgrPvp (MIT-LICENSE (Included in THIRD-PARTY-LICENSES))
     */
    return (
        <div className="login-container">
            <div className="login-screen">
                <div className="login-screen-logo-wrapper">
                    <img src="/logo900.png" alt="logo"/>
                </div>
                <div className="login-screen-content">
                    <form className="login-form" onSubmit={handleLogin}>
                        <div className="login-field">
                            <InputText
                                id="username"
                                value={username}
                                onChange={(e) => setUsername(e.target.value)}
                                required
                                className="login-input"
                                placeholder="Username"
                            />
                        </div>
                        <div className="login-field">
                            <Password
                                id="password"
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                required
                                feedback={false}
                                inputClassName="login-input"
                                placeholder="Password"
                            />
                        </div>
                        <button type="submit" className="login-button login-submit">
                            <span className="login-button-text">Login</span>
                        </button>
                    </form>
                    <div className="login-error-wrapper">
                        {error && <p className="login-error">{error}</p>}
                    </div>
                </div>
                <div className="login-screen-background">
                    <span className="login-screen-background-shape login-screen-background-shape4"></span>
                    <span className="login-screen-background-shape login-screen-background-shape3"></span>
                    <span className="login-screen-background-shape login-screen-background-shape2"></span>
                    <span className="login-screen-background-shape login-screen-background-shape1"></span>
                </div>
            </div>
        </div>
    );
};


export default Login
