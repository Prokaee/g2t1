import React from 'react';
import {Checkbox} from "primereact/checkbox";

interface GroovyCheckBoxProps {
    label?: string;
    checked: boolean;
    onChange: (checked: boolean) => void;
    className?: string;
    style?: React.CSSProperties;
}

const GroovyCheckBox: React.FC<GroovyCheckBoxProps> = ({label, checked, onChange, className, style}) => {
    return (
        <div style={style}>
            <Checkbox
                type="checkbox"
                checked={checked}
                onChange={(e) => onChange(e.checked?.valueOf() as boolean)}
                className={className}
            />
            {label && <label className="widget-label">{label}</label>}
        </div>
    );
};

export default GroovyCheckBox;