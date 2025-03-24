package edu.iut.r411_fil_rouge;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.squareup.picasso.Picasso;

import edu.iut.r411_fil_rouge.api.DeezerService;
import edu.iut.r411_fil_rouge.api.Track;

import java.io.IOException;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private Track track;
    private TextView titleTextView;
    private ImageView albumCoverImageView;
    private CardView cardView;
    private FloatingActionButton likeButton, dislikeButton, playPauseButton;
    private MediaPlayer mediaPlayer;
    private boolean isPlaying = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // Initialiser les vues
        titleTextView = findViewById(R.id.main_text_view);
        albumCoverImageView = findViewById(R.id.album_cover);
        cardView = findViewById(R.id.card_view);
        likeButton = findViewById(R.id.like_button);
        dislikeButton = findViewById(R.id.dislike_button);
        playPauseButton = findViewById(R.id.play_pause_button);
        
        // État initial
        titleTextView.setText("Chargement en cours...");
        
        // Configurer les listeners
        likeButton.setOnClickListener(v -> handleSwipe(true));
        dislikeButton.setOnClickListener(v -> handleSwipe(false));
        playPauseButton.setOnClickListener(v -> togglePlayPause());
        
        // Désactiver les boutons jusqu'à ce que le contenu soit chargé
        setButtonsEnabled(false);
        
        // Lancer le thread pour récupérer les données
        loadNewTrack();
    }
    
    private void loadNewTrack() {
        // Réinitialiser l'état de l'UI
        titleTextView.setText("Chargement en cours...");
        albumCoverImageView.setImageResource(android.R.drawable.ic_menu_gallery);
        setButtonsEnabled(false);
        releaseMediaPlayer();
        
        Runnable runnable = () -> {
            try {
                // Récupérer une piste aléatoire depuis l'API Deezer
                Track newTrack = DeezerService.getRandomFilteredTrack();
                Log.i("Track", newTrack.toString());

                track = newTrack;

                // Mettre à jour l'interface utilisateur sur le thread UI
                runOnUiThread(() -> {
                    // Afficher le titre de la musique une fois qu'il est disponible
                    titleTextView.setText(track.getTitle());
                    
                    // Charger l'image de couverture de l'album avec Picasso
                    Picasso.get()
                           .load(track.getAlbumCover())
                           .placeholder(android.R.drawable.ic_menu_gallery)
                           .error(android.R.drawable.ic_menu_close_clear_cancel)
                           .into(albumCoverImageView);
                    
                    // Activer les boutons
                    setButtonsEnabled(true);
                    
                    // Préparer le MediaPlayer
                    prepareMediaPlayer();
                });
                
            } catch (Exception e) {
                // En cas d'erreur, afficher un message sur l'interface utilisateur
                runOnUiThread(() -> {
                    titleTextView.setText("Erreur lors du chargement");
                    setButtonsEnabled(false);
                });
                Log.e("Err", e.toString());
            }
        };
        
        Executors.newSingleThreadExecutor().execute(runnable);
    }
    
    private void prepareMediaPlayer() {
        // Libérer les ressources si un MediaPlayer existe déjà
        releaseMediaPlayer();
        
        // Créer un nouveau MediaPlayer
        mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
        
        try {
            mediaPlayer.setDataSource(track.getPreviewUrl());
            mediaPlayer.prepare();
            
            // Mettre à jour le bouton une fois la préparation terminée
            playPauseButton.setImageResource(android.R.drawable.ic_media_play);
            isPlaying = false;
            
            // Ajouter un listener pour la fin de lecture
            mediaPlayer.setOnCompletionListener(mp -> {
                playPauseButton.setImageResource(android.R.drawable.ic_media_play);
                isPlaying = false;
            });
            
        } catch (IOException e) {
            Log.e("MediaPlayer", "Erreur lors de la préparation du MediaPlayer", e);
            playPauseButton.setEnabled(false);
        }
    }
    
    private void togglePlayPause() {
        if (mediaPlayer == null) {
            return;
        }
        
        if (isPlaying) {
            // Mettre en pause
            mediaPlayer.pause();
            playPauseButton.setImageResource(android.R.drawable.ic_media_play);
        } else {
            // Lire
            mediaPlayer.start();
            playPauseButton.setImageResource(android.R.drawable.ic_media_pause);
        }
        
        isPlaying = !isPlaying;
    }
    
    private void handleSwipe(boolean isLike) {
        // Définir la direction de l'animation
        float targetX = isLike ? 1000 : -1000;
        
        // Créer et configurer l'animation
        ObjectAnimator animator = ObjectAnimator.ofFloat(cardView, "translationX", 0f, targetX);
        animator.setDuration(300);
        animator.setInterpolator(new AccelerateInterpolator());
        
        // Ajouter un listener pour charger une nouvelle piste une fois l'animation terminée
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                
                // Réinitialiser la position de la carte
                cardView.setTranslationX(0f);
                
                // Charger une nouvelle piste
                loadNewTrack();
            }
        });
        
        // Démarrer l'animation
        animator.start();
    }
    
    private void setButtonsEnabled(boolean enabled) {
        likeButton.setEnabled(enabled);
        dislikeButton.setEnabled(enabled);
        playPauseButton.setEnabled(enabled);
    }
    
    private void releaseMediaPlayer() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
            isPlaying = false;
        }
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        // Mettre en pause la lecture si l'application passe en arrière-plan
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            playPauseButton.setImageResource(android.R.drawable.ic_media_play);
            isPlaying = false;
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Libérer les ressources du MediaPlayer
        releaseMediaPlayer();
    }
}