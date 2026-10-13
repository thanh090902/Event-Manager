package com.thanh.eventmanageradmin.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.thanh.eventmanageradmin.R;
import com.thanh.eventmanageradmin.model.Event;

import java.util.List;

/**
 * RecyclerView adapter that shows each {@link Event} as a card (layout item_event.xml).
 */
public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    private final List<Event> events;

    /**
     * @param events the list to display; the adapter reads it directly, so call
     *               notifyDataSetChanged() after the list changes
     */
    public EventAdapter(List<Event> events) {
        this.events = events;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    /**
     * Fills a card with the event's details and colours the type label by event type.
     */
    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = events.get(position);
        holder.nameText.setText(event.getName());
        holder.dateText.setText(event.getDate());
        holder.locationText.setText(event.getLocation());
        holder.organiserText.setText(event.getOrganiser());
        holder.typeText.setText(event.getType());

        int color = ContextCompat.getColor(holder.itemView.getContext(),
                colorForType(event.getType()));
        holder.typeText.setBackgroundTintList(ColorStateList.valueOf(color));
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
     * Holds references to the views of one card so they are looked up only once.
     */
    static class EventViewHolder extends RecyclerView.ViewHolder {
        final TextView nameText;
        final TextView typeText;
        final TextView dateText;
        final TextView locationText;
        final TextView organiserText;

        EventViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.text_event_name);
            typeText = itemView.findViewById(R.id.text_event_type);
            dateText = itemView.findViewById(R.id.text_event_date);
            locationText = itemView.findViewById(R.id.text_event_location);
            organiserText = itemView.findViewById(R.id.text_event_organiser);
        }
    }
}
