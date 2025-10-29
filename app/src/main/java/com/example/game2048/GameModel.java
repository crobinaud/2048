package com.example.game2048;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;

import androidx.preference.PreferenceManager;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public class GameModel {
    private final Random random = new Random();
    private final long startTime = System.currentTimeMillis();
    private final MediaPlayer tileMoveSound;
    private final Context context;
    private int[][] grid;
    private int gridSize, score = 0, moves = 0;

    public GameModel(Context context, int gridSize) {
        this.context = context;
        this.gridSize = gridSize;
        grid = new int[gridSize][gridSize];
        startNewGame();

        context.startService(new Intent(context, MusicService.class));
        tileMoveSound = MediaPlayer.create(context, R.raw.tile_move);
        tileMoveSound.setLooping(false);
    }

    public long getStartTime() {
        return this.startTime;
    }

    public int[][] getGrid() {
        return this.grid;
    }

    public int getGridSize() {
        return this.gridSize;
    }

    public int getScore() {
        return this.score;
    }

    public int getMoves() {
        return this.moves;
    }

    public void startNewGame() {
        for (int[] row : this.grid) Arrays.fill(row, 0);
        this.score = this.moves = 0;
        addRandomTile();
        addRandomTile();
    }

    private void playMoveSound() {
        if (!tileMoveSound.isPlaying()) {
            int volume = PreferenceManager.getDefaultSharedPreferences(context).getInt("sound_effects_volume", 50);
            tileMoveSound.setVolume(volume / 100.0f, volume / 100.0f);
            tileMoveSound.start();
        }
    }

    public boolean moveLeft() {
        this.moves++;
        boolean moved = false;

        for (int row = 0; row < gridSize; row++) {
            int[] original = Arrays.copyOf(grid[row], gridSize);
            compressRow(row);
            moved |= mergeRow(row);
            compressRow(row);
            moved |= !Arrays.equals(original, grid[row]);
        }

        if (moved) {
            addRandomTile();
            playMoveSound();
        }
        return moved;
    }

     public boolean moveRight() {
         rotateGrid();
         rotateGrid();
         boolean moved = moveLeft();
         rotateGrid();
         rotateGrid();
         return moved;
     }

     public boolean moveUp() {
         rotateGrid();
         boolean moved = moveLeft();
         rotateGrid();
         rotateGrid();
         rotateGrid();
         return moved;
     }

     public boolean moveDown() {
         rotateGrid();
         rotateGrid();
         rotateGrid();
         boolean moved = moveLeft();
         rotateGrid();
         return moved;
     }

    private void compressRow(int row) {
        int[] newRow = new int[gridSize];
        int insertPos = 0;
        for (int col = 0; col < gridSize; col++) {
            if (grid[row][col] != 0) {
                newRow[insertPos++] = grid[row][col];
            }
        }
        grid[row] = newRow;
    }

    private boolean mergeRow(int row) {
        boolean merged = false;
        for (int col = 0; col < gridSize - 1; col++) {
            if (grid[row][col] != 0 && grid[row][col] == grid[row][col + 1]) {
                grid[row][col] *= 2;
                score += grid[row][col];
                grid[row][col + 1] = 0;
                merged = true;
            }
        }
        return merged;
    }

    private void rotateGrid() {
        int[][] newGrid = new int[gridSize][gridSize];
        for (int row = 0; row < gridSize; row++)
            for (int col = 0; col < gridSize; col++)
                newGrid[col][gridSize - 1 - row] = grid[row][col];
        grid = newGrid;
    }

    public boolean canMove() {
        for (int row = 0; row < gridSize; row++) {
            for (int col = 0; col < gridSize; col++) {
                if (grid[row][col] == 0) return true;
                if (col < gridSize - 1 && grid[row][col] == grid[row][col + 1]) return true;
                if (row < gridSize - 1 && grid[row][col] == grid[row + 1][col]) return true;
            }
        }
        return false;
    }

    private void addRandomTile() {
        int emptyCount = 0;
        for (int[] row : grid)
            for (int cell : row)
                if (cell == 0) emptyCount++;

        if (emptyCount == 0) return;

        int target = random.nextInt(emptyCount);
        int value = random.nextInt(10) == 0 ? 4 : 2;
        int count = 0;

        for (int row = 0; row < gridSize; row++) {
            for (int col = 0; col < gridSize; col++) {
                if (grid[row][col] == 0) {
                    if (count == target) {
                        grid[row][col] = value;
                        return;
                    }
                    count++;
                }
            }
        }
    }

    public void saveState() {
        SharedPreferences prefs = this.context.getSharedPreferences("game_state", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("grid_size", gridSize);
        for (int i = 0; i < gridSize; i++)
            for (int j = 0; j < gridSize; j++)
                editor.putInt("tile_" + i + "_" + j, grid[i][j]);
        editor.putInt("score", score);
        editor.apply();
    }

    public void loadState() {
        SharedPreferences prefs = this.context.getSharedPreferences("game_state", Context.MODE_PRIVATE);
        gridSize = (prefs.getInt("grid_size", 4));

        grid = new int[gridSize][gridSize];
        boolean isEmpty = true;

        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                int val = prefs.getInt("tile_" + i + "_" + j, 0);
                grid[i][j] = val;
                if (val != 0) isEmpty = false;
            }
        }

        score = prefs.getInt("score", 0);
        if (isEmpty) startNewGame();
    }

    @SuppressLint("MutatingSharedPrefs")
    public void saveSession() {
        SharedPreferences prefs = this.context.getSharedPreferences("stats", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        int totalGamesPlayed = prefs.getInt("total_games_played", 0);
        int totalGamesWon = prefs.getInt("total_games_won", 0);
        int totalGamesLost = prefs.getInt("total_games_lost", 0);
        int bestScore = prefs.getInt("best_score", 0);
        Set<String> sessions = prefs.getStringSet("sessions", new HashSet<>());

        @SuppressLint("DefaultLocale") String duration = String.format("%d' %02d\"", (System.currentTimeMillis() - startTime) / 60000, ((System.currentTimeMillis() - startTime) / 1000) % 60);
        String startDate = new SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(new Date(startTime));
        String session = startDate + "," + duration + "," + this.getScore() + "," + this.getMoves();

        System.out.println(this.getScore());

        sessions.add(session);

        totalGamesPlayed++;
        if (score >= 2048) totalGamesWon++;
        else totalGamesLost++;

        if (score > bestScore) bestScore = score;

        editor.putInt("total_games_played", totalGamesPlayed);
        editor.putInt("total_games_won", totalGamesWon);
        editor.putInt("total_games_lost", totalGamesLost);
        editor.putInt("best_score", bestScore);
        editor.putStringSet("sessions", sessions);

        editor.apply();
    }
}
