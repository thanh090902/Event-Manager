package com.thanh.eventmanageradmin.model;

/**
 * Plain data model for a single event entry, mapped to one row of the events table.
 */
public class Event {

    /** Id used for an event that has not been saved to the database yet. */
    public static final long NO_ID = -1;

    private final long id;
    private final String name;
    private final String date;
    private final String location;
    private final String organiser;
    private final String type;
    private final String status;

    /**
     * Creates an event.
     *
     * @param id        database row id, or {@link #NO_ID} for a new event
     * @param name      event name
     * @param date      event date formatted as DD/MM/YYYY
     * @param location  where the event takes place
     * @param organiser person or group organising the event
     * @param type      one of Conference, Workshop, Seminar, Social, Other
     * @param status    one of Upcoming, Completed, Cancelled
     */
    public Event(long id, String name, String date, String location,
                 String organiser, String type, String status) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.type = type;
        this.status = status;
    }

    public long getId() {
        return id;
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

    public String getStatus() {
        return status;
    }
}
