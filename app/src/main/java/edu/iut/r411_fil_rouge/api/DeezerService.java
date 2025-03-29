package edu.iut.r411_fil_rouge.api;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Random;

/**
 * Service pour interagir avec l'API Deezer.
 * Cette classe fournit des méthodes pour récupérer des informations sur les genres, artistes et pistes.
 */
public class DeezerService {
    /** Générateur de nombres aléatoires pour la sélection aléatoire */
    private static final Random random = new Random();

    /**
     * Récupère un genre musical aléatoire depuis l'API Deezer.
     *
     * @return Un objet Genre représentant un genre musical aléatoire
     * @throws Exception Si une erreur survient lors de la requête
     */
    public static Genre getRandomGenre() throws Exception {
        String response = DeezerAPI.get("/genre");
        JSONObject jsonResponse = new JSONObject(response);
        JSONArray genresArray = jsonResponse.getJSONArray("data");

        if (genresArray.length() > 0) {
            JSONObject randomGenreJson = genresArray.getJSONObject(random.nextInt(genresArray.length()));
            return new Genre(randomGenreJson);
        }
        return null;
    }

    /**
     * Récupère un artiste aléatoire pour un genre musical donné.
     *
     * @param genreId L'identifiant du genre musical
     * @return Un objet Artist représentant un artiste aléatoire du genre
     * @throws Exception Si une erreur survient lors de la requête
     */
    public static Artist getRandomArtist(int genreId) throws Exception {
        String response = DeezerAPI.get("/genre/" + genreId + "/artists");
        JSONObject jsonResponse = new JSONObject(response);
        JSONArray artistsArray = jsonResponse.getJSONArray("data");

        if (artistsArray.length() > 0) {
            JSONObject randomArtistJson = artistsArray.getJSONObject(random.nextInt(artistsArray.length()));
            return new Artist(randomArtistJson);
        }
        return null;
    }

    /**
     * Récupère les détails d'une piste spécifique.
     *
     * @param trackId L'identifiant de la piste
     * @return Un objet Track contenant tous les détails de la piste
     * @throws Exception Si une erreur survient lors de la requête
     */
    public static Track getTrackDetails(int trackId) throws Exception {
        String response = DeezerAPI.get("/track/" + trackId);
        JSONObject trackJson = new JSONObject(response);
        return new Track(trackJson, true); // true indique qu'on veut tous les détails
    }

    /**
     * Récupère une piste aléatoire d'un artiste.
     *
     * @param artistId L'identifiant de l'artiste
     * @return Un objet Track représentant une piste aléatoire de l'artiste
     * @throws Exception Si une erreur survient lors de la requête
     */
    public static Track getRandomTrack(int artistId) throws Exception {
        String response = DeezerAPI.get("/artist/" + artistId + "/top?limit=10");
        JSONObject jsonResponse = new JSONObject(response);
        JSONArray tracksArray = jsonResponse.getJSONArray("data");

        if (tracksArray.length() > 0) {
            JSONObject randomTrackJson = tracksArray.getJSONObject(random.nextInt(tracksArray.length()));
            // Récupérer l'ID de la track et faire un appel supplémentaire pour avoir tous les détails
            int trackId = randomTrackJson.getInt("id");
            return getTrackDetails(trackId);
        }
        return null;
    }

    /**
     * Récupère une piste aléatoire filtrée par genre.
     *
     * @param genre Le genre musical pour filtrer les pistes
     * @return Un objet Track représentant une piste aléatoire du genre spécifié
     * @throws Exception Si une erreur survient lors de la requête
     */
    public static Track getRandomFilteredTrack(MusicGenre genre) throws Exception {
        if (genre == MusicGenre.ALL || genre == null) {
            return getRandomFilteredTrack();
        }

        Artist artist = getRandomArtist(genre.getGenreId());
        if (artist == null) {
            return null;
        }

        return getRandomTrack(artist.getId());
    }

    /**
     * Récupère une piste aléatoire sans filtre de genre.
     *
     * @return Un objet Track représentant une piste aléatoire
     * @throws Exception Si une erreur survient lors de la requête
     */
    public static Track getRandomFilteredTrack() throws Exception {
        Genre genre = getRandomGenre();
        if (genre == null)
            return null;

        Artist artist = getRandomArtist(genre.getId());
        if (artist == null)
            return null;

        Track track = getRandomTrack(artist.getId());
        return track;
    }
}

