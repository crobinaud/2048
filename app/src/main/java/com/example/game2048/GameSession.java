package com.example.game2048;

public class GameSession {
    private final String date, duration;
    private final int score, moves;

    public GameSession(String[] data) {
        this.date = data[0];
        this.duration = data[1];
        this.score = Integer.parseInt(data[2]);
        this.moves = Integer.parseInt(data[3]);
    }

    public String getDate() {
        return this.date;
    }

    public String getDuration() {
        return this.duration;
    }

    public int getScore() {
        return this.score;
    }

    public int getMoves() {
        return this.moves;
    }
}
