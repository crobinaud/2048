package com.example.game2048;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.preference.PreferenceManager;

public class MainActivity extends BaseActivity {

    private GameView playerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);

        AppCompatDelegate.setDefaultNightMode(prefs.getBoolean("enable_darkmode", false) ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);

        int gridSize = Integer.parseInt(prefs.getString("grid_size", "4"));
        this.playerView = findViewById(R.id.game2048View);

        this.playerView.setAttributes(this, findViewById(R.id.score), findViewById(R.id.move), gridSize);
        this.playerView.loadGame();


        startService(new Intent(this, MusicService.class));

        if (prefs.getBoolean("enable_challenge", false)) {
            this.playerView.setChallenge(new DailyChallenge(this, findViewById(R.id.challenge), this.playerView));

        }

        findViewById(R.id.btnRestart).setOnClickListener(v -> this.playerView.restartGame());
    }

    @Override
    protected void onPause() {
        playerView.getModel().saveState();
        super.onPause();
    }
}