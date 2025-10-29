package com.example.game2048;

import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.IBinder;

import androidx.preference.PreferenceManager;

public class MusicService extends Service {

    private MediaPlayer mediaPlayer;

    @Override
    public void onCreate() {
        super.onCreate();
        mediaPlayer = MediaPlayer.create(this, R.raw.background_music);
        mediaPlayer.setLooping(true);
        mediaPlayer.setVolume(0.5f, 0.5f);
        setVolumeFromPreferences();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getAction() != null) {
            switch (intent.getAction()) {
                case "PAUSE_MUSIC":
                    pauseMusic();
                    break;
                case "RESUME_MUSIC":
                    resumeMusic();
                    break;
                case "UPDATE_VOLUME":
                    setVolumeFromPreferences();
                    break;
            }
        } else if (!mediaPlayer.isPlaying()) mediaPlayer.start();
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
        }
    }

    private void pauseMusic() {
        if (mediaPlayer.isPlaying()) mediaPlayer.pause();
    }

    private void resumeMusic() {
        if (!mediaPlayer.isPlaying()) mediaPlayer.start();
    }

    private void setVolumeFromPreferences() {
        int volume = PreferenceManager.getDefaultSharedPreferences(this).getInt("music_volume", 50);
        mediaPlayer.setVolume(volume / 100.0f, volume / 100.0f);
    }
}