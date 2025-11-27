package edu.iut.r411_fil_rouge.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import edu.iut.r411_fil_rouge.api.Track;
import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestionnaire des pistes aimées par l'utilisateur.
 * Cette classe implémente le pattern Singleton pour gérer l'état global des pistes aimées.
 * Elle utilise SharedPreferences pour persister les données localement.
 */
public class LikedTracksManager {
    /** Instance unique du gestionnaire */
    private static LikedTracksManager instance;
    /** Liste des pistes aimées */
    private List<Track> likedTracks;
    /** Contexte de l'application */
    private final Context context;
    /** Nom du fichier de préférences */
    private static final String PREFS_NAME = "LikedTracks";
    /** Clé pour stocker les pistes dans les préférences */
    private static final String TRACKS_KEY = "tracks";
    /** Instance de Gson pour la sérialisation/désérialisation JSON */
    private final Gson gson;

    /**
     * Constructeur privé de la classe.
     * Initialise le gestionnaire avec le contexte de l'application.
     *
     * @param context Le contexte de l'application
     */
    private LikedTracksManager(Context context) {
        this.context = context.getApplicationContext();
        this.gson = new GsonBuilder()
                .serializeNulls()
                .create();
        loadTracks();
    }

    /**
     * Récupère l'instance unique du gestionnaire.
     *
     * @param context Le contexte de l'application
     * @return L'instance unique du gestionnaire
     */
    public static synchronized LikedTracksManager getInstance(Context context) {
        if (instance == null) {
            instance = new LikedTracksManager(context);
        }
        return instance;
    }

    /**
     * Ajoute une piste à la liste des pistes aimées.
     *
     * @param track La piste à ajouter
     */
    public void addTrack(Track track) {
        if (!likedTracks.contains(track)) {
            track.setAddedTimestamp(System.currentTimeMillis());
            likedTracks.add(track);
            saveTracks();
        }
    }

    /**
     * Met à jour une piste dans la liste des pistes aimées.
     *
     * @param track La piste à mettre à jour
     */
    public void updateTrack(Track track) {
        int index = likedTracks.indexOf(track);
        if (index != -1) {
            likedTracks.set(index, track);
            saveTracks();
        }
    }

    /**
     * Récupère la liste des pistes aimées.
     *
     * @return Une copie de la liste des pistes aimées
     */
    public List<Track> getLikedTracks() {
        return new ArrayList<>(likedTracks);
    }

    /**
     * Sauvegarde les pistes aimées dans les préférences.
     */
    public void saveTracks() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String json = gson.toJson(likedTracks);
        prefs.edit().putString(TRACKS_KEY, json).apply();
    }

    /**
     * Charge les pistes aimées depuis les préférences.
     */
    private void loadTracks() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(TRACKS_KEY, "[]");
        Type type = new TypeToken<ArrayList<Track>>(){}.getType();
        try {
            likedTracks = gson.fromJson(json, type);
            if (likedTracks == null) {
                likedTracks = new ArrayList<>();
            }
        } catch (Exception e) {
            Log.e("LikedTracksManager", "Error loading tracks", e);
            likedTracks = new ArrayList<>();
        }
    }

    /**
     * Efface toutes les pistes aimées.
     */
    public void clearTracks() {
        likedTracks.clear();
        saveTracks();
    }
}