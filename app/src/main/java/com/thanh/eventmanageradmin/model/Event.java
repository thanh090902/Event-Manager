package com.thanh.eventmanageradmin.model;

/**
 * Plain data model for a single event entry.
 * Holds the five fields required by Exercise 2: name, date, location, organiser and type.
 */
public class Event {

    private final String name;
    private final String date;
    private final String location;
    private final String organiser;
    private final String type;

    /**
     * Creates a new event.
     *
     * @param name      event name
     * @param date      event date formatted as DD/MM/YYYY
     * @param location  where the event takes place
     * @param organiser person or group organising the event
     * @param type      one of Conference, Workshop, Seminar, Social, Other
     */
    public Event(String name, String date, String location, String organiser, String type) {
        this.name = name;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public String getDate() {
        return date;
    }

    public String getLocation() {
        return location;
    }

    public String getOrganiser() {
        return organiser;
    }

    public String getType() {
        return type;
    }
}
