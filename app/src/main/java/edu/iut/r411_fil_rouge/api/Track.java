package edu.iut.r411_fil_rouge.api;

import org.json.JSONException;
import org.json.JSONObject;
import java.util.Objects;

public class Track {
    private int id;
    private String title;
    private String previewUrl;
    private String link;
    private String albumCover;
    private double rating;
    private String artistName;
    private String albumName;
    private String albumReleaseDate;
    private int duration;
    private int trackPosition;
    private boolean explicit;
    private int rank;
    private String releaseDate;
    private int bpm;
    private String artistPicture;
    private long addedTimestamp;

    public Track() {
        // Constructeur vide nécessaire pour Gson
        this.addedTimestamp = System.currentTimeMillis();
    }

    public Track(JSONObject json) throws JSONException {
        this(json, false);
    }

    public Track(JSONObject json, boolean fetchDetails) throws JSONException {
        this.addedTimestamp = System.currentTimeMillis();
        this.id = json.getInt("id");
        this.title = json.getString("title");
        this.previewUrl = json.optString("preview", "Aucun extrait disponible");
        this.link = json.getString("link");
        this.duration = json.optInt("duration", 0);
        this.trackPosition = json.optInt("track_position", 0);
        this.explicit = json.optBoolean("explicit_lyrics", false);
        this.rank = json.optInt("rank", 0);
        this.rating = 0.0; // Initialisation explicite
        
        JSONObject album = json.getJSONObject("album");
        this.albumCover = album.getString("cover_big");
        this.albumName = album.getString("title");
        this.releaseDate = album.optString("release_date", "Date inconnue");
        
        JSONObject artist = json.getJSONObject("artist");
        this.artistName = artist.getString("name");
        this.artistPicture = artist.optString("picture_big", "");

        if (fetchDetails) {
            this.bpm = json.optInt("bpm", 0);
        }
    }

    /** GETTER **/
    public String getPreviewUrl() {
        return previewUrl;
    }

    public String getTitle() {
        return title;
    }

    public String getLink() {
        return link;
    }

    public String getAlbumCover() {
        return albumCover;
    }

    public double getRating() {
        return rating;
    }

    public String getArtistName() { return artistName; }
    public String getAlbumName() { return albumName; }
    public String getAlbumReleaseDate() { return albumReleaseDate; }
    public int getDuration() { return duration; }
    public int getTrackPosition() { return trackPosition; }
    public int getId() { return id; }
    public boolean isExplicit() { return explicit; }
    public int getRank() { return rank; }
    public String getReleaseDate() { return releaseDate; }
    public int getBpm() { return bpm; }
    public String getArtistPicture() { return artistPicture; }
    public long getAddedTimestamp() {
        return addedTimestamp;
    }

    /** SETTER **/
    public void setTitle(String title) {
        this.title = title;
    }

    public void setPreviewUrl(String previewUrl) {
        this.previewUrl = previewUrl;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public void setAlbumCover(String albumCover) {
        this.albumCover = albumCover;
    }

    public void setAddedTimestamp(long addedTimestamp) {
        this.addedTimestamp = addedTimestamp;
    }

    @Override
    public String toString() {
        return "Track{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", artist='" + artistName + '\'' +
                ", album='" + albumName + '\'' +
                ", duration=" + duration +
                ", rank=" + rank +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Track track = (Track) o;
        return title.equals(track.title) && previewUrl.equals(track.previewUrl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, previewUrl);
    }

    public void setRating(float rating) {
        this.rating = rating;
    }
}
