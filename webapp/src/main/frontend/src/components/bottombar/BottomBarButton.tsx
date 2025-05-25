import React from 'react';
import {useNavigate} from 'react-router-dom';
import 'primeicons/primeicons.css';

interface BottomButtonProps {
    icon: string;
    focused?: boolean;
    url?: string;
}

const BottomBarButton: React.FC<BottomButtonProps> = ({icon, focused, url}) => {
    const navigate = useNavigate();

    /**
     * Handles click event to navigate to the given URL
     */
    const handleClick = () => {
        if (url) {
            navigate(url);
        }
    };

    return (
        <button
            className={`bottombar-button ${focused ? "bottombar-button-focused" : ""}`}
            onClick={handleClick}
        >
            <div className="bottombar-button-inner">
                <i className={`bottombar-button-icon pi pi-fw ${icon}`}/>
            </div>
        </button>
    );
};

export default BottomBarButton;