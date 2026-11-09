package com.thanh.eventmanageradmin.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.TextViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.thanh.eventmanageradmin.R;
import com.thanh.eventmanageradmin.model.Event;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter that shows each {@link Event} as a card (layout item_event.xml).
 */
public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    /**
     * Callback for when the user taps an event card.
     */
    public interface OnEventClickListener {
        void onEventClick(Event event);
    }

    private final List<Event> events = new ArrayList<>();
    private final OnEventClickListener clickListener;

    /**
     * @param clickListener called with the tapped event (used to open the edit screen)
     */
    public EventAdapter(OnEventClickListener clickListener) {
        this.clickListener = clickListener;
    }

    /**
     * Replaces the displayed events, e.g. after reloading them from the database.
     */
    public void setEvents(List<Event> newEvents) {
        events.clear();
        events.addAll(newEvents);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    /**
     * Fills a card and makes it open the tapped event.
     */
    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = events.get(position);
        holder.bind(event);
        holder.itemView.setOnClickListener(v -> clickListener.onEventClick(event));
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    /**
     * Maps an event type name to its colour resource.
     */
    @ColorRes
    private static int colorForType(String type) {
        switch (type) {
            case "Conference":
                return R.color.type_conference;
            case "Workshop":
                return R.color.type_workshop;
            case "Seminar":
                return R.color.type_seminar;
            case "Social":
                return R.color.type_social;
            default:
                return R.color.type_other;
        }
    }

    /**
     * Maps an event status name to its colour resource.
     */
    @ColorRes
    private static int colorForStatus(String status) {
        switch (status) {
            case "Completed":
                return R.color.status_completed;
            case "Cancelled":
                return R.color.status_cancelled;
            default:
                return R.color.status_upcoming;
        }
    }

    /**
     * Holds references to the views of one card so they are looked up only once.
     * Also used by the event details screen, which shows the same card.
     */
    public static class EventViewHolder extends RecyclerView.ViewHolder {
        final TextView nameText;
        final TextView typeText;
        final TextView dateText;
        final TextView locationText;
        final TextView organiserText;
        final TextView statusText;
        final TextView sessionsText;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.text_event_name);
            typeText = itemView.findViewById(R.id.text_event_type);
            dateText = itemView.findViewById(R.id.text_event_date);
            locationText = itemView.findViewById(R.id.text_event_location);
            organiserText = itemView.findViewById(R.id.text_event_organiser);
            statusText = itemView.findViewById(R.id.text_event_status);
            sessionsText = itemView.findViewById(R.id.text_event_sessions);
        }

        /**
         * Fills the card with the event's details and colours the type label and status.
         */
        public void bind(Event event) {
            Context context = itemView.getContext();
            nameText.setText(event.getName());
            dateText.setText(event.getDate());
            locationText.setText(event.getLocation());
            organiserText.setText(event.getOrganiser());
            typeText.setText(event.getType());
            statusText.setText(event.getStatus());
            sessionsText.setText(context.getString(R.string.sessions_total,
                    event.getSessionCount()));

            int typeColor = ContextCompat.getColor(context, colorForType(event.getType()));
            typeText.setBackgroundTintList(ColorStateList.valueOf(typeColor));

            int statusColor = ContextCompat.getColor(context, colorForStatus(event.getStatus()));
            statusText.setTextColor(statusColor);
            TextViewCompat.setCompoundDrawableTintList(statusText,
                    ColorStateList.valueOf(statusColor));
        }
    }
}
