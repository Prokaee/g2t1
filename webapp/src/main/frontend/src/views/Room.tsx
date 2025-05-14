import '../styles/App.css';
import "primereact/resources/themes/lara-light-cyan/theme.css";
import React from "react";
import SidebarComponent from "../components/sidebar/SideBar";
import BottomBar from "../components/bottombar/BottomBar";
import "../styles/Playlist.css"
import RoomTable from "../components/room/RoomTable";

/**
 * Component / View for managing rooms.
 */

class Room extends React.Component {
    render() {
        return (
            <div className="page-with-bottombar">
                <div className="page-with-sidebar">
                    <SidebarComponent/>
                    <RoomTable />
                </div>
                <BottomBar/>
            </div>
        );
    }
}

export default Room;
