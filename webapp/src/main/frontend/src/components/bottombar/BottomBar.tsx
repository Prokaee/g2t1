import React, {useState, useEffect} from 'react';
import '../../styles/BottomBar.css';
import BottomBarButton from "./BottomBarButton";
import {useUser} from "../../Contexts/AuthenticatedUserContext";
import {UserxRole} from "../../generated-skeleton-api";
import {BuildingRoute, NetworkRoute, NotificationRoute} from "../../routes";

interface BottomBarProps {
    maxViewportWidth?: number;
}

interface BottomBarOption {
    icon: string;
    url: string;
    canSee: UserxRole[];
}

const BottomBar: React.FC<BottomBarProps> = ({maxViewportWidth = 800}) => {
    const [visible, setVisible] = useState(true);
    const userCtx = useUser();

    useEffect(() => {
        const handleResize = () => setVisible(window.innerWidth <= maxViewportWidth);
        handleResize();
        window.addEventListener('resize', handleResize);
        return () => window.removeEventListener('resize', handleResize);
    }, [maxViewportWidth]);

    if (!visible) return null;

    const bottomBarOptions: BottomBarOption[] = [
        {icon: "pi-sitemap", url: NetworkRoute.url, canSee: [UserxRole.SYSTEM_ADMIN]},
        {icon: "pi-bell", url: NotificationRoute.url, canSee: [UserxRole.NET_USER, UserxRole.NET_ADMIN]},
        {icon: "pi-building", url: BuildingRoute.url, canSee: [UserxRole.SYSTEM_ADMIN]},
        {icon: "pi-bars", url: "/", canSee: [UserxRole.SYSTEM_ADMIN, UserxRole.NET_ADMIN]}
    ];

    const hasPermission = (roles: UserxRole[]): boolean => {
        return roles.some(role => {
            switch (role) {
                case UserxRole.SYSTEM_ADMIN:
                    return userCtx.isAdmin();
                case UserxRole.NET_ADMIN:
                    return userCtx.isManager();
                case UserxRole.NET_USER:
                    return userCtx.isEmployee();
                default:
                    return false;
            }
        });
    };

    return (
        <div className="bottombar-container">
            {bottomBarOptions
                .filter(option => hasPermission(option.canSee))
                .map((option, index) => (
                    <BottomBarButton
                        key={index}
                        icon={option.icon}
                        url={option.url}
                    />
                ))}
        </div>
    );
};

export default BottomBar;
