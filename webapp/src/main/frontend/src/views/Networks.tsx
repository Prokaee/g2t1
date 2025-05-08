import '../styles/App.css';
import React from "react";
import SidebarComponent from "../components/sidebar/SideBar";
import BottomBar from "../components/bottombar/BottomBar";
import NetworkTable from "../components/network/NetworkTable";
import "../styles/Network.css"

/**
 * Component / View for managing users.
 */

class Networks extends React.Component {
    render() {
        return (
            <div className="page-with-bottombar">
                <div className="page-with-sidebar">
                    <SidebarComponent/>
                    <NetworkTable/>
                </div>
                <BottomBar/>
            </div>
        );
    }
}

export default Networks;
