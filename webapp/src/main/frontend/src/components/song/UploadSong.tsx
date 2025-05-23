import React, { useRef, useState } from "react";
import {SongControllerApi, SongCreateDTO, SongDTO} from "../../generated-skeleton-api";
import {Toast} from "primereact/toast";

// Define component props interface
interface UploadSongProps {
    onSongUploaded: (song: SongDTO) => void;
}

const UploadSong = ({ onSongUploaded }: UploadSongProps) => {
    const toastRef = useRef<Toast>(null);
    const [file, setFile] = useState<File | null>(null);
    const [title, setTitle] = useState<string>("");
    const [artist, setArtist] = useState<string>("");
    const [duration, setDuration] = useState<number | null>(null);
    const [isUploading, setIsUploading] = useState<boolean>(false);

    /**
     * Handles file selection and metadata extraction
     * @param e - File input change event
     */
    const handleFileChange = async (e: React.ChangeEvent<HTMLInputElement>) => {
        const selectedFile = e.target.files?.[0];
        if (!selectedFile) return;

        setFile(selectedFile);

        // Extract metadata from MP3
        try {
            const metadata = await readMetadata(selectedFile);
            setTitle(metadata.title);
            setArtist(metadata.artist);
            setDuration(metadata.duration);
        } catch (error) {
            console.error('Error reading metadata:', error);
            // Fallback to filename
            setTitle(selectedFile.name.replace(/\.[^/.]+$/, ""));
            setArtist("Unknown Artist");
            setDuration(null);
        }
    };

    /**
     * Extracts title, artist and duration from an MP3 file
     * @param file - MP3 file to extract metadata from
     * @returns Object with title, artist, and duration
     */
    const readMetadata = async (file: File): Promise<{ title: string; artist: string; duration: number }> => {
        return new Promise((resolve, reject) => {
            const audio = new Audio();
            const url = URL.createObjectURL(file);
            audio.src = url;

            audio.addEventListener('loadedmetadata', () => {
                // Get duration from audio element
                const duration = Math.round(audio.duration);

                // Try to extract title and artist from filename
                const filename = file.name.replace(/\.[^/.]+$/, "");
                let title = filename;
                let artist = "Unknown Artist";

                // Common patterns: "Artist - Title" or "Artist_Title" or "Title - Artist"
                if (filename.includes(' - ')) {
                    const parts = filename.split(' - ');
                    if (parts.length >= 2) {
                        // Assume first part is artist, second is title
                        artist = parts[0].trim();
                        title = parts.slice(1).join(' - ').trim();
                    }
                } else if (filename.includes('_')) {
                    const parts = filename.split('_');
                    if (parts.length >= 2) {
                        artist = parts[0].trim();
                        title = parts.slice(1).join(' ').trim();
                    }
                }

                // Clean up the strings
                title = title.replace(/[_\-]+/g, ' ').trim();
                artist = artist.replace(/[_\-]+/g, ' ').trim();

                URL.revokeObjectURL(url);
                resolve({ title, artist, duration });
            });

            audio.addEventListener('error', () => {
                URL.revokeObjectURL(url);
                reject(new Error('Could not load audio file'));
            });
        });
    };

    /**
    * Uploads the selected song to the backend API
    */
    const handleUpload = async () => {
        if (!file || !title || !artist || duration == null) return;

        setIsUploading(true);

        try {
            const songController = new SongControllerApi();
            // Convert file to base64 string for DTO - TODO: might need to change
            const base64String = await fileToBase64(file);
            const chunkSize = 100000; // Example chunk size (100 KB base64 chunks)
            const chunks = base64String.match(new RegExp(`.{1,${chunkSize}}`, 'g')) || [];

            const newSong: SongCreateDTO = {
                artist: artist,
                title: title,
                duration: duration,
                songData: chunks,
            };

            const response = await songController.createSong({songCreateDTO: newSong}, {withCredentials: true});
            const createdSong = response.data; // Assuming the API returns the created song

            // Add the new song to the parent's state
            onSongUploaded(createdSong);

            // Reset form
            setFile(null);
            setTitle("");
            setArtist("");
            setDuration(null);

            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'info',
                    summary: 'Success',
                    detail: 'Song uploaded successfully.',
                    life: 3000
                });
            }
        } catch (error) {
            console.error('Upload error:', error);
            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'error',
                    summary: 'Uploading Failed',
                    detail: 'Could not upload song',
                    life: 3000
                });
            }
        }
        setIsUploading(false);
    };

    /**
     * Converts a file into a base64 encoded string
     * @param file - The file to convert
     * @returns Promise with base64 string
     */
    const fileToBase64 = (file: File): Promise<string> => {
        return new Promise((resolve, reject) => {
            const reader = new FileReader();
            reader.onload = () => {
                const base64 = (reader.result as string).split(",")[1];
                resolve(base64);
            };
            reader.onerror = reject;
            reader.readAsDataURL(file);
        });
    };

    return (
        <>
            <Toast ref={toastRef} />
            <div className="w-full bg-[#5C5696] p-6">
                <div className="bg-white rounded-xl shadow-lg border border-gray-200 overflow-hidden">
                    {/* Header */}
                    <div className="px-8 py-6" style={{ background: 'linear-gradient(90deg, #5C5696, #726AAE)' }}>
                    <h2 className="text-2xl font-bold text-white flex items-center gap-3">
                        {/* render vertical upload icon */}
                            <svg className="w-6 h-6" fill="currentColor" viewBox="0 0 20 20">
                                <path fillRule="evenodd"
                                      d="M3 17a1 1 0 011-1h12a1 1 0 110 2H4a1 1 0 01-1-1zm3.293-7.707a1 1 0 011.414 0L9 10.586V3a1 1 0 112 0v7.586l1.293-1.293a1 1 0 111.414 1.414l-3 3a1 1 0 01-1.414 0l-3-3a1 1 0 010-1.414z"
                                      clipRule="evenodd"/>
                            </svg>
                            Upload Song
                        </h2>
                        <p className="text-purple-100 mt-1">Add your music to the collection</p>
                    </div>

                    {/* Main Content */}
                    <div className="p-8">
                        <div className="grid grid-cols-1 lg:grid-cols-5 gap-8 items-end">
                            {/* File Upload Section */}
                            <div className="lg:col-span-1">
                                <label className="block text-sm font-medium text-gray-700 mb-3">
                                    Select File
                                </label>
                                <div className="relative">
                                    <input
                                        id="fileInput"
                                        type="file"
                                        accept="audio/mpeg"
                                        className="hidden"
                                        onChange={handleFileChange}
                                    />
                                    <button
                                        onClick={() => document.getElementById("fileInput")?.click()}
                                        className="w-full h-12 px-4 bg-gray-50 border-2 border-dashed border-gray-300 rounded-lg hover:border-[#5C5696] hover:bg-[#ECEBFA] transition-all duration-200 flex items-center justify-center gap-2 text-gray-600 hover:text-[#5C5696]"
                                    >
                                        {/* renders small upload icon in file selection */}
                                        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2}
                                                  d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12"/>
                                        </svg>
                                        {file ? file.name.substring(0, 15) + "..." : "Choose MP3"}
                                    </button>
                                </div>
                            </div>

                            {/* Title Input */}
                            <div className="lg:col-span-1">
                                <label htmlFor="title" className="block text-sm font-medium text-gray-700 mb-3">
                                    Title
                                </label>
                                <input
                                    id="title"
                                    type="text"
                                    value={title}
                                    onChange={(e) => setTitle(e.target.value)}
                                    className="w-full h-12 px-4 border border-gray-300 rounded-lg focus:ring-2 focus:ring-[#5C5696] focus:border-[#5C5696] transition-colors duration-200"
                                    placeholder="Enter song title"
                                />
                            </div>

                            {/* Artist Input */}
                            <div className="lg:col-span-1">
                                <label htmlFor="artist" className="block text-sm font-medium text-gray-700 mb-3">
                                    Artist
                                </label>
                                <input
                                    id="artist"
                                    type="text"
                                    value={artist}
                                    onChange={(e) => setArtist(e.target.value)}
                                    className="w-full h-12 px-4 border border-gray-300 rounded-lg focus:ring-2 focus:ring-[#5C5696] focus:border-[#5C5696] transition-colors duration-200"
                                    placeholder="Enter artist name"
                                />
                            </div>

                            {/* Duration Input */}
                            <div className="lg:col-span-1">
                                <label htmlFor="duration" className="block text-sm font-medium text-gray-700 mb-3">
                                    Duration (sec)
                                </label>
                                <input
                                    id="duration"
                                    type="number"
                                    value={duration || ""}
                                    onChange={(e) => setDuration(e.target.value ? parseInt(e.target.value) : null)}
                                    className="w-full h-12 px-4 border border-gray-300 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-purple-500 transition-colors duration-200"
                                    placeholder="0"
                                    min="0"
                                />
                            </div>

                            {/* Upload Button */}
                            <div className="lg:col-span-1">
                                <button
                                    onClick={handleUpload}
                                    disabled={!file || isUploading}
                                    className="w-full h-12 text-white font-medium rounded-lg focus:ring-4 focus:ring-purple-200 disabled:opacity-50 disabled:cursor-not-allowed transition-all duration-200 flex items-center justify-center gap-2"
                                    style={{
                                        background: !file || isUploading ? '#9CA3AF' : 'linear-gradient(90deg, #5C5696, #726AAE)',
                                        opacity: !file || isUploading ? 0.5 : 1
                                    }}
                                >
                                    {isUploading ? (
                                        <>
                                            <svg className="animate-spin w-4 h-4" fill="none" viewBox="0 0 24 24">
                                                <circle className="opacity-25" cx="12" cy="12" r="10"
                                                        stroke="currentColor" strokeWidth="4"></circle>
                                                <path className="opacity-75" fill="currentColor"
                                                      d="m4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                                            </svg>
                                            Uploading...
                                        </>
                                    ) : (
                                        <>
                                            <svg className="w-4 h-4" fill="none" stroke="currentColor"
                                                 viewBox="0 0 24 24">
                                                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2}
                                                      d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M9 12l2 2 4-4"/>
                                            </svg>
                                            Upload
                                        </>
                                    )}
                                </button>
                            </div>
                        </div>

                        {/* File Info Display */}
                        {file && (
                            <div className="mt-6 p-4 bg-green-50 border border-green-200 rounded-lg">
                                <div className="flex items-center gap-2 text-green-800">
                                    <svg className="w-5 h-5" fill="currentColor" viewBox="0 0 20 20">
                                        <path fillRule="evenodd"
                                              d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z"
                                              clipRule="evenodd"/>
                                    </svg>
                                    <span className="font-medium">File selected:</span>
                                    <span>{file.name}</span>
                                    <span
                                        className="text-green-600">({(file.size / (1024 * 1024)).toFixed(2)} MB)</span>
                                </div>
                            </div>
                        )}
                    </div>
                </div>
            </div>
        </>
    );
};

export default UploadSong;