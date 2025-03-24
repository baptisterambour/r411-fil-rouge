package edu.iut.r411_fil_rouge.interfaces;

import android.app.Activity;
import android.content.Context;

import edu.iut.r411_fil_rouge.api.Track;
import edu.iut.r411_fil_rouge.data.LikedTracksManager;

public interface ClickableActivity {
    void onTrackRated(Track track, float rating);
    LikedTracksManager getLikedTracksManager();
    void refreshList();

    Activity getActivity();
} 