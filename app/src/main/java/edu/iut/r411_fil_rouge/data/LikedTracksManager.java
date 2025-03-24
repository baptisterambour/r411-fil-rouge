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

public class LikedTracksManager {
    private static LikedTracksManager instance;
    private List<Track> likedTracks;
    private final Context context;
    private static final String PREFS_NAME = "LikedTracks";
    private static final String TRACKS_KEY = "tracks";
    private final Gson gson;

    private LikedTracksManager(Context context) {
        this.context = context.getApplicationContext();
        this.gson = new GsonBuilder()
                .serializeNulls()
                .create();
        loadTracks();
    }

    public static synchronized LikedTracksManager getInstance(Context context) {
        if (instance == null) {
            instance = new LikedTracksManager(context);
        }
        return instance;
    }

    public void addTrack(Track track) {
        if (!likedTracks.contains(track)) {
            track.setAddedTimestamp(System.currentTimeMillis());
            likedTracks.add(track);
            saveTracks();
        }
    }

    public void updateTrack(Track track) {
        int index = likedTracks.indexOf(track);
        if (index != -1) {
            likedTracks.set(index, track);
            saveTracks();
        }
    }

    public List<Track> getLikedTracks() {
        return new ArrayList<>(likedTracks);
    }

    public void saveTracks() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String json = gson.toJson(likedTracks);
        prefs.edit().putString(TRACKS_KEY, json).apply();
    }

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

    public void clearTracks() {
        likedTracks.clear();
        saveTracks();
    }
}