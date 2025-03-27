package edu.iut.r411_fil_rouge;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import edu.iut.r411_fil_rouge.api.Track;
import edu.iut.r411_fil_rouge.data.LikedTracksManager;
import edu.iut.r411_fil_rouge.adapters.TrackAdapter;
import edu.iut.r411_fil_rouge.interfaces.ClickableActivity;
import android.app.Activity;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public class LikedListActivity extends AppCompatActivity implements ClickableActivity {
    private LikedTracksManager likedTracksManager;
    private ListView likedListView;
    private TrackAdapter adapter;
    private Spinner sortSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liked_list);

        likedTracksManager = LikedTracksManager.getInstance(this);
        likedListView = findViewById(R.id.liked_list);
        Button returnButton = findViewById(R.id.button);
        sortSpinner = findViewById(R.id.sort_spinner);

        // Configuration du spinner de tri
        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(this,
                R.array.sort_options, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sortSpinner.setAdapter(spinnerAdapter);

        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sortList(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        adapter = new TrackAdapter(this, likedTracksManager.getLikedTracks());
        likedListView.setAdapter(adapter);

        returnButton.setOnClickListener(v -> finish());
        
        // Tri initial
        sortList(0);
    }

    private void sortList(int sortOption) {
        List<Track> tracks = new ArrayList<>(likedTracksManager.getLikedTracks());
        
        switch (sortOption) {
            case 0: // Plus récent
                Collections.sort(tracks, (t1, t2) -> Long.compare(t2.getAddedTimestamp(), t1.getAddedTimestamp()));
                break;
            case 1: // Plus ancien
                Collections.sort(tracks, (t1, t2) -> Long.compare(t1.getAddedTimestamp(), t2.getAddedTimestamp()));
                break;
            case 2: // Ordre alphabétique croissant
                Collections.sort(tracks, (t1, t2) -> t1.getTitle().compareToIgnoreCase(t2.getTitle()));
                break;
            case 3: // Ordre alphabétique décroissant
                Collections.sort(tracks, (t1, t2) -> t2.getTitle().compareToIgnoreCase(t1.getTitle()));
                break;
        }
        
        adapter.updateData(tracks);
    }

    @Override
    public void onTrackRated(Track track, float rating) {
        track.setRating(rating);
        likedTracksManager.updateTrack(track);
        likedTracksManager.saveTracks();
    }

    @Override
    public LikedTracksManager getLikedTracksManager() {
        return likedTracksManager;
    }

    @Override
    public void refreshList() {
        if (adapter != null) {
            // Maintenir le tri actuel lors du rafraîchissement
            sortList(sortSpinner.getSelectedItemPosition());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    @Override
    protected void onPause() {
        super.onPause();
        likedTracksManager.saveTracks();
    }

    @Override
    public Activity getActivity() {
        return this;
    }
}