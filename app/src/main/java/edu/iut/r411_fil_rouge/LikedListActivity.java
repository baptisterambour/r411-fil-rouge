package edu.iut.r411_fil_rouge;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import edu.iut.r411_fil_rouge.api.Artist;
import edu.iut.r411_fil_rouge.api.DeezerAPI;
import edu.iut.r411_fil_rouge.api.DeezerService;
import edu.iut.r411_fil_rouge.api.Genre;
import edu.iut.r411_fil_rouge.api.Track;

public class LikedListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liked_list);
    }
}