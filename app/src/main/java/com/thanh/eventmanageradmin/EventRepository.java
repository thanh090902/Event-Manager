package com.thanh.eventmanageradmin;

import com.thanh.eventmanageradmin.model.Event;

import java.util.ArrayList;
import java.util.List;

/**
 * In-memory store for events shared between activities.
 * Uses a singleton ArrayList, so data is lost when the app process ends
 * (persistence is added in Exercise 3).
 */
public final class EventRepository {

    private static EventRepository instance;

    private final List<Event> events = new ArrayList<>();

    private EventRepository() {
    }

    /**
     * Returns the single shared repository instance, creating it on first use.
     */
    public static synchronized EventRepository getInstance() {
        if (instance == null) {
            instance = new EventRepository();
        }
        return instance;
    }

    /**
     * Returns the live list of events (used directly by the RecyclerView adapter).
     */
    public List<Event> getEvents() {
        return events;
    }

    /**
     * Adds a new event to the end of the list.
     */
    public void addEvent(Event event) {
        events.add(event);
    }
}
