package edu.iut.r411_fil_rouge;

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

/**
 * Activité affichant la liste des morceaux aimés par l'utilisateur.
 * Permet de trier les morceaux selon plusieurs critères et de gérer leur notation.
 */
public class LikedListActivity extends AppCompatActivity implements ClickableActivity {
    private LikedTracksManager likedTracksManager;
    private ListView likedListView;
    private TrackAdapter adapter;
    private Spinner sortSpinner;

    /**
     * Méthode appelée à la création de l'activité.
     * Initialise les composants UI et configure le tri des morceaux.
     *
     * @param savedInstanceState État précédent de l'activité si existant.
     */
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

    /**
     * Trie la liste des morceaux aimés en fonction de l'option sélectionnée.
     *
     * @param sortOption L'option de tri sélectionnée (0 : récent, 1 : ancien, 2 : alphabétique asc, 3 : alphabétique desc).
     */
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

    /**
     * Met à jour la note d'un morceau aimé.
     *
     * @param track  Le morceau noté.
     * @param rating La nouvelle note attribuée.
     */
    @Override
    public void onTrackRated(Track track, float rating) {
        track.setRating(rating);
        likedTracksManager.updateTrack(track);
        likedTracksManager.saveTracks();
    }

    /**
     * Retourne l'instance du gestionnaire des morceaux aimés.
     *
     * @return LikedTracksManager L'instance du gestionnaire.
     */
    @Override
    public LikedTracksManager getLikedTracksManager() {
        return likedTracksManager;
    }

    /**
     * Rafraîchit la liste des morceaux affichés en maintenant le tri actuel.
     */
    @Override
    public void refreshList() {
        if (adapter != null) {
            // Maintenir le tri actuel lors du rafraîchissement
            sortList(sortSpinner.getSelectedItemPosition());
        }
    }

    /**
     * Méthode appelée lorsque l'activité reprend.
     * Rafraîchit la liste des morceaux.
     */
    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    /**
     * Méthode appelée lorsque l'activité est mise en pause.
     * Sauvegarde l'état des morceaux aimés.
     */
    @Override
    protected void onPause() {
        super.onPause();
        likedTracksManager.saveTracks();
    }

    /**
     * Retourne l'instance de l'activité actuelle.
     *
     * @return Activity L'instance actuelle de l'activité.
     */
    @Override
    public Activity getActivity() {
        return this;
    }
}
