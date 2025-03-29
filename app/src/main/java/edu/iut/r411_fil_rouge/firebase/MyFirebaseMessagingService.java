package edu.iut.r411_fil_rouge.firebase;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import org.jetbrains.annotations.NotNull;

import edu.iut.r411_fil_rouge.MainActivity;
import edu.iut.r411_fil_rouge.R;

/**
 * Service de gestion des notifications Firebase Cloud Messaging.
 * Ce service gère la réception et l'affichage des notifications push.
 */
public class MyFirebaseMessagingService extends FirebaseMessagingService {
    /** Tag pour les logs */
    private static final String TAG = "FCM Service";
    /** ID du canal de notification */
    private static final String CHANNEL_ID = "firebase_channel";

    /**
     * Méthode appelée lorsqu'un message est reçu.
     * Traite le message reçu et affiche une notification.
     *
     * @param remoteMessage Le message reçu
     */
    @Override
    public void onMessageReceived(@NotNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        Log.d(TAG,"Message reçu : " + remoteMessage.getData());

        String title = remoteMessage.getNotification() != null ? remoteMessage.getNotification().getTitle() : "Notification";
        String message = remoteMessage.getNotification() != null ? remoteMessage.getNotification().getBody() : "Vous avez un nouveau message.";

        sendNotification(title,message);
    }

    /**
     * Crée et affiche une notification.
     *
     * @param title Le titre de la notification
     * @param message Le contenu de la notification
     */
    private void sendNotification(String title,String message) {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Notifications Firebase",
                    NotificationManager.IMPORTANCE_HIGH);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if(manager != null) {
                manager.createNotificationChannel(channel);
            }
        }

        // Intent pour ouvrir l'application sur le package main quand la notification est cliquée
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this,0,intent,PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this,CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_background)
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManagerCompat manager = NotificationManagerCompat.from(this);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        manager.notify(1,builder.build());
    }
}
