package com.example.game2048;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;

public class GameSummary {
    private static int cpt = 0;
    private final Activity activity;
    private final GameView gameView;

    public GameSummary(Activity activity, GameView gameView) {
        this.activity = activity;
        this.gameView = gameView;
    }

    @SuppressLint("SetTextI18n")
    public void showSummary() {
        cpt++;
        View summaryView = LayoutInflater.from(this.activity).inflate(R.layout.dialog_summary, null);
        @SuppressLint("DefaultLocale") String duration = String.format("%d heures %d minutes %d secondes", (System.currentTimeMillis() - this.gameView.getModel().getStartTime()) / (1000 * 60 * 60), (System.currentTimeMillis() - this.gameView.getModel().getStartTime()) / (1000 * 60) % 60, (System.currentTimeMillis() - this.gameView.getModel().getStartTime()) / 1000 % 60).replaceAll("0 heures ", "").replaceAll("0 minutes ", "").trim();
        ((TextView) summaryView.findViewById(R.id.summaryText)).setText(this.gameView.getModel().getScore() + " points obtenu en " + this.gameView.getModel().getMoves() + " mouvements, en un temps de " + duration + ".");

        GameView gv = this.activity.findViewById(R.id.game2048View);
        if (gv == null) {
            if (cpt % 2 == 0) {
                gv = this.activity.findViewById(R.id.player1_view);
            } else {
                gv = this.activity.findViewById(R.id.player2_view);
            }
        }
        captureSummary(gv, bitmap -> {
            ((ImageView) summaryView.findViewById(R.id.summaryImage)).setImageBitmap(bitmap);

            TextView subtitle = summaryView.findViewById(R.id.summarySubtitle);

            if (this.gameView.getModel().getScore() >= 2048) {
                subtitle.setText("🎉 Félicitations ! Tu as gagné !");
                subtitle.setTextColor(ContextCompat.getColor(this.activity, android.R.color.holo_green_dark));
            } else {
                subtitle.setText("💀 Dommage... C'est perdu !");
                subtitle.setTextColor(ContextCompat.getColor(this.activity, android.R.color.holo_red_dark));
            }

            new AlertDialog.Builder(this.activity)
                    .setView(summaryView)
                    .setPositiveButton("Partager", (d, w) -> {
                        shareBitmap(bitmap);
                        this.gameView.getModel().startNewGame();
                        this.gameView.updateStats();
                        this.gameView.invalidate();
                    })
                    .setNegativeButton("Fermer", (d, w) -> {
                        this.gameView.getModel().startNewGame();
                        this.gameView.updateStats();
                        this.gameView.invalidate();
                    })
                    .show();
        });
    }

    private void captureSummary(View view, final CaptureCallback callback) {
        view.post(() -> {
            if (view.getWidth() > 0 && view.getHeight() > 0) {
                Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmap);
                view.draw(canvas);

                callback.onBitmapCaptured(bitmap);
            }
        });
    }

    private void shareBitmap(Bitmap bitmap) {
        try {
            File file = new File(this.activity.getCacheDir(), "share.png");
            try (FileOutputStream out = new FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                out.flush();
            }

            Uri uri = FileProvider.getUriForFile(this.activity, this.activity.getPackageName() + ".provider", file);

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/png");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.putExtra(Intent.EXTRA_TEXT, "Mon nouveau score au jeu du #2048");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            this.activity.startActivity(Intent.createChooser(intent, "Partager via"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public interface CaptureCallback {
        void onBitmapCaptured(Bitmap bitmap);
    }
}
