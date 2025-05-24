/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */

import HomePage from "./views/HomePage";
import ManageUsers from "./views/ManageUsers";
import Login from "./views/Login";
import Logout from "./views/Logout";
import Building from "./views/Building";
import Cluster from "./views/Cluster";
import Room from "./views/Room";
import Notification from "./views/Notification";
import Setup from "./views/Setup";
import Playlists from "./views/Playlists";
import Networks from "./views/Networks";
import Playback from "./views/Playback";
import Song from "./views/Song";

/**
 * Define the routes of the application.
 */

export const HomePageRoute = {
    url: '/',
    component: Playback
}

export const ManageUsersRoute = {
    url: '/manage-users',
    component: ManageUsers
}
export const LoginsRoute = {
    url: '/login',
    component: Login
}
export const LogoutsRoute = {
    url: '/logout',
    component: Logout
}
export const BuildingRoute = {
    url: '/building',
    component: Building
}
export const ClusterRoute = {
    url: '/cluster',
    component: Cluster
}
export const NetworkRoute = {
    url: '/network',
    component: Networks
}
export const PlaylistRoute = {
    url: '/playlist',
    component: Playlists
}
export const RoomRoute = {
    url: '/room',
    component: Room
}
export const NotificationRoute = {
    url: '/notification',
    component: Notification
}
export const SetupRoute = {
    url: '/setup',
    component: Setup
}
export const SongRoute = {
    url: '/song',
    component: Song
}