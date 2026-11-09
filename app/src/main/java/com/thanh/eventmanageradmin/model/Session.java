package com.thanh.eventmanageradmin.model;

/**
 * Plain data model for one session of an event, mapped to one row of the sessions table.
 */
public class Session {

    /** Id used for a session that has not been saved to the database yet. */
    public static final long NO_ID = -1;

    private final long id;
    private final long eventId;
    private final String name;
    private final String time;
    private final String speaker;
    private final String room;
    private final String type;
    private final String description;

    /**
     * Creates a session.
     *
     * @param id          auto-generated session id, or {@link #NO_ID} for a new session
     * @param eventId     id of the event this session belongs to
     * @param name        session name
     * @param time        start time formatted as HH:mm
     * @param speaker     optional speaker (empty string if not given)
     * @param room        optional room (empty string if not given)
     * @param type        one of Workshop, Presentation, Panel Discussion, Networking,
     *                    Keynote, Others
     * @param description optional description (empty string if not given)
     */
    public Session(long id, long eventId, String name, String time, String speaker,
                   String room, String type, String description) {
        this.id = id;
        this.eventId = eventId;
        this.name = name;
        this.time = time;
        this.speaker = speaker;
        this.room = room;
        this.type = type;
        this.description = description;
    }

    public long getId() {
        return id;
    }

    public long getEventId() {
        return eventId;
    }

    public String getName() {
        return name;
    }

    public String getTime() {
        return time;
    }

    public String getSpeaker() {
        return speaker;
    }

    public String getRoom() {
        return room;
    }

    public String getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }
}
