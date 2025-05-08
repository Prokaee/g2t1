import React, {ReactNode} from 'react';

interface GroovyButtonProps {
    inner?: ReactNode;
    className?: string;
    onClick?: React.MouseEventHandler<HTMLButtonElement>;
    type?: "submit" | "reset" | "button";
    style?: React.CSSProperties;
}

const GroovyButton: React.FC<GroovyButtonProps> = ({inner, className, onClick, type, style}) => {
    return (
        <button
            className={`widget-groovy-button ${className || ''}`}
            onClick={onClick}
            type={type}
            style={style}
        >
            {inner}
        </button>
    );
};

export default GroovyButton;