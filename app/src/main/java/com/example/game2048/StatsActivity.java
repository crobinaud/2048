package com.example.game2048;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class StatsActivity extends BaseActivity {
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        this.prefs = getSharedPreferences("stats", MODE_PRIVATE);
        findViewById(R.id.btnReset).setOnClickListener(v -> {
            this.prefs.edit().clear().apply();
            displayStats();
        });
        displayStats();
    }

    @SuppressLint("SetTextI18n")
    private void displayStats() {
        ((TextView) findViewById(R.id.total_games_played)).setText("Total des parties jouées : " + this.prefs.getInt("total_games_played", 0));
        ((TextView) findViewById(R.id.best_score)).setText("Meilleur score : " + this.prefs.getInt("best_score", 0));
        ((TextView) findViewById(R.id.games_won)).setText("Parties gagnées : " + this.prefs.getInt("total_games_won", 0));
        ((TextView) findViewById(R.id.games_lost)).setText("Parties perdues : " + this.prefs.getInt("total_games_lost", 0));

        List<GameSession> sessions = new ArrayList<>();
        for (String s : this.prefs.getStringSet("sessions", new HashSet<>())) {
            sessions.add(new GameSession(s.split(",")));
        }
        sessions.sort((s1, s2) -> Integer.compare(s2.getScore(), s1.getScore()));
        ((ListView) findViewById(R.id.sessions_list)).setAdapter(new GameSessionAdapter(this, sessions));
    }

}