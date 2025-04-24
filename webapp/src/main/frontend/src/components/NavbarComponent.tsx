/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import React from 'react';
import {Menubar} from "primereact/menubar";
import {
    BuildingRoute,
    ClusterRoute,
    HomePageRoute,
    ManageUsersRoute,
    NetworkRoute, NotificationRoute,
    PlaylistRoute,
    RoomRoute
} from "../routes";
import {useUser} from "../Contexts/AuthenticatedUserContext";

/**
 * Navbar component.
 * TODO: Improve this component to make adding new menu items easier.
 */
const NavbarComponent: React.FC = () => {
    const {isAdmin} = useUser();

    const items = [{
        label: 'Home', icon: 'pi pi-home', url: HomePageRoute.url
    }, {
        label: 'Admin Submenu', icon: 'pi pi-star',
        items: [{
            label: 'Manage Users', icon: 'pi pi-users', url: ManageUsersRoute.url
        }, {
            label: 'Manage Buildings', icon: 'pi pi-building', url: BuildingRoute.url
        }, {
            label: 'Manage Networks', icon: 'pi pi-sitemap', url: NetworkRoute.url
        }, {
            label: 'Manage Rooms', icon: 'pi pi-th-large', url: RoomRoute.url
        }]
    }, {
        label: 'Playlists', icon: 'pi pi-list', url: PlaylistRoute.url
    }, {
        label: 'Manage Cluster', icon: 'pi pi-server', url: ClusterRoute.url
    }, {
        label: 'Notifications', icon: 'pi pi-bell', url: NotificationRoute.url
    }, {
        label: "Logout", icon: "pi pi-sign-out", url: "/logout"
    }];


    const getItems = () => {
        if (isAdmin()) {
            return items;
        } else {
            return items.filter(item => item.label !== "Admin Submenu");
        }
    }

    return (
        <div className="card">
            <Menubar model={getItems()}/>
        </div>
    );
}

export default NavbarComponent;
