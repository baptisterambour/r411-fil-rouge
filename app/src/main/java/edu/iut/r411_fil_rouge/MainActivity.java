package edu.iut.r411_fil_rouge;

import static android.icu.number.NumberRangeFormatter.with;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import androidx.core.content.ContextCompat;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.messaging.FirebaseMessaging;
import com.squareup.picasso.Picasso;

import edu.iut.r411_fil_rouge.api.DeezerService;
import edu.iut.r411_fil_rouge.api.Track;
import edu.iut.r411_fil_rouge.data.LikedTracksManager;
import edu.iut.r411_fil_rouge.api.MusicGenre;
import kotlinx.coroutines.channels.Channel;

import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import java.io.IOException;
import java.util.concurrent.Executors;

/**
 * Activité principale de l'application.
 * Cette activité gère l'affichage et l'interaction avec les pistes musicales.
 */
public class MainActivity extends AppCompatActivity {

    /** La piste musicale actuellement affichée */
    private Track track;
    /** Vue affichant le titre de la piste */
    private TextView titleTextView;
    /** Vue affichant la couverture de l'album */
    private ImageView albumCoverImageView;
    /** Carte contenant les informations de la piste */
    private CardView cardView;
    /** Boutons d'action */
    private FloatingActionButton likeButton, dislikeButton, playPauseButton, showLikedListButton, refreshButton;
    /** Lecteur audio pour la prévisualisation */
    private MediaPlayer mediaPlayer;
    /** État de lecture de la piste */
    private boolean isPlaying = false;
    /** Gestionnaire des pistes aimées */
    private LikedTracksManager likedTracksManager;
    /** Sélecteur de genre musical */
    private Spinner genreSpinner;
    /** Genre musical actuellement sélectionné */
    private MusicGenre currentGenre = MusicGenre.ALL;
    /** Vue affichant le nom de l'artiste */
    private TextView artistTextView;
    /** Timestamp du dernier rafraîchissement */
    private long lastRefreshTime = 0;
    /** Délai minimum entre deux rafraîchissements (2 secondes) */
    private static final long REFRESH_COOLDOWN = 2000;

    /** ID du canal de notification */
    private static final String CHANNEL_ID = "channel_notif";
    /** ID de la notification */
    private static final int NOTIFICATION_ID = 1;
    private int likeCount = 0;  // Compteur pour suivre le nombre de likes

    /**
     * Méthode appelée lors de la création de l'activité.
     * Initialise les vues et configure les interactions utilisateur.
     *
     * @param savedInstanceState L'état sauvegardé de l'activité
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        createNotificationChannel();
        
        // Initialiser les vues
        titleTextView = findViewById(R.id.main_text_view);
        albumCoverImageView = findViewById(R.id.album_cover);
        cardView = findViewById(R.id.card_view);
        likeButton = findViewById(R.id.like_button);
        dislikeButton = findViewById(R.id.dislike_button);
        playPauseButton = findViewById(R.id.play_pause_button);
        showLikedListButton = findViewById(R.id.show_liked_list_button);
        artistTextView = findViewById(R.id.artist_text_view);
        refreshButton = findViewById(R.id.refresh_button);
        
        // État initial
        titleTextView.setText("Chargement en cours...");
        
        // Configurer les listeners
        likeButton.setOnClickListener(v -> handleSwipe(true));
        dislikeButton.setOnClickListener(v -> handleSwipe(false));
        playPauseButton.setOnClickListener(v -> togglePlayPause());
        showLikedListButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LikedListActivity.class);
            startActivity(intent);
        });
        refreshButton.setOnClickListener(v -> handleRefresh());
        
        // Configurer les icônes des boutons
        likeButton.setImageResource(android.R.drawable.ic_input_add);
        dislikeButton.setImageResource(android.R.drawable.ic_delete);
        playPauseButton.setImageResource(android.R.drawable.ic_media_play);
        showLikedListButton.setImageResource(android.R.drawable.ic_menu_sort_by_size);
        refreshButton.setImageResource(android.R.drawable.ic_menu_rotate);
        
        // Désactiver les boutons jusqu'à ce que le contenu soit chargé
        setButtonsEnabled(false);
        
        // Configuration du Spinner
        genreSpinner = findViewById(R.id.genre_spinner);
        ArrayAdapter<MusicGenre> genreAdapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_item,
            MusicGenre.values()
        );
        genreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genreSpinner.setAdapter(genreAdapter);

        genreSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentGenre = MusicGenre.values()[position];
                loadNewTrack();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                currentGenre = MusicGenre.ALL;
            }
        });
        
        // Lancer le thread pour récupérer les données
        loadNewTrack();
        
        likedTracksManager = LikedTracksManager.getInstance(this);
    }
    
    /**
     * Méthode appelée lorsque l'activité reprend le focus.
     * Recharge la liste des pistes aimées.
     */
    @Override
    protected void onResume() {
        super.onResume();
        likedTracksManager = LikedTracksManager.getInstance(this);
    }
    
