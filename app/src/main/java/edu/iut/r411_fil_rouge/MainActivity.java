package edu.iut.r411_fil_rouge;

import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.MediaSession2Service;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import edu.iut.r411_fil_rouge.api.DeezerService;
import edu.iut.r411_fil_rouge.api.Track;

import java.io.IOException;
import java.util.concurrent.Executors;



public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        executeInThread();
    }

    private void executeInThread(){
        Runnable runnable = ()->{
            try {
                Track track = DeezerService.getRandomFilteredTrack();
                Log.i("Track",track.toString());

                MediaPlayer mediaPlayer = new MediaPlayer();

                mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);

                try {
                    mediaPlayer.setDataSource(track.getPreviewUrl());
                    mediaPlayer.prepare();
                    mediaPlayer.start();

                } catch (IOException e) {
                    e.printStackTrace();
                }
                Log.v("Test","Music is streaming");
            } catch (Exception e) {
                Log.e("Err",e.toString());
            }
        };
        Executors.newSingleThreadExecutor().execute( runnable );
    }
}