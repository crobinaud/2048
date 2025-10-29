package com.example.game2048;

import android.content.Intent;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;

public abstract class BaseActivity extends AppCompatActivity {

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.action_main) {
            startActivity(new Intent(this, MainActivity.class));
        } else if (itemId == R.id.action_multiplayer) {
            startActivity(new Intent(this, MultiplayerActivity.class));
        } else if (itemId == R.id.action_stats) {
            startActivity(new Intent(this, StatsActivity.class));
        } else if (itemId == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else {
            return super.onOptionsItemSelected(item);
        }

        return true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        finish();
    }
}