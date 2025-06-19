import '../styles/App.css';
import "primereact/resources/themes/lara-light-cyan/theme.css";
import React from "react";
import BuildingTable from "../components/building/BuildingTable";
import SidebarComponent from "../components/sidebar/SideBar";
import BottomBar from "../components/bottombar/BottomBar";
import "../styles/Building.css"

class Building extends React.Component {
    render() {
        return (
            <div className="page-with-bottombar">
                <div className="page-with-sidebar">
                    <SidebarComponent/>
                    <BuildingTable />
                </div>
                <BottomBar/>
            </div>
        );
    }
}

export default Building;
