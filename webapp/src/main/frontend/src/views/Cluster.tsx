import '../styles/App.css';
import "primereact/resources/themes/lara-light-cyan/theme.css";
import React from "react";
import ClusterTable from "../components/cluster/ClusterTable";
import SidebarComponent from "../components/sidebar/SideBar";
import BottomBar from "../components/bottombar/BottomBar";
import "../styles/Network.css"

class Cluster extends React.Component {
    render() {
        return (
            <div className="page-with-bottombar" >
                <div className="page-with-sidebar">
                    <SidebarComponent/>
                    <ClusterTable />
                </div>
                <BottomBar/>
            </div>
        );
    }
}

export default Cluster;
