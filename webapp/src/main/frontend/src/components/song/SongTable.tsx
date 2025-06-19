import { Button } from "primereact/button";
import DataTable from "../widgets/DataTable";
import {Toast} from "primereact/toast";
import {useRef} from "react";
import {SongDTO} from "../../generated-skeleton-api";
import {ConfirmDialog, confirmDialog} from "primereact/confirmdialog";

// Define props expected by the component
interface SongTableProps {
    songs: SongDTO[];
    onDeleteSong: (songId: number) => Promise<number | string>;
}

const SongTable = ({ songs, onDeleteSong }: SongTableProps) => {
    const toastRef = useRef<Toast>(null);

    /**
     * Handles deletion of a song by its ID.
     * Shows a toast message based on success or failure.
     * @param songId - ID of the song to delete
     */
    const handleDelete = async (songId: number) => {
        const status = await onDeleteSong(songId);

        if (status === 0) {
            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'info',
                    summary: 'Song deleted',
                    life: 3000
                });
            }
        } else if (status === -1) {  // unknown error
            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'error',
                    summary: 'Delete Failed',
                    detail: 'Could not delete song',
                    life: 3000
                });
            }
        } else {  // conflict
            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'warn',
                    summary: 'Conflict',
                    detail: status ?? 'Song cannot be deleted because it would delete a default playlist.',
                    life: 4000
                });
            }
        }
    };

    /**
     * Open confirmation dialog before deletion.
     */
    const confirmDelete = (songId: number) => {
        confirmDialog({
            message: 'Are you sure you want to delete this song?',
            header: 'Delete Confirmation',
            icon: 'pi pi-exclamation-triangle',
            acceptClassName: 'p-button-danger',
            accept: () => handleDelete(songId)
        });
    };

    return (
        <>
            <Toast ref={toastRef} />
            <ConfirmDialog />
            <DataTable
                header={[
                    {node: 'Title', hideWhenSmall: null, sortable: true},
                    {node: 'Artist', hideWhenSmall: null, sortable: true},
                    {node: 'Duration', hideWhenSmall: 800, sortable: true},
                    {node: 'Action', hideWhenSmall: null, disableFilter: true, grow: 0.5, center_items: true},
                ]}
                data={songs.map((song) => [
                    song.title,
                    song.artist,
                    song.duration,
                    <Button
                        key={`delete${song.id}`}
                        icon="pi pi-trash"
                        onClick={() => confirmDelete(song.id!)}
                        className="list-button p-button-danger"
                        tooltip="Delete Song"
                        severity="danger"
                    />
                ])}
                filterable={true}
            />
        </>
    );
};

export default SongTable;