    /**
     * Charge une nouvelle piste depuis l'API Deezer.
     */
    private void loadNewTrack() {
        // Réinitialiser l'état de l'UI
        titleTextView.setText("Chargement en cours...");
        albumCoverImageView.setImageResource(android.R.drawable.ic_menu_gallery);
        setButtonsEnabled(false);
        refreshButton.setEnabled(false);
        releaseMediaPlayer();
        
        Runnable runnable = () -> {
            try {
                // Récupérer une piste aléatoire depuis l'API Deezer
                Track newTrack = DeezerService.getRandomFilteredTrack(currentGenre);
                Log.i("Track", newTrack.toString());

                while(isTrackInLikedList(newTrack)){
                    newTrack = DeezerService.getRandomFilteredTrack(currentGenre);
                    Log.i("Track", newTrack.toString());
                }

                track = newTrack;

                // Mettre à jour l'interface utilisateur sur le thread UI
                runOnUiThread(() -> {
                    titleTextView.setText(track.getTitle());
                    artistTextView.setText(track.getArtistName());
                    
                    Picasso.get()
                           .load(track.getAlbumCover())
                           .placeholder(android.R.drawable.ic_menu_gallery)
                           .error(android.R.drawable.ic_menu_close_clear_cancel)
                           .into(albumCoverImageView);

                    // Activer les boutons de contrôle et désactiver le refresh
                    setButtonsEnabled(true);
                    prepareMediaPlayer();
                });
                
            } catch (Exception e) {
                runOnUiThread(() -> {
                    titleTextView.setText("Erreur lors du chargement");
                    artistTextView.setText("Veuillez utiliser le bouton pour rafraichir");
                    setButtonsEnabled(false);
                    refreshButton.setEnabled(true);
                });
                Log.e("Err", e.toString());
            }
        };
        
        Executors.newSingleThreadExecutor().execute(runnable);
    }
    
    /**
     * Prépare le MediaPlayer pour la lecture de la piste.
     */
    private void prepareMediaPlayer() {
        releaseMediaPlayer();
        
        mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
        
        try {
            mediaPlayer.setDataSource(track.getPreviewUrl());
            mediaPlayer.prepare();
            
            playPauseButton.setImageResource(android.R.drawable.ic_media_play);
            isPlaying = false;
            
            mediaPlayer.setOnCompletionListener(mp -> {
                playPauseButton.setImageResource(android.R.drawable.ic_media_play);
                isPlaying = false;
            });
            
        } catch (IOException e) {
            Log.e("MediaPlayer", "Erreur lors de la préparation du MediaPlayer", e);
            playPauseButton.setEnabled(false);
        }
    }
    
    /**
     * Bascule entre la lecture et la pause de la piste.
     */
    private void togglePlayPause() {
        if (mediaPlayer == null) {
            return;
        }
        
        if (isPlaying) {
            mediaPlayer.pause();
            playPauseButton.setImageResource(android.R.drawable.ic_media_play);
        } else {
            mediaPlayer.start();
            playPauseButton.setImageResource(android.R.drawable.ic_media_pause);
        }
        
        isPlaying = !isPlaying;
    }

    /**
     * Gère le swipe (like/dislike) sur une piste.
     *
     * @param isLike true pour un like, false pour un dislike
     */
    private void handleSwipe(boolean isLike) {
        Animation animation = AnimationUtils.loadAnimation(this,
                isLike ? R.anim.swipe_right : R.anim.swipe_left);

        animation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
                setButtonsEnabled(false);
                if (isLike && track != null) {
                    likedTracksManager.addTrack(track);
                    likeCount++;  // Incrémenter le compteur de likes
                    checkForNotification();  // Vérifier s'il faut envoyer une notification
                }
            }

