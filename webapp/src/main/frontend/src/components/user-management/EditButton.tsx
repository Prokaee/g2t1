import React from 'react';

interface EditButtonProps {
    onClick: () => void;
}

const EditButton: React.FC<EditButtonProps> = ({onClick}) => (
    <button className="user-management-edit-button" onClick={onClick}>
        Edit
    </button>
);

export default EditButton;