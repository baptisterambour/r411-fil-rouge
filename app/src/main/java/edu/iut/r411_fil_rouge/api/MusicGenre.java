package edu.iut.r411_fil_rouge.api;

public enum MusicGenre {
    ALL("Tous les genres", 0),
    POP("Pop", 132),
    ROCK("Rock", 152),
    RAP("Rap/Hip Hop", 116),
    ELECTRONIC("Électronique", 106),
    JAZZ("Jazz", 129),
    CLASSICAL("Classique", 98);

    private final String displayName;
    private final int genreId;

    MusicGenre(String displayName, int genreId) {
        this.displayName = displayName;
        this.genreId = genreId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getGenreId() {
        return genreId;
    }

    @Override
    public String toString() {
        return displayName;
    }
} 