import React from 'react';
import {MultiSelect, MultiSelectChangeEvent} from "primereact/multiselect";
import {SelectItem} from "primereact/selectitem";
import '../../styles/Widgets.css';

interface MultiselectProps {
    label?: string;
    value: any[];
    options: SelectItem[];
    onChange: (e: MultiSelectChangeEvent) => void;
    placeholder?: string;
    className?: string;
}

const Multiselect: React.FC<MultiselectProps> = ({label, value, options, onChange, placeholder, className}) => {
    return (
        <>
            <label className="widget-label">{label}</label>
            <MultiSelect
                className={`widget-multiselect ${className || ''}`}
                value={value}
                options={options}
                onChange={onChange}
                placeholder={placeholder}
            />
        </>
    );
};

export default Multiselect;