import '../styles/App.css';
import "primereact/resources/themes/lara-light-cyan/theme.css";
import React, {useState} from "react";
import SidebarComponent from "../components/sidebar/SideBar";
import BottomBar from "../components/bottombar/BottomBar";
import RaspberryPiTable from "../components/setup/RaspberryPiTable";
import SensorStationTable from "../components/setup/SensorStationTable";

enum Table {
    RaspberryPi,
    SensorStation,
}

const Setup: React.FC = () => {
    const [currentTable, setCurrentTable] = useState(Table.RaspberryPi);

    const swapTable = () => {
        currentTable === Table.RaspberryPi ? setCurrentTable(Table.SensorStation) : setCurrentTable(Table.RaspberryPi);
    }

    return (
        <div className="page-with-bottombar">
            <div className="page-with-sidebar">
                <SidebarComponent/>
                {currentTable === Table.RaspberryPi && <RaspberryPiTable swapTable={swapTable}/>}
                {currentTable === Table.SensorStation && <SensorStationTable swapTable={swapTable}/>}
            </div>
            <BottomBar/>
        </div>
    );
}

export default Setup;