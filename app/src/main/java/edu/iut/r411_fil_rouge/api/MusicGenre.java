package edu.iut.r411_fil_rouge.api;

/**
 * Énumération représentant les différents genres musicaux disponibles dans l'application.
 * Chaque genre est associé à un identifiant unique dans l'API Deezer et un nom d'affichage.
 */
public enum MusicGenre {
    /** Tous les genres musicaux */
    ALL("Tous les genres", 0),
    /** Genre musical Pop */
    POP("Pop", 132),
    /** Genre musical Rock */
    ROCK("Rock", 152),
    /** Genre musical Rap/Hip Hop */
    RAP("Rap/Hip Hop", 116),
    /** Genre musical Électronique */
    ELECTRONIC("Électronique", 106),
    /** Genre musical Jazz */
    JAZZ("Jazz", 129),
    /** Genre musical Classique */
    CLASSICAL("Classique", 98);

    /** Nom d'affichage du genre */
    private final String displayName;
    /** Identifiant du genre dans l'API Deezer */
    private final int genreId;

    /**
     * Constructeur de l'énumération MusicGenre.
     *
     * @param displayName Le nom d'affichage du genre
     * @param genreId L'identifiant du genre dans l'API Deezer
     */
    MusicGenre(String displayName, int genreId) {
        this.displayName = displayName;
        this.genreId = genreId;
    }

    /**
     * Récupère le nom d'affichage du genre.
     *
     * @return Le nom d'affichage du genre
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Récupère l'identifiant du genre dans l'API Deezer.
     *
     * @return L'identifiant du genre
     */
    public int getGenreId() {
        return genreId;
    }

    /**
     * Retourne la représentation textuelle du genre.
     *
     * @return Le nom d'affichage du genre
     */
    @Override
    public String toString() {
        return displayName;
    }
} 