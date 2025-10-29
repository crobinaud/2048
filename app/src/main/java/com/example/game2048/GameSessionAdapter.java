package com.example.game2048;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

public class GameSessionAdapter extends BaseAdapter {

    private final Context ctx;
    private final List<GameSession> sessions;

    public GameSessionAdapter(Context context, List<GameSession> sessions) {
        this.ctx = context;
        this.sessions = sessions;
    }

    @Override
    public int getCount() {
        return this.sessions.size();
    }

    @Override
    public Object getItem(int position) {
        return this.sessions.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @SuppressLint("SetTextI18n")
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(this.ctx).inflate(R.layout.session_entry, parent, false);
        }

        GameSession session = (GameSession) getItem(position);

        ((TextView) convertView.findViewById(R.id.session_date)).setText(session.getDate());
        ((TextView) convertView.findViewById(R.id.session_duration)).setText(session.getDuration() + "'");
        ((TextView) convertView.findViewById(R.id.session_score)).setText(String.valueOf(session.getScore()));
        ((TextView) convertView.findViewById(R.id.session_moves)).setText(String.valueOf(session.getMoves()));

        return convertView;
    }
}
