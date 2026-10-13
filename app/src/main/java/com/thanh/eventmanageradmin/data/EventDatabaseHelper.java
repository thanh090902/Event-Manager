package com.thanh.eventmanageradmin.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.thanh.eventmanageradmin.model.Event;

import java.util.ArrayList;
import java.util.List;

/**
 * Creates the SQLite database and provides CRUD (create, read, update, delete)
 * operations for events. Data survives app restarts because it is stored on disk.
 */
public class EventDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "events.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_EVENTS = "events";
    private static final String COL_ID = "_id";
    private static final String COL_NAME = "name";
    private static final String COL_DATE = "date";
    private static final String COL_LOCATION = "location";
    private static final String COL_ORGANISER = "organiser";
    private static final String COL_TYPE = "type";
    private static final String COL_STATUS = "status";

    private static final String SQL_CREATE_EVENTS = "CREATE TABLE " + TABLE_EVENTS + " ("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_NAME + " TEXT NOT NULL, "
            + COL_DATE + " TEXT NOT NULL, "
            + COL_LOCATION + " TEXT NOT NULL, "
            + COL_ORGANISER + " TEXT NOT NULL, "
            + COL_TYPE + " TEXT NOT NULL, "
            + COL_STATUS + " TEXT NOT NULL)";

    private static EventDatabaseHelper instance;

    private EventDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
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
     * Called once, the first time the database is opened, to create the table.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_EVENTS);
    }

    /**
     * Called when DATABASE_VERSION increases. There is only one version so far,
     * so the simple strategy is to drop and recreate the table.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        onCreate(db);
    }

    /**
     * Returns every saved event, oldest first.
     */
    public List<Event> getAllEvents() {
        List<Event> events = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(TABLE_EVENTS, null,
                null, null, null, null, COL_ID + " ASC")) {
            while (cursor.moveToNext()) {
                events.add(fromCursor(cursor));
            }
        }
        return events;
    }

    /**
     * Returns the event with the given id, or null if it no longer exists.
     */
    @Nullable
    public Event getEvent(long id) {
        try (Cursor cursor = getReadableDatabase().query(TABLE_EVENTS, null,
                COL_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null)) {
            return cursor.moveToFirst() ? fromCursor(cursor) : null;
        }
    }

    /**
     * Inserts a new event.
     *
     * @return the new row id, or -1 if the insert failed
     */
    public long insertEvent(Event event) {
        return getWritableDatabase().insert(TABLE_EVENTS, null, toContentValues(event));
    }

    /**
     * Updates the row matching the event's id with the event's current values.
     *
     * @return the number of rows updated (1 on success)
     */
    public int updateEvent(Event event) {
        return getWritableDatabase().update(TABLE_EVENTS, toContentValues(event),
                COL_ID + " = ?", new String[]{String.valueOf(event.getId())});
    }

    /**
     * Deletes the event with the given id.
     *
     * @return the number of rows deleted (1 on success)
     */
    public int deleteEvent(long id) {
        return getWritableDatabase().delete(TABLE_EVENTS,
                COL_ID + " = ?", new String[]{String.valueOf(id)});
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
        return values;
    }

    /**
     * Builds an event from the row the cursor is currently pointing at.
     */
    private static Event fromCursor(Cursor cursor) {
        return new Event(
                cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_ORGANISER)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)));
    }
}
