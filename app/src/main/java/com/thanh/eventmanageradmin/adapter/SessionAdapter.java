package com.thanh.eventmanageradmin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.thanh.eventmanageradmin.R;
import com.thanh.eventmanageradmin.model.Session;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter that shows each {@link Session} as a card (layout item_session.xml).
 */
public class SessionAdapter extends RecyclerView.Adapter<SessionAdapter.SessionViewHolder> {

    /**
     * Callback for when the user taps a session card.
     */
    public interface OnSessionClickListener {
        void onSessionClick(Session session);
    }

    private final List<Session> sessions = new ArrayList<>();
    private final OnSessionClickListener clickListener;

    public SessionAdapter(OnSessionClickListener clickListener) {
        this.clickListener = clickListener;
    }

    /**
     * Replaces the displayed sessions, e.g. after reloading them from the database.
     */
    public void setSessions(List<Session> newSessions) {
        sessions.clear();
        sessions.addAll(newSessions);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SessionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_session, parent, false);
        return new SessionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SessionViewHolder holder, int position) {
        Session session = sessions.get(position);
        holder.bind(session);
        holder.itemView.setOnClickListener(v -> clickListener.onSessionClick(session));
    }

    @Override
    public int getItemCount() {
        return sessions.size();
    }

    /**
     * Holds references to the views of one card. Also used by the session details screen.
     */
    public static class SessionViewHolder extends RecyclerView.ViewHolder {
        final TextView nameText;
        final TextView typeText;
        final TextView timeText;
        final TextView speakerText;
        final TextView roomText;

        public SessionViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.text_session_name);
            typeText = itemView.findViewById(R.id.text_session_type);
            timeText = itemView.findViewById(R.id.text_session_time);
            speakerText = itemView.findViewById(R.id.text_session_speaker);
            roomText = itemView.findViewById(R.id.text_session_room);
        }

        /**
         * Fills the card; the optional speaker and room lines are hidden when empty.
         */
        public void bind(Session session) {
            nameText.setText(session.getName());
            typeText.setText(session.getType());
            timeText.setText(session.getTime());
            setOptionalText(speakerText, session.getSpeaker());
            setOptionalText(roomText, session.getRoom());
        }

        private static void setOptionalText(TextView view, String text) {
            view.setText(text);
            view.setVisibility(text.isEmpty() ? View.GONE : View.VISIBLE);
        }
    }
}
