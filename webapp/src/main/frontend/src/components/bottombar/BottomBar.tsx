import React, {useState, useEffect, useRef} from 'react';
import {useLocation, useNavigate} from 'react-router-dom';
import '../../styles/BottomBar.css';
import BottomBarButton from "./BottomBarButton";
import {useUser} from "../../Contexts/AuthenticatedUserContext";
import {UserxRole} from "../../generated-skeleton-api";
import {
    BuildingRoute,
    ClusterRoute,
    HomePageRoute,
    ManageUsersRoute,
    NetworkRoute, NotificationRoute,
    PlaylistRoute,
    RoomRoute, SetupRoute
} from "../../routes";

interface NavigationOptions {
    text: string;
    icon: string;
    canSee: UserxRole[];
    url?: string;
}

interface BottomBarProps {
    /** Maximum screen width at which the bottom bar becomes visible. */
    maxViewportWidth?: number;
}

const MAX_DISPLAYED_ICONS_BOTTOM_BAR = 4;

const BottomBar: React.FC<BottomBarProps> = ({maxViewportWidth = 800}) => {

    const [visible, setVisible] = useState(() => {
        if (typeof window !== 'undefined') {
            return window.innerWidth <= maxViewportWidth;
        }
        return false;
    });

    const [isMoreMenuOpen, setIsMoreMenuOpen] = useState(false);
    const panelRef = useRef<HTMLDivElement>(null); // Ref for the "more options" panel
    const userCtx = useUser();
    const location = useLocation();
    const navigate = useNavigate();

    /**
     * Handles viewport resize to toggle visibility of the bottom bar.
     */
    useEffect(() => {
        const handleResize = () => {
            const shouldBeVisible = window.innerWidth <= maxViewportWidth;
            if (!shouldBeVisible && isMoreMenuOpen) {
                setIsMoreMenuOpen(false);
            }
            setVisible(shouldBeVisible);
        };

        window.addEventListener('resize', handleResize);
        return () => window.removeEventListener('resize', handleResize);
    }, [maxViewportWidth, isMoreMenuOpen]);

    /**
     * Prevents background scrolling when the "more" menu is open.
     */
    useEffect(() => {
        if (isMoreMenuOpen) {
            document.body.style.overflow = 'hidden';
        } else {
            document.body.style.overflow = 'unset';
        }
        return () => {
            document.body.style.overflow = 'unset';
        };
    }, [isMoreMenuOpen]);

    /**
     * Handles closing the "more" menu via the Escape key or by clicking outside of it.
     */
    useEffect(() => {
        if (!isMoreMenuOpen) return;

        const handleKeyDown = (event: KeyboardEvent) => {
            if (event.key === 'Escape') {
                setIsMoreMenuOpen(false);
            }
        };

        const handleClickOutside = (event: MouseEvent) => {
            // Close if the click is outside the panel referenced by panelRef
            if (panelRef.current && !panelRef.current.contains(event.target as Node)) {
                setIsMoreMenuOpen(false);
            }
        };

        document.addEventListener('keydown', handleKeyDown);
        document.addEventListener('mousedown', handleClickOutside);

        return () => {
            document.removeEventListener('keydown', handleKeyDown);
            document.removeEventListener('mousedown', handleClickOutside);
        };
    }, [isMoreMenuOpen]);


    /**
     * Defines all possible navigation options, each with role-based visibility.
     */
    const navigationOptions: NavigationOptions[] = [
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
            canSee: [UserxRole.NET_USER, UserxRole.NET_ADMIN],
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
     * Determines if the current user has permission to see a given option.
     * @param {UserxRole[]} roles - Array of allowed roles.
     * @returns {boolean} Whether the user is allowed.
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

    // Filter options based on permission and URL availability
    const accessibleOptions = navigationOptions.filter(option => hasPermission(option.canSee) && option.url);

    if (!visible) return null;
    if (accessibleOptions.length === 0) return null;

    let displayedItemsInBar: NavigationOptions[] = [];
    let itemsForMoreMenu: NavigationOptions[] = [];
    let showMoreButton = false;

    // Determine which options to show directly and which to show under "more"
    if (accessibleOptions.length > MAX_DISPLAYED_ICONS_BOTTOM_BAR) {
        displayedItemsInBar = accessibleOptions.slice(0, MAX_DISPLAYED_ICONS_BOTTOM_BAR - 1);
        itemsForMoreMenu = accessibleOptions.slice(MAX_DISPLAYED_ICONS_BOTTOM_BAR - 1);
        showMoreButton = true;
    } else {
        displayedItemsInBar = accessibleOptions;
    }

    /**
     * Handles navigation when a menu item is clicked.
     * Also closes the "more" menu.
     */
    const handleMenuItemClick = (url?: string) => {
        if (url) {
            navigate(url);
        }
        setIsMoreMenuOpen(false);
    };

    return (
        <>
            <div className="bottombar-container">
                {displayedItemsInBar.map((option) => (
                    <BottomBarButton
                        key={option.url || option.text}
                        icon={option.icon}
                        url={option.url}
                        focused={!!option.url && location.pathname === option.url}
                    />
                ))}
                {showMoreButton && (
                    <button
                        className="bottombar-button bottombar-more-button"
                        onClick={() => setIsMoreMenuOpen(true)}
                        aria-label="More options"
                        aria-haspopup="true"
                        aria-expanded={isMoreMenuOpen}
                    >
                        <div className="bottombar-button-inner">
                            <i className="bottombar-button-icon pi pi-fw pi-bars"/>
                        </div>
                    </button>
                )}
            </div>

            {isMoreMenuOpen && (
                <div
                    className="more-options-overlay"
                    aria-modal="true"
                    aria-labelledby="more-options-title"
                >
                    <div className="more-options-panel" ref={panelRef}>
                        <div className="more-options-header">
                            <h3 id="more-options-title">More Options</h3>
                            <button
                                className="more-options-close-button"
                                onClick={() => setIsMoreMenuOpen(false)}
                                aria-label="Close menu"
                            >
                                ×
                            </button>
                        </div>
                        <ul className="more-options-list" role="menu">
                            {itemsForMoreMenu.map((option) => (
                                <li
                                    key={option.url || option.text}
                                    role="presentation"
                                >
                                    <button
                                        className="more-options-item"
                                        onClick={() => handleMenuItemClick(option.url)}
                                        role="menuitem"
                                    >
                                        <i className={`more-options-item-icon pi pi-fw ${option.icon}`}/>
                                        <span className="more-options-item-text">{option.text}</span>
                                    </button>
                                </li>
                            ))}
                        </ul>
                    </div>
                </div>
            )}
        </>
    );
};

export default BottomBar;