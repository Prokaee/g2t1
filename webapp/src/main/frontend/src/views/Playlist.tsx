import '../styles/App.css';
import "primereact/resources/themes/lara-light-cyan/theme.css";
import React from "react";
import NavbarComponent from "../components/NavbarComponent";
import {FooterComponent} from "../components/FooterComponent";
import PlaylistManagementComponent from "../components/PlaylistManagementComponent";

const Playlist = () => {
    return (
        <>
            <NavbarComponent />
            <PlaylistManagementComponent />
            <FooterComponent />
        </>
    )
}

export default Playlist;
