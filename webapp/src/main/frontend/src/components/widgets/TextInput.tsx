import React from 'react';
import '../../styles/Widgets.css';
import {InputText} from "primereact/inputtext";
import {KeyFilterType} from "primereact/keyfilter";

interface TextInputProps {
    label?: string;
    value: string;
    onChange: (value: string) => void;
    type?: string;
    placeholder?: string;
    className?: string;
    required?: boolean;
    keyfilter?: KeyFilterType;
    changeable?: boolean;
}

const TextInput: React.FC<TextInputProps> = ({
    label,
                                                 value,
                                                 onChange,
                                                 type = 'text',
                                                 placeholder,
                                                 className,
                                                 required,
    keyfilter,
    changeable = true
                                             }) => {
    return (
        <>
            <label className="widget-label">{label}</label>
            <InputText
                type={type}
                value={value}
                onChange={(e) => onChange(e.target.value)}
                placeholder={placeholder}
                className={`widget-text-input ${className || ''}`}
                required={required}
                keyfilter={keyfilter}
                disabled={!changeable}
            />
        </>
    );
};

export default TextInput;