            private boolean animationEnded = false;

            @Override
            public void onAnimationEnd(Animation animation) {
                if (animationEnded) return; // Si déjà appelé, on ignore
                animationEnded = true;

                cardView.clearAnimation();
                loadNewTrack();
                artistTextView.setText("");

                cardView.postDelayed(() -> animationEnded = false, 100);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {}
        });

        cardView.startAnimation(animation);
    }
    
    /**
     * Gère le rafraîchissement de la piste actuelle.
     */
    private void handleRefresh() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastRefreshTime >= REFRESH_COOLDOWN) {
            lastRefreshTime = currentTime;
            loadNewTrack();
        } else {
            long remainingTime = (REFRESH_COOLDOWN - (currentTime - lastRefreshTime)) / 1000;
            //Toast.makeText(this, "Veuillez attendre " + remainingTime + " secondes", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Permet de voir si la musique renvoyée a déjà été liké.
     *
     * @param track piste de musique sélectionnée
     */
    private boolean isTrackInLikedList(Track track) {
        for (Track t : likedTracksManager.getLikedTracks()) {
            if (t.getTitle().equals(track.getTitle())) {
                return true; // La piste est déjà likée
            }
        }
        return false;
    }
    
    /**
     * Active ou désactive les boutons d'action.
     *
     * @param enabled true pour activer les boutons, false pour les désactiver
     */
    private void setButtonsEnabled(boolean enabled) {
        likeButton.setEnabled(enabled);
        dislikeButton.setEnabled(enabled);
        playPauseButton.setEnabled(enabled);
        showLikedListButton.setEnabled(true);
        refreshButton.setEnabled(!enabled);
    }
    
    /**
     * Libère les ressources du MediaPlayer.
     */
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
    
    /**
     * Méthode appelée lorsque l'activité passe en arrière-plan.
     * Met en pause la lecture si nécessaire.
     */
    @Override
    protected void onPause() {
        super.onPause();
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            playPauseButton.setImageResource(android.R.drawable.ic_media_play);
            isPlaying = false;
        }
    }

    /**
     * Fonction qui permet de créer un channel pour les notifications.
     */
    private void createNotificationChannel() {
        String channelId = CHANNEL_ID;
        CharSequence channelName = "Canal notifications likes";
        String channelDescription = "Canal utilisé pour les notifications quand un utilisateur like 3 musiques";
        int importance = NotificationManager.IMPORTANCE_DEFAULT;

        NotificationChannel channel = new NotificationChannel(channelId, channelName, importance);
        channel.setDescription(channelDescription);

        NotificationManager notificationManager = getSystemService(NotificationManager.class);
        notificationManager.createNotificationChannel(channel);
    }

    /**
     * Vérifie si une notification doit être envoyée après chaque 3ème like.
     */
    private void checkForNotification() {
        if (likeCount % 3 == 0) {
            // Si le nombre de likes est un multiple de 3, envoyer la notification
            showLikeReminderNotification();
        }
    }

    /**
     * Crée et affiche une notification pour rappeler à l'utilisateur de noter ses musiques likées.
     */
    private void showLikeReminderNotification() {
        // Vérifier si la permission pour les notifications est accordée sur Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                // Demander la permission
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
                return;
            }
        }

        // Créer une intention qui s'exécutera lorsque l'utilisateur cliquera sur la notification
        Intent intent = new Intent(this, LikedListActivity.class);  // Ou une autre activité si nécessaire
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);

        // Créer la notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle("Oubliez pas de noter vos musiques likées !")
                .setContentText("Vous avez liké des musiques. N'oubliez pas de noter vos morceaux favoris !")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true); // La notification disparaît quand l'utilisateur la touche

        // Afficher la notification
        NotificationManagerCompat notificationManagerCompat = NotificationManagerCompat.from(this);
        notificationManagerCompat.notify(NOTIFICATION_ID, builder.build());
        Log.e("C bon", "Notif");
    }
}