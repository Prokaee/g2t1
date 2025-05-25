import React, {useEffect, useState} from 'react';
import '../../styles/SideBar.css';
import SideBarButton from './SideBarButton';
import {useUser} from "../../Contexts/AuthenticatedUserContext";
import {UserxRole} from "../../generated-skeleton-api";
import {
    BuildingRoute,
    ClusterRoute, HomePageRoute,
    ManageUsersRoute,
    NetworkRoute,
    NotificationRoute, PlaylistRoute,
    RoomRoute,
    SetupRoute
} from "../../routes";
import {Link, useLocation} from 'react-router-dom';
import {beautifyRole} from "../../utilities/userUtilities";

interface SidebarOption {
    text: string;
    icon: string;
    canSee: UserxRole[];
    url?: string;
}

interface SidebarComponentProps {
    hideWhenSmall?: number;
}

const SidebarComponent: React.FC<SidebarComponentProps> = ({hideWhenSmall = 800}) => {
    const userCtx = useUser();
    const currentUser = userCtx.getCurrentUser();
    const location = useLocation();
    const [isVisible, setIsVisible] = useState(true);

    /**
     * Adjusts visibility based on screen size.
     */
    useEffect(() => {
        const handleResize = () => {
            setIsVisible(hideWhenSmall === 0 || window.innerWidth > hideWhenSmall);
        };
        handleResize();
        window.addEventListener('resize', handleResize);
        return () => window.removeEventListener('resize', handleResize);
    }, [hideWhenSmall]);

    if (!isVisible) return null;

    /**
     * List of all sidebar options with access roles and associated icons.
     */
    const sidebarOptions: SidebarOption[] = [
        {
            text: "Playback",
            icon: "pi-play-circle",
            canSee: [UserxRole.NET_USER, UserxRole.NET_ADMIN],
            url: HomePageRoute.url,
        },
        {
            text: "Networks",
            icon: "pi-sitemap",
            canSee: [UserxRole.SYSTEM_ADMIN, UserxRole.NET_ADMIN],
            url: NetworkRoute.url,
        },
        {
            text: "Playlists",
            icon: "pi-list",
            canSee: [UserxRole.NET_USER, UserxRole.NET_ADMIN],
            url: PlaylistRoute.url
        },
        {
            text: "Buildings",
            icon: "pi-building",
            canSee: [UserxRole.SYSTEM_ADMIN],
            url: BuildingRoute.url
        },
        {
            text: "Users",
            icon: "pi-user-edit",
            canSee: [UserxRole.SYSTEM_ADMIN],
            url: ManageUsersRoute.url,
        },
        {
            text: "Rooms",
            icon: "pi pi-th-large",
            canSee: [UserxRole.NET_ADMIN],
            url: RoomRoute.url,
        },
        {
            text: "Cluster",
            icon: "pi pi-server",
            canSee: [UserxRole.NET_ADMIN, UserxRole.NET_USER],
            url: ClusterRoute.url
        },
        {
            text: "Notifications",
            icon: "pi pi-bell",
            canSee: [UserxRole.NET_USER, UserxRole.NET_ADMIN],
            url: NotificationRoute.url
        },
        {
            text: "Setup",
            icon: "pi pi-cog",
            canSee: [UserxRole.NET_ADMIN],
            url: SetupRoute.url
        },
        {
            text: "Songs",
            icon: "pi pi-upload",
            canSee: [UserxRole.SYSTEM_ADMIN],
            url: "/song"
        },
        {
            text: "Logout",
            icon: "pi pi-sign-out",
            canSee: [UserxRole.NET_USER, UserxRole.NET_ADMIN, UserxRole.SYSTEM_ADMIN],
            url: "/logout"
        }
    ];

    /**
     * Checks whether the current user has at least one of the required roles.
     * @param roles Roles allowed to see the option
     * @returns true if the user has permission, otherwise false
     */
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
        <div className="sidebar-container">
            <div className="sidebar-logo-wrapper">
                <Link to="/">
                    <img src="/logo900.png" alt="logo" style={{ cursor: "pointer" }} />
                </Link>
            </div>
            {sidebarOptions
                .filter(option => hasPermission(option.canSee))
                .map((option, index) => (
                    <SideBarButton
                        key={index}
                        text={option.text}
                        icon={option.icon}
                        focused={!!option.url && location.pathname === option.url}
                        url={option.url}
                    />
                ))}
            <div className="sidebar-info-wrapper">
                <span>Logged in as:</span>
                <span
                    className="sidebar-info-name-wrapper">{currentUser?.firstName} {currentUser?.lastName} ({currentUser?.username})</span>
                <span className="sidebar-info-roles-wrapper">{
                    currentUser?.roles?.map(role => beautifyRole(role)).join(', ')
                }</span>
            </div>
        </div>
    );
}

export default SidebarComponent;
