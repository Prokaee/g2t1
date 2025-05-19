import '../styles/App.css';
import "primereact/resources/themes/lara-light-cyan/theme.css";
import React from "react";
import SidebarComponent from "../components/sidebar/SideBar";
import BottomBar from "../components/bottombar/BottomBar";
import "../styles/Playback.css"
import PlaybackTable from "../components/playback/PlaybackTable";

class Playback extends React.Component {
    render() {
        return (
            <div className="page-with-bottombar" >
                <div className="page-with-sidebar">
                    <SidebarComponent/>
                    <PlaybackTable/>
                </div>
                <BottomBar/>
            </div>
        );
    }
}

export default Playback;
