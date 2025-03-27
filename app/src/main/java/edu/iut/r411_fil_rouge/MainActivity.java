package edu.iut.r411_fil_rouge;

import static android.icu.number.NumberRangeFormatter.with;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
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

public class MainActivity extends AppCompatActivity {

    private Track track;
    private TextView titleTextView;
    private ImageView albumCoverImageView;
    private CardView cardView;
    private FloatingActionButton likeButton, dislikeButton, playPauseButton, showLikedListButton, refreshButton;
    private MediaPlayer mediaPlayer;
    private boolean isPlaying = false;
    private LikedTracksManager likedTracksManager;
    private Spinner genreSpinner;
    private MusicGenre currentGenre = MusicGenre.ALL;
    private TextView artistTextView;
    private long lastRefreshTime = 0;
    private static final long REFRESH_COOLDOWN = 2000; // 2 secondes de délai

    private static final String CHANNEL_ID = "channel_id_exemple";
    private static final int NOTIFICATION_ID = 1;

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

        createNotificationChannel();
        showNotification();

        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.w("Test", "Échec de la récupération du token", task.getException());
                        return;
                    }

                    // Récupérer le token
                    String token = task.getResult();
                    Log.d("Test", "Token FCM: " + token);

                    // Afficher dans un Toast
                    Toast.makeText(MainActivity.this, "FCM Token: " + token, Toast.LENGTH_LONG).show();
                });
    }

    private void createNotificationChannel() {
        // on créé un NotificationChannel mais avant on regarde par rapport à l'API si c'est possible de le faire
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Mon Canal";
            String description = "Description du canal";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,name,importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void showNotification() {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this,0,intent,PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this,CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Titre")
                .setContentText("Content de la notification")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true); // ferme la notification en cliquant dessus

        NotificationManagerCompat notifcationManger = NotificationManagerCompat.from(this);
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        notifcationManger.notify(NOTIFICATION_ID,builder.build());
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Recharger la liste des likes quand on revient sur l'activité
        likedTracksManager = LikedTracksManager.getInstance(this);
    }
    
    private void loadNewTrack() {
        // Réinitialiser l'état de l'UI
        titleTextView.setText("Chargement en cours...");
        albumCoverImageView.setImageResource(android.R.drawable.ic_menu_gallery);
        setButtonsEnabled(false);
        refreshButton.setEnabled(false); // Désactiver pendant le chargement
        releaseMediaPlayer();
        
        Runnable runnable = () -> {
            try {
                // Récupérer une piste aléatoire depuis l'API Deezer
                Track newTrack = DeezerService.getRandomFilteredTrack(currentGenre);
                Log.i("Track", newTrack.toString());

                track = newTrack;

                // Mettre à jour l'interface utilisateur sur le thread UI
                runOnUiThread(() -> {
                    // Afficher le titre de la musique une fois qu'il est disponible
                    titleTextView.setText(track.getTitle());
                    artistTextView.setText(track.getArtistName());
                    
                    // Charger l'image de couverture de l'album avec Picasso
                    Picasso.get()
                           .load(track.getAlbumCover())
                           .placeholder(android.R.drawable.ic_menu_gallery)
                           .error(android.R.drawable.ic_menu_close_clear_cancel)
                           .into(albumCoverImageView);
                    
                    // Activer les boutons de contrôle et désactiver le refresh
                    setButtonsEnabled(true);
                    
                    // Préparer le MediaPlayer
                    prepareMediaPlayer();
                });
                
            } catch (Exception e) {
                // En cas d'erreur, afficher un message sur l'interface utilisateur
                runOnUiThread(() -> {
                    titleTextView.setText("Erreur lors du chargement");
                    artistTextView.setText(""); // Effacer le nom de l'artiste
                    // Désactiver les boutons de contrôle et activer le refresh
                    setButtonsEnabled(false);
                    refreshButton.setEnabled(true);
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
        Animation animation = AnimationUtils.loadAnimation(this, 
            isLike ? R.anim.swipe_right : R.anim.swipe_left);
        
        animation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
                setButtonsEnabled(false);
                if (isLike && track != null) {
                    likedTracksManager.addTrack(track);
                }
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                cardView.clearAnimation();
                loadNewTrack();
            }

            @Override
            public void onAnimationRepeat(Animation animation) {}
        });
        
        cardView.startAnimation(animation);
    }
    
    private void handleRefresh() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastRefreshTime >= REFRESH_COOLDOWN) {
            lastRefreshTime = currentTime;
            loadNewTrack();
        } else {
            // Optionnel : montrer un message à l'utilisateur
            long remainingTime = (REFRESH_COOLDOWN - (currentTime - lastRefreshTime)) / 1000;
            Toast.makeText(this, "Veuillez attendre " + remainingTime + " secondes", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void setButtonsEnabled(boolean enabled) {
        likeButton.setEnabled(enabled);
        dislikeButton.setEnabled(enabled);
        playPauseButton.setEnabled(enabled);
        showLikedListButton.setEnabled(true); // Toujours actif
        refreshButton.setEnabled(!enabled); // Inverse de l'état des autres boutons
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