package com.example.game2048;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.widget.TextView;

import androidx.preference.PreferenceManager;

public class MultiplayerActivity extends BaseActivity {
    private GameView player1View, player2View;
    private TextView timerView;
    private CountDownTimer timer;
    private int timerLimit;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_multiplayer);

        this.player1View = findViewById(R.id.player1_view);
        this.player2View = findViewById(R.id.player2_view);

        this.player1View.setAttributes(this, findViewById(R.id.player1_score), findViewById(R.id.player1_moves), 4);
        this.player2View.setAttributes(this, findViewById(R.id.player2_score), findViewById(R.id.player2_moves), 4);

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        this.timerLimit = Integer.parseInt(prefs.getString("multiplayer_choice", "0"));

        this.timerView = findViewById(R.id.timer);

        if (this.timerLimit != 0) {
            this.startTimer();
        } else {
            this.timerView.setText("  Jusqu'à 2048");
        }

        findViewById(R.id.btnRestart).setOnClickListener(v -> {
            this.player1View.restartGame();
            this.player2View.restartGame();
            if (this.timerLimit != 0) {
                this.timer.cancel();
                new Handler().postDelayed(this::startTimer, 5000);
            }
        });
    }

    private void startTimer() {
        this.timer = new CountDownTimer(this.timerLimit * 1000L, 1000) {
            @SuppressLint("DefaultLocale")
            @Override
            public void onTick(long millisUntilFinished) {
                int secondsRemaining = (int) (millisUntilFinished / 1000);
                timerView.setText(String.format("  %02d:%02d", secondsRemaining / 60, secondsRemaining % 60));
            }

            @Override
            public void onFinish() {
                player1View.restartGame();
                player2View.restartGame();
                new Handler().postDelayed(() -> startTimer(), 5000);
            }
        };
        this.timer.start();
    }
}