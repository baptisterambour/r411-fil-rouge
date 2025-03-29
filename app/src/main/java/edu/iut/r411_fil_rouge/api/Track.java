package edu.iut.r411_fil_rouge.api;

import org.json.JSONException;
import org.json.JSONObject;
import java.util.Objects;

/**
 * Classe représentant une piste musicale dans l'API Deezer.
 * Cette classe permet de stocker et d'accéder à toutes les informations d'une piste musicale.
 */
public class Track {
    /** Identifiant unique de la piste */
    private int id;
    /** Titre de la piste */
    private String title;
    /** URL de l'extrait audio de la piste */
    private String previewUrl;
    /** Lien vers la piste sur Deezer */
    private String link;
    /** URL de la couverture de l'album */
    private String albumCover;
    /** Note attribuée à la piste (0-5) */
    private double rating;
    /** Nom de l'artiste */
    private String artistName;
    /** Nom de l'album */
    private String albumName;
    /** Date de sortie de l'album */
    private String albumReleaseDate;
    /** Durée de la piste en secondes */
    private int duration;
    /** Position de la piste dans l'album */
    private int trackPosition;
    /** Indique si la piste contient des paroles explicites */
    private boolean explicit;
    /** Rang de la piste dans les classements */
    private int rank;
    /** Date de sortie de la piste */
    private String releaseDate;
    /** Tempo de la piste en BPM */
    private int bpm;
    /** URL de la photo de l'artiste */
    private String artistPicture;
    /** Timestamp d'ajout de la piste */
    private long addedTimestamp;

    /**
     * Constructeur vide nécessaire pour la désérialisation JSON.
     * Initialise le timestamp d'ajout à l'heure actuelle.
     */
    public Track() {
        this.addedTimestamp = System.currentTimeMillis();
    }

    /**
     * Constructeur de la classe Track.
     * Crée une instance de Track à partir d'un objet JSON.
     *
     * @param json L'objet JSON contenant les données de la piste
     * @throws JSONException Si les données JSON sont invalides ou manquantes
     */
    public Track(JSONObject json) throws JSONException {
        this(json, false);
    }

    /**
     * Constructeur de la classe Track avec option de récupération des détails.
     *
     * @param json L'objet JSON contenant les données de la piste
     * @param fetchDetails Indique si les détails supplémentaires doivent être récupérés
     * @throws JSONException Si les données JSON sont invalides ou manquantes
     */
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
        this.rating = 0.0;
        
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

    /**
     * Récupère l'URL de l'extrait audio.
     *
     * @return L'URL de l'extrait audio
     */
    public String getPreviewUrl() {
        return previewUrl;
    }

    /**
     * Récupère le titre de la piste.
     *
     * @return Le titre de la piste
     */
    public String getTitle() {
        return title;
    }

    /**
     * Récupère le lien vers Deezer.
     *
     * @return Le lien vers la piste sur Deezer
     */
    public String getLink() {
        return link;
    }

    /**
     * Récupère l'URL de la couverture de l'album.
     *
     * @return L'URL de la couverture
     */
    public String getAlbumCover() {
        return albumCover;
    }

    /**
     * Récupère la note de la piste.
     *
     * @return La note (0-5)
     */
    public double getRating() {
        return rating;
    }

    /**
     * Récupère le nom de l'artiste.
     *
     * @return Le nom de l'artiste
     */
    public String getArtistName() { return artistName; }

    /**
     * Récupère le nom de l'album.
     *
     * @return Le nom de l'album
     */
    public String getAlbumName() { return albumName; }

    /**
     * Récupère la date de sortie de l'album.
     *
     * @return La date de sortie
     */
    public String getAlbumReleaseDate() { return albumReleaseDate; }

    /**
     * Récupère la durée de la piste.
     *
     * @return La durée en secondes
     */
    public int getDuration() { return duration; }

    /**
     * Récupère la position de la piste dans l'album.
     *
     * @return La position dans l'album
     */
    public int getTrackPosition() { return trackPosition; }

    /**
     * Récupère l'identifiant de la piste.
     *
     * @return L'identifiant unique
     */
    public int getId() { return id; }

    /**
     * Vérifie si la piste contient des paroles explicites.
     *
     * @return true si la piste est explicite
     */
    public boolean isExplicit() { return explicit; }

    /**
     * Récupère le rang de la piste.
     *
     * @return Le rang dans les classements
     */
    public int getRank() { return rank; }

    /**
     * Récupère la date de sortie de la piste.
     *
     * @return La date de sortie
     */
    public String getReleaseDate() { return releaseDate; }

    /**
     * Récupère le tempo de la piste.
     *
     * @return Le tempo en BPM
     */
    public int getBpm() { return bpm; }

    /**
     * Récupère l'URL de la photo de l'artiste.
     *
     * @return L'URL de la photo
     */
    public String getArtistPicture() { return artistPicture; }

    /**
     * Récupère le timestamp d'ajout de la piste.
     *
     * @return Le timestamp d'ajout
     */
    public long getAddedTimestamp() {
        return addedTimestamp;
    }

    /**
     * Définit le titre de la piste.
     *
     * @param title Le nouveau titre
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Définit l'URL de l'extrait audio.
     *
     * @param previewUrl La nouvelle URL
     */
    public void setPreviewUrl(String previewUrl) {
        this.previewUrl = previewUrl;
    }

    /**
     * Définit le lien vers Deezer.
     *
     * @param link Le nouveau lien
     */
    public void setLink(String link) {
        this.link = link;
    }

    /**
     * Définit l'URL de la couverture de l'album.
     *
     * @param albumCover La nouvelle URL
     */
    public void setAlbumCover(String albumCover) {
        this.albumCover = albumCover;
    }

    /**
     * Définit le timestamp d'ajout de la piste.
     *
     * @param addedTimestamp Le nouveau timestamp
     */
    public void setAddedTimestamp(long addedTimestamp) {
        this.addedTimestamp = addedTimestamp;
    }

    /**
     * Retourne une représentation textuelle de la piste.
     *
     * @return Une chaîne contenant les informations principales de la piste
     */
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

    /**
     * Compare deux pistes pour l'égalité.
     * Deux pistes sont considérées égales si elles ont le même titre et la même URL d'extrait.
     *
     * @param o L'objet à comparer
     * @return true si les pistes sont égales, false sinon
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Track track = (Track) o;
        return title.equals(track.title) && previewUrl.equals(track.previewUrl);
    }

    /**
     * Calcule le code de hachage de la piste.
     *
     * @return Le code de hachage
     */
    @Override
    public int hashCode() {
        return Objects.hash(title, previewUrl);
    }

    /**
     * Définit la note de la piste.
     *
     * @param rating La nouvelle note (0-5)
     */
    public void setRating(float rating) {
        this.rating = rating;
    }
}
