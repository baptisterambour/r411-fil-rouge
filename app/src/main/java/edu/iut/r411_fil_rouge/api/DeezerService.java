package edu.iut.r411_fil_rouge.api;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Random;

public class DeezerService {
    private static final Random random = new Random();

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

    public static Track getRandomTrack(int artistId) throws Exception {
        String response = DeezerAPI.get("/artist/" + artistId + "/top?limit=10");
        JSONObject jsonResponse = new JSONObject(response);
        JSONArray tracksArray = jsonResponse.getJSONArray("data");

        if (tracksArray.length() > 0) {
            JSONObject randomTrackJson = tracksArray.getJSONObject(random.nextInt(tracksArray.length()));
            return new Track(randomTrackJson);
        }
        return null;
    }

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

