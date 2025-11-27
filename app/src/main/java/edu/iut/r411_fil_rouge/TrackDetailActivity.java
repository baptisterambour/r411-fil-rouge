package edu.iut.r411_fil_rouge;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.RatingBar;
import androidx.appcompat.app.AppCompatActivity;
import com.squareup.picasso.Picasso;
import edu.iut.r411_fil_rouge.api.Track;
import edu.iut.r411_fil_rouge.data.LikedTracksManager;
import com.google.gson.Gson;

/**
 * Activité affichant les détails d'une piste musicale.
 * Cette activité permet de visualiser toutes les informations d'une piste et de la noter.
 */
public class TrackDetailActivity extends AppCompatActivity {

    /** La piste dont les détails sont affichés */
    private Track track;
    /** Gestionnaire des pistes aimées */
    private LikedTracksManager likedTracksManager;

    /**
     * Méthode appelée lors de la création de l'activité.
     * Initialise les vues et charge les données de la piste.
     *
     * @param savedInstanceState L'état sauvegardé de l'activité
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_track_detail);

        likedTracksManager = LikedTracksManager.getInstance(this);

        // Récupérer les données de la track depuis l'intent
        String trackJson = getIntent().getStringExtra("track");
        track = new Gson().fromJson(trackJson, Track.class);

        // Initialiser les vues
        ImageView coverImage = findViewById(R.id.detail_cover);
        TextView titleText = findViewById(R.id.detail_title);
        TextView artistText = findViewById(R.id.detail_artist);
        TextView albumText = findViewById(R.id.detail_album);
        TextView durationText = findViewById(R.id.detail_duration);
        TextView releaseDateText = findViewById(R.id.detail_release_date);
        RatingBar ratingBar = findViewById(R.id.detail_rating);
        Button backButton = findViewById(R.id.back_button);

        // Remplir les vues avec les données
        titleText.setText(track.getTitle());
        artistText.setText(String.format("Artiste : %s", track.getArtistName()));
        albumText.setText(String.format("Album : %s", track.getAlbumName()));
        durationText.setText(String.format("Durée : %d:%02d", track.getDuration() / 60, track.getDuration() % 60));
        releaseDateText.setText(String.format("Date de sortie : %s", track.getReleaseDate()));
        ratingBar.setRating((float) track.getRating());

        Picasso.get()
               .load(track.getAlbumCover())
               .placeholder(R.drawable.ic_launcher_foreground)
               .into(coverImage);

        // Gérer les changements de note
        ratingBar.setOnRatingBarChangeListener((ratingBar1, rating, fromUser) -> {
            if (fromUser) {
                track.setRating(rating);
                likedTracksManager.updateTrack(track);
                likedTracksManager.saveTracks();
            }
        });

        // Gérer le bouton retour
        backButton.setOnClickListener(v -> finish());
    }

    /**
     * Méthode appelée lorsque l'activité passe en arrière-plan.
     * Sauvegarde les modifications apportées à la piste.
     */
    @Override
    protected void onPause() {
        super.onPause();
        likedTracksManager.saveTracks();
    }
} 