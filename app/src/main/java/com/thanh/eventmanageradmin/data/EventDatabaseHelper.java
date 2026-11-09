package com.thanh.eventmanageradmin.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.thanh.eventmanageradmin.cloud.SyncState;
import com.thanh.eventmanageradmin.model.Event;
import com.thanh.eventmanageradmin.model.Session;

import java.util.ArrayList;
import java.util.List;

/**
 * Creates the SQLite database and provides CRUD (create, read, update, delete) and search
 * operations for events and their sessions. Every write marks the local data as changed
 * so that it is synchronised with the cloud on the next upload.
 */
public class EventDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "events.db";
    /** Version 2 added description, email and phone to events, and the sessions table. */
    private static final int DATABASE_VERSION = 2;

    private static final String TABLE_EVENTS = "events";
    private static final String COL_ID = "_id";
    private static final String COL_NAME = "name";
    private static final String COL_DATE = "date";
    private static final String COL_LOCATION = "location";
    private static final String COL_ORGANISER = "organiser";
    private static final String COL_TYPE = "type";
    private static final String COL_STATUS = "status";
    private static final String COL_DESCRIPTION = "description";
    private static final String COL_EMAIL = "email";
    private static final String COL_PHONE = "phone";
    private static final String COL_SESSION_COUNT = "session_count";

    private static final String TABLE_SESSIONS = "sessions";
    private static final String COL_EVENT_ID = "event_id";
    private static final String COL_TIME = "time";
    private static final String COL_SPEAKER = "speaker";
    private static final String COL_ROOM = "room";

    private static final String SQL_CREATE_EVENTS = "CREATE TABLE " + TABLE_EVENTS + " ("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_NAME + " TEXT NOT NULL, "
            + COL_DATE + " TEXT NOT NULL, "
            + COL_LOCATION + " TEXT NOT NULL, "
            + COL_ORGANISER + " TEXT NOT NULL, "
            + COL_TYPE + " TEXT NOT NULL, "
            + COL_STATUS + " TEXT NOT NULL, "
            + COL_DESCRIPTION + " TEXT NOT NULL DEFAULT '', "
            + COL_EMAIL + " TEXT NOT NULL DEFAULT '', "
            + COL_PHONE + " TEXT NOT NULL DEFAULT '')";

    /** ON DELETE CASCADE makes SQLite remove an event's sessions when the event is deleted. */
    private static final String SQL_CREATE_SESSIONS = "CREATE TABLE " + TABLE_SESSIONS + " ("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_EVENT_ID + " INTEGER NOT NULL REFERENCES " + TABLE_EVENTS + "(" + COL_ID
            + ") ON DELETE CASCADE, "
            + COL_NAME + " TEXT NOT NULL, "
            + COL_TIME + " TEXT NOT NULL, "
            + COL_SPEAKER + " TEXT NOT NULL DEFAULT '', "
            + COL_ROOM + " TEXT NOT NULL DEFAULT '', "
            + COL_TYPE + " TEXT NOT NULL, "
            + COL_DESCRIPTION + " TEXT NOT NULL DEFAULT '')";

    /** Selects events together with the number of sessions each one has. */
    private static final String SQL_SELECT_EVENTS = "SELECT e.*, (SELECT COUNT(*) FROM "
            + TABLE_SESSIONS + " s WHERE s." + COL_EVENT_ID + " = e." + COL_ID + ") AS "
            + COL_SESSION_COUNT + " FROM " + TABLE_EVENTS + " e";

    private static EventDatabaseHelper instance;

    private final SyncState syncState;

    private EventDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        syncState = new SyncState(context);
    }

    /**
     * Returns the single shared helper. The application context is used so that
     * no Activity is leaked by the static reference.
     */
    public static synchronized EventDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new EventDatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    /**
     * SQLite ignores foreign keys unless asked, and ON DELETE CASCADE needs them.
     */
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    /**
     * Called once, the first time the database is opened on a fresh install.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_EVENTS);
        db.execSQL(SQL_CREATE_SESSIONS);
    }

    /**
     * Upgrades an older database without losing the user's events.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL(addColumnSql(COL_DESCRIPTION));
            db.execSQL(addColumnSql(COL_EMAIL));
            db.execSQL(addColumnSql(COL_PHONE));
            db.execSQL(SQL_CREATE_SESSIONS);
            // Events saved before this version have never been uploaded
            syncState.markChanged();
        }
    }

    private static String addColumnSql(String column) {
        return "ALTER TABLE " + TABLE_EVENTS + " ADD COLUMN " + column
                + " TEXT NOT NULL DEFAULT ''";
    }

    // ---------- Events ----------

    /**
     * Returns every saved event, oldest first, including its session count.
     */
    public List<Event> getAllEvents() {
        return queryEvents(SQL_SELECT_EVENTS + " ORDER BY e." + COL_ID + " ASC", null);
    }

    /**
     * Finds events matching all the given criteria. Empty criteria are ignored.
     *
     * @param text      matched anywhere in the name or description, ignoring case
     * @param date      exact date as DD/MM/YYYY
     * @param organiser matched anywhere in the organiser, ignoring case
     */
    public List<Event> searchEvents(String text, String date, String organiser) {
        StringBuilder where = new StringBuilder();
        List<String> args = new ArrayList<>();
        if (!text.isEmpty()) {
            appendCondition(where, "(e." + COL_NAME + " LIKE ? OR e." + COL_DESCRIPTION
                    + " LIKE ?)");
            args.add(likePattern(text));
            args.add(likePattern(text));
        }
        if (!date.isEmpty()) {
            appendCondition(where, "e." + COL_DATE + " = ?");
            args.add(date);
        }
        if (!organiser.isEmpty()) {
            appendCondition(where, "e." + COL_ORGANISER + " LIKE ?");
            args.add(likePattern(organiser));
        }
        return queryEvents(SQL_SELECT_EVENTS + where + " ORDER BY e." + COL_ID + " ASC",
                args.toArray(new String[0]));
    }

    private static void appendCondition(StringBuilder where, String condition) {
        where.append(where.length() == 0 ? " WHERE " : " AND ").append(condition);
    }

    private static String likePattern(String text) {
        return "%" + text + "%";
    }

    /**
     * Returns the event with the given id, or null if it no longer exists.
     */
    @Nullable
    public Event getEvent(long id) {
        List<Event> events = queryEvents(SQL_SELECT_EVENTS + " WHERE e." + COL_ID + " = ?",
                new String[]{String.valueOf(id)});
        return events.isEmpty() ? null : events.get(0);
    }

    /**
     * Checks whether another event already has this name (ignoring case) and date.
     *
     * @param excludeId event to ignore, so an event being edited does not match itself
     */
    public boolean eventExists(String name, String date, long excludeId) {
        String sql = "SELECT 1 FROM " + TABLE_EVENTS + " WHERE " + COL_NAME
                + " = ? COLLATE NOCASE AND " + COL_DATE + " = ? AND " + COL_ID + " != ?";
        try (Cursor cursor = getReadableDatabase().rawQuery(sql,
                new String[]{name, date, String.valueOf(excludeId)})) {
            return cursor.moveToFirst();
        }
    }

    /**
     * Inserts a new event.
     *
     * @return the new row id, or -1 if the insert failed
     */
    public long insertEvent(Event event) {
        long id = getWritableDatabase().insert(TABLE_EVENTS, null, toContentValues(event));
        syncState.markChanged();
        return id;
    }

    /**
     * Updates the row matching the event's id with the event's current values.
     *
     * @return the number of rows updated (1 on success)
     */
    public int updateEvent(Event event) {
        int rows = getWritableDatabase().update(TABLE_EVENTS, toContentValues(event),
                COL_ID + " = ?", new String[]{String.valueOf(event.getId())});
        syncState.markChanged();
        return rows;
    }

    /**
     * Deletes the event with the given id. Its sessions are removed by ON DELETE CASCADE.
     *
     * @return the number of events deleted (1 on success)
     */
    public int deleteEvent(long id) {
        int rows = getWritableDatabase().delete(TABLE_EVENTS,
                COL_ID + " = ?", new String[]{String.valueOf(id)});
        syncState.markChanged();
        return rows;
    }

    private List<Event> queryEvents(String sql, @Nullable String[] args) {
        List<Event> events = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, args)) {
            while (cursor.moveToNext()) {
                events.add(eventFromCursor(cursor));
            }
        }
        return events;
    }

    /**
     * Converts an event into column/value pairs. The id is left out because
     * SQLite generates it on insert and it never changes on update.
     */
    private static ContentValues toContentValues(Event event) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, event.getName());
        values.put(COL_DATE, event.getDate());
        values.put(COL_LOCATION, event.getLocation());
        values.put(COL_ORGANISER, event.getOrganiser());
        values.put(COL_TYPE, event.getType());
        values.put(COL_STATUS, event.getStatus());
        values.put(COL_DESCRIPTION, event.getDescription());
        values.put(COL_EMAIL, event.getEmail());
        values.put(COL_PHONE, event.getPhone());
        return values;
    }

    /**
     * Builds an event from the row the cursor is currently pointing at.
     */
    private static Event eventFromCursor(Cursor cursor) {
        Event event = new Event(
                cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_ORGANISER)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE)));
        event.setSessionCount(cursor.getInt(cursor.getColumnIndexOrThrow(COL_SESSION_COUNT)));
        return event;
    }

    // ---------- Sessions ----------

    /**
     * Returns an event's sessions in time order.
     *
     * @param text matched anywhere in the session name or description, ignoring case;
     *             empty returns all the event's sessions
     */
    public List<Session> getSessions(long eventId, String text) {
        String selection = COL_EVENT_ID + " = ?";
        String[] args = {String.valueOf(eventId)};
        if (!text.isEmpty()) {
            selection += " AND (" + COL_NAME + " LIKE ? OR " + COL_DESCRIPTION + " LIKE ?)";
            args = new String[]{String.valueOf(eventId), likePattern(text), likePattern(text)};
        }
        List<Session> sessions = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(TABLE_SESSIONS, null, selection, args,
                null, null, COL_TIME + " ASC, " + COL_ID + " ASC")) {
            while (cursor.moveToNext()) {
                sessions.add(sessionFromCursor(cursor));
            }
        }
        return sessions;
    }

    /**
     * Returns the session with the given id, or null if it no longer exists.
     */
    @Nullable
    public Session getSession(long id) {
        try (Cursor cursor = getReadableDatabase().query(TABLE_SESSIONS, null,
                COL_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null)) {
            return cursor.moveToFirst() ? sessionFromCursor(cursor) : null;
        }
    }

    /**
     * Inserts a new session; the session id is generated by SQLite.
     *
     * @return the new session id, or -1 if the insert failed
     */
    public long insertSession(Session session) {
        long id = getWritableDatabase().insert(TABLE_SESSIONS, null, toContentValues(session));
        syncState.markChanged();
        return id;
    }

    /**
     * Updates the row matching the session's id.
     *
     * @return the number of rows updated (1 on success)
     */
    public int updateSession(Session session) {
        int rows = getWritableDatabase().update(TABLE_SESSIONS, toContentValues(session),
                COL_ID + " = ?", new String[]{String.valueOf(session.getId())});
        syncState.markChanged();
        return rows;
    }

    /**
     * Deletes the session with the given id.
     *
     * @return the number of rows deleted (1 on success)
     */
    public int deleteSession(long id) {
        int rows = getWritableDatabase().delete(TABLE_SESSIONS,
                COL_ID + " = ?", new String[]{String.valueOf(id)});
        syncState.markChanged();
        return rows;
    }

    private static ContentValues toContentValues(Session session) {
        ContentValues values = new ContentValues();
        values.put(COL_EVENT_ID, session.getEventId());
        values.put(COL_NAME, session.getName());
        values.put(COL_TIME, session.getTime());
        values.put(COL_SPEAKER, session.getSpeaker());
        values.put(COL_ROOM, session.getRoom());
        values.put(COL_TYPE, session.getType());
        values.put(COL_DESCRIPTION, session.getDescription());
        return values;
    }

    private static Session sessionFromCursor(Cursor cursor) {
        return new Session(
                cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getLong(cursor.getColumnIndexOrThrow(COL_EVENT_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TIME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_SPEAKER)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_ROOM)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)));
    }
}
