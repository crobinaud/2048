package com.example.game2048;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

public class SettingsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.settings_container, new SettingsFragment())
                .commit();
    }

    public static class SettingsFragment extends PreferenceFragmentCompat {

        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.preferences, rootKey);

            findPreference("music_volume").setOnPreferenceChangeListener((pref, newValue) -> {
                updateSharedPreferences("music_volume", (int) newValue);
                startMusicService();
                return true;
            });

            Preference darkModePref = findPreference("enable_darkmode");
            if (darkModePref != null) {
                darkModePref.setOnPreferenceChangeListener((pref, newValue) -> {
                    AppCompatDelegate.setDefaultNightMode((boolean) newValue
                            ? AppCompatDelegate.MODE_NIGHT_YES
                            : AppCompatDelegate.MODE_NIGHT_NO);
                    return true;
                });
            }
        }

        private void updateSharedPreferences(String key, int value) {
            SharedPreferences prefs = requireActivity().getSharedPreferences("com.example.game2048", MODE_PRIVATE);
            prefs.edit().putInt(key, value).apply();
        }

        private void startMusicService() {
            requireActivity().startService(new Intent(requireActivity(), MusicService.class)
                    .setAction("UPDATE_VOLUME"));
        }
    }
}
