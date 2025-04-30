import '../styles/App.css';
import "primereact/resources/themes/lara-light-cyan/theme.css";
import React from "react";
import SidebarComponent from "../components/sidebar/SideBar";
import BottomBar from "../components/bottombar/BottomBar";
import PlaylistTable from "../components/playlist/PlaylistTable";
import "../styles/Playlist.css"

/**
 * Component / View for managing users.
 */

class ManageUsers extends React.Component {
    render() {
        return (
            <div className="page-with-bottombar">
                <div className="page-with-sidebar">
                    <SidebarComponent/>
                    <PlaylistTable/>
                </div>
                <BottomBar/>
            </div>
        );
    }
}

export default ManageUsers;
