import React from 'react';
import '../../styles/SideBar.css';
import SideBarButton from './SideBarButton';
import {useUser} from "../../Contexts/AuthenticatedUserContext";
import {UserxRole} from "../../generated-skeleton-api";
import {ManageUsersRoute} from "../../routes";

interface SidebarOption {
    text: string;
    icon: string;
    focused?: boolean;
    canSee: UserxRole;
    url?: string;
}

const SidebarComponent: React.FC = () => {
    const userCtx = useUser();

    const sidebarOptions: SidebarOption[] = [
        {
            text: "Networks",
            icon: "pi-sitemap",
            focused: true,
            canSee: UserxRole.NET_USER,
        },
        {
            text: "Playlists",
            icon: "pi-list",
            canSee: UserxRole.NET_USER,
        },
        {
            text: "Buildings",
            icon: "pi-building",
            canSee: UserxRole.SYSTEM_ADMIN,
        },
        {
            text: "Users",
            icon: "pi-user-edit",
            canSee: UserxRole.SYSTEM_ADMIN,
            url: ManageUsersRoute.url,
        }
    ];

    const hasPermission = (role: UserxRole): boolean => {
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
    };

    return (
        <div className="sidebar-container">
            <div className="sidebar-logo-wrapper">
                <img src="/logo900.png" alt="logo"/>
            </div>
            {sidebarOptions
                .filter(option => hasPermission(option.canSee))
                .map((option, index) => (
                    <SideBarButton
                        key={index}
                        text={option.text}
                        icon={option.icon}
                        focused={option.focused}
                        url={option.url}
                    />
                ))}
        </div>
    );
}

export default SidebarComponent;