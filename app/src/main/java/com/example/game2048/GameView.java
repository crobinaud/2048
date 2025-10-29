package com.example.game2048;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

import androidx.preference.PreferenceManager;


public class GameView extends View {

    private final Paint paint = new Paint();
    private final Context ctx;
    private GameModel model;
    private GameSummary summary;

    private float x1, y1;
    private TextView scoreView;
    private TextView movesView;
    private DailyChallenge challenge;


    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        ctx = context;
    }

    public GameModel getModel() {
        return this.model;
    }

    public void setAttributes(Activity activity, TextView scoreView, TextView movesView, int gridSize) {
        this.model = new GameModel(ctx, gridSize);
        this.summary = new GameSummary(activity, this);
        this.scoreView = scoreView;
        this.movesView = movesView;
        this.updateStats();
        this.invalidate();
    }

    public void loadGame() {
        if (this.ctx.getSharedPreferences("game_state", Context.MODE_PRIVATE).getInt("grid_size", 0) == this.model.getGridSize()) {
            this.model.loadState();
        }
        this.updateStats();
        this.invalidate();
    }

    public void restartGame() {
        this.model.saveSession();
        this.summary.showSummary();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        boolean dark = PreferenceManager.getDefaultSharedPreferences(getContext()).getBoolean("enable_darkmode", false);

        int[][] grid = this.model.getGrid();
        int size = this.model.getGridSize();
        int tileSize = Math.min(getWidth(), getHeight()) / size;

        paint.setColor(Color.parseColor(dark ? "#1C1C1C" : "#BBADA0"));
        canvas.drawRect(0, 0, getWidth(), getHeight(), paint);

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                int value = grid[row][col];

                float left = col * tileSize;
                float top = row * tileSize;
                float right = left + tileSize;
                float bottom = top + tileSize;

                // Case
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(value == 0
                        ? Color.parseColor(dark ? "#3A3A3A" : "#CDC1B4")
                        : getTileColor(value));
                canvas.drawRect(left, top, right, bottom, paint);

                // Texte
                if (value != 0) {
                    paint.setColor(dark ? Color.WHITE : Color.BLACK);
                    paint.setTextSize(tileSize / 3f);
                    paint.setTextAlign(Paint.Align.CENTER);
                    Paint.FontMetrics fontMetrics = paint.getFontMetrics();
                    float centerX = left + tileSize / 2f;
                    float centerY = top + tileSize / 2f - (fontMetrics.ascent + fontMetrics.descent) / 2;
                    canvas.drawText(String.valueOf(value), centerX, centerY, paint);
                }

                // Bordure
                paint.setColor(Color.parseColor(dark ? "#444444" : "#A49381"));
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(5);
                canvas.drawRect(left, top, right, bottom, paint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                x1 = event.getX();
                y1 = event.getY();
                return true;

            case MotionEvent.ACTION_UP:
                float x2 = event.getX();
                float y2 = event.getY();

                boolean moved = false;
                if (Math.abs(x2 - x1) > Math.abs(y2 - y1)) {
                    moved = (x2 > x1) ? this.model.moveRight() : this.model.moveLeft();
                } else {
                    moved = (y2 > y1) ? this.model.moveDown() : this.model.moveUp();
                }

                if (moved) {
                    invalidate();
                }
                if (!this.model.canMove()) this.restartGame();
                this.updateStats();
                return true;
        }
        return super.onTouchEvent(event);
    }

    public void updateStats() {
        this.scoreView.setText("Score : " + this.model.getScore());
        this.movesView.setText("Coups : " + this.model.getMoves());
        if (challenge != null) this.challenge.updateChallenge();
    }

    private int getTileColor(int value) {
        boolean dark = PreferenceManager.getDefaultSharedPreferences(ctx).getBoolean("enable_darkmode", false);
        String color;
        if (dark) {
            switch (value) {
                case 2:
                    color = "#3E3A32";
                    break;
                case 4:
                    color = "#4B443B";
                    break;
                case 8:
                    color = "#8E5E3B";
                    break;
                case 16:
                    color = "#A65E3B";
                    break;
                case 32:
                    color = "#B45C47";
                    break;
                case 64:
                    color = "#C54E3C";
                    break;
                case 128:
                    color = "#BFA849";
                    break;
                case 256:
                    color = "#C2A631";
                    break;
                case 512:
                    color = "#C6A620";
                    break;
                case 1024:
                    color = "#C8A114";
                    break;
                case 2048:
                    color = "#CBA200";
                    break;
                default:
                    color = "#1C1C1C";
                    break;
            }
        } else {
            switch (value) {
                case 2:
                    color = "#EEE4DA";
                    break;
                case 4:
                    color = "#EDE0C8";
                    break;
                case 8:
                    color = "#F2B179";
                    break;
                case 16:
                    color = "#F59563";
                    break;
                case 32:
                    color = "#F67C5F";
                    break;
                case 64:
                    color = "#F65E3B";
                    break;
                case 128:
                    color = "#EDCF72";
                    break;
                case 256:
                    color = "#EDCC61";
                    break;
                case 512:
                    color = "#EDC850";
                    break;
                case 1024:
                    color = "#EDC53F";
                    break;
                case 2048:
                    color = "#EDC22E";
                    break;
                default:
                    color = "#3C3A32";
                    break;
            }
        }
        return Color.parseColor(color);
    }

    public void setChallenge(DailyChallenge challenge) {
        this.challenge = challenge;
    }
}
