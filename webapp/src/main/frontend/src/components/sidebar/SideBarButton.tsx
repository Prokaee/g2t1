import React from 'react';
import {useNavigate} from 'react-router-dom';

interface SideBarButtonProps {
    text: string;
    icon: string;
    focused?: boolean;
    url?: string;
}

const SideBarButton: React.FC<SideBarButtonProps> = ({text, icon, focused, url}) => {
    const navigate = useNavigate();

    /**
     * Handles navigation when the button is clicked.
     */
    const handleClick = () => {
        if (url) {
            navigate(url);
        }
    };

    return (
        <button
            className={`sidebar-button ${focused ? "sidebar-button-focused" : ""}`}
            onClick={handleClick}
        >
            <div className="sidebar-button-inner">
                <i className={`sidebar-button-icon pi pi-fw ${icon}`}/>
                <span className="sidebar-button-text">{text}</span>
            </div>
        </button>
    );
};

export default SideBarButton;