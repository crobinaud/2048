package com.example.game2048;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public class DailyChallenge {
    private static final int[] POSSIBLE_SCORES = {128, 256, 512, 1024};
    private final SharedPreferences prefs;
    private final TextView challengeView;
    private final GameView gameView;
    private int targetScore, timeLimit;

    public DailyChallenge(Context ctx, TextView challengeView, GameView gameView) {
        this.prefs = ctx.getSharedPreferences("daily_challenge", Context.MODE_PRIVATE);
        this.challengeView = challengeView;
        this.challengeView.setVisibility(TextView.VISIBLE);
        this.gameView = gameView;
        loadChallenge();
    }

    private void loadChallenge() {
        String today = new SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(new Date());
        boolean isNew = !today.equals(this.prefs.getString("date", ""));

        this.targetScore = isNew ? POSSIBLE_SCORES[new Random().nextInt(POSSIBLE_SCORES.length)] : this.prefs.getInt("target_score", 2048);
        this.timeLimit = this.targetScore <= 256 ? 1 : this.targetScore == 512 ? 3 : 5;

        if (isNew)
            this.prefs.edit().putString("date", today).putInt("target_score", this.targetScore).putBoolean("success", false).apply();

        updateChallenge();
    }

    @SuppressLint("SetTextI18n")
    public void updateChallenge() {
        long elapsed = (System.currentTimeMillis() - this.gameView.getModel().getStartTime()) / 60000;

        if (this.prefs.getBoolean("success", false)) {
            this.challengeView.setText("✅ Atteindre " + this.targetScore + " en " + this.timeLimit + " min");
        } else if (this.gameView.getModel().getScore() >= this.targetScore && (elapsed <= this.timeLimit)) {
            this.challengeView.setText("✅ Atteindre " + this.targetScore + " en " + this.timeLimit + " min");
            this.prefs.edit().putBoolean("success", true).apply();
        } else if (elapsed >= this.timeLimit) {
            this.challengeView.setText("❌ Atteindre " + this.targetScore + " en " + this.timeLimit + " min");
        } else {
            this.challengeView.setText("⏳ Atteindre " + this.targetScore + " en " + this.timeLimit + " min");
        }
    }
}