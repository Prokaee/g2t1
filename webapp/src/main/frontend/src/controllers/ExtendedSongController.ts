import {BaseAPI} from "../generated-skeleton-api/base";

/**
 * ExtendedSongController
 * This class extends BaseAPI to add a custom `uploadSong` method.
 *
 * Why we extend BaseAPI:
 * - We need access to `axios` and `basePath`, which are protected members of BaseAPI.
 * - By subclassing it directly, we can legally use those members inside our custom method.
 */
export class ExtendedSongController extends BaseAPI {

    /**
     * uploadSong
     * Sends a multipart/form-data request to upload an audio file with metadata.
     *
     * @param formData - A FormData object containing the MP3 file and metadata blob.
     * @returns the response data from the server.
     */
    async uploadSong(formData: FormData) {
        const response = await this.axios.post(this.basePath + "/api/song", formData, {
            headers: {"Content-Type": "multipart/form-data"},
            withCredentials: true,
        });
        return response.data;
    }
}