import '../styles/App.css';
import "primereact/resources/themes/lara-light-cyan/theme.css";
import React from "react";
import SidebarComponent from "../components/sidebar/SideBar";
import BottomBar from "../components/bottombar/BottomBar";
import UploadSong from "../components/song/UploadSong";

/**
 * Component / View for managing songs.
 */

class Song extends React.Component {
    render() {
        return (
            <div className="page-with-bottombar">
                <div className="page-with-sidebar">
                    <SidebarComponent/>
                    <div className="w-full">
                        <UploadSong />
                    </div>
                </div>
                <BottomBar/>
            </div>
        );
    }
}

export default Song;
