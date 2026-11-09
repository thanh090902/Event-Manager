package com.thanh.eventmanageradmin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.thanh.eventmanageradmin.data.EventDatabaseHelper;
import com.thanh.eventmanageradmin.model.Event;
import com.thanh.eventmanageradmin.model.Session;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/**
 * Checks the SQLite operations on a device. Test events are removed afterwards,
 * so any events already saved in the app are left alone.
 */
@RunWith(AndroidJUnit4.class)
public class EventDatabaseHelperTest {

    private static final String PREFIX = "ZZTest ";

    private EventDatabaseHelper db;
    private long eventId;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        db = EventDatabaseHelper.getInstance(context);
        eventId = db.insertEvent(event(PREFIX + "Summit", "01/02/2030", "Test Society",
                "Yearly gathering"));
    }

    @After
    public void tearDown() {
        for (Event event : db.searchEvents(PREFIX, "", "")) {
            db.deleteEvent(event.getId());
        }
    }

    private static Event event(String name, String date, String organiser, String description) {
        return new Event(Event.NO_ID, name, date, "Room", organiser, "Other", "Upcoming",
                description, "", "");
    }

    private long addSession(String name, String time, String description) {
        return db.insertSession(new Session(Session.NO_ID, eventId, name, time, "", "",
                "Keynote", description));
    }

    @Test
    public void insertsAndReadsOptionalFields() {
        long id = db.insertEvent(new Event(Event.NO_ID, PREFIX + "Full", "02/02/2030", "Hall",
                "Org", "Social", "Cancelled", "Text", "a@b.co", "0123456789"));
        Event saved = db.getEvent(id);
        assertNotNull(saved);
        assertEquals("Text", saved.getDescription());
        assertEquals("a@b.co", saved.getEmail());
        assertEquals("0123456789", saved.getPhone());
    }

    @Test
    public void detectsDuplicateNameAndDateIgnoringCase() {
        assertTrue(db.eventExists((PREFIX + "Summit").toUpperCase(), "01/02/2030", Event.NO_ID));
        assertFalse(db.eventExists(PREFIX + "Summit", "02/02/2030", Event.NO_ID));
    }

    @Test
    public void eventDoesNotCountAsDuplicateOfItself() {
        assertFalse(db.eventExists(PREFIX + "Summit", "01/02/2030", eventId));
    }

    @Test
    public void countsSessionsPerEvent() {
        addSession("One", "09:00", "");
        addSession("Two", "10:00", "");
        Event event = db.getEvent(eventId);
        assertNotNull(event);
        assertEquals(2, event.getSessionCount());
    }

    @Test
    public void listsSessionsInTimeOrder() {
        addSession("Late", "15:00", "");
        addSession("Early", "08:30", "");
        List<Session> sessions = db.getSessions(eventId, "");
        assertEquals("Early", sessions.get(0).getName());
        assertEquals("Late", sessions.get(1).getName());
    }

    @Test
    public void updatesAndDeletesSession() {
        long id = addSession("Old", "09:00", "");
        db.updateSession(new Session(id, eventId, "New", "09:30", "Ann", "R1", "Others", "d"));
        Session updated = db.getSession(id);
        assertNotNull(updated);
        assertEquals("New", updated.getName());
        assertEquals("Ann", updated.getSpeaker());

        assertEquals(1, db.deleteSession(id));
        assertNull(db.getSession(id));
    }

    @Test
    public void deletingEventDeletesItsSessions() {
        long sessionId = addSession("Child", "09:00", "");
        db.deleteEvent(eventId);
        assertNull(db.getEvent(eventId));
        assertNull(db.getSession(sessionId));
    }

    @Test
    public void searchesEventsByNameAndDescription() {
        assertEquals(1, db.searchEvents(PREFIX + "sum", "", "").size());
        assertEquals(1, db.searchEvents("yearly gath", "", "").size());
        assertEquals(0, db.searchEvents("no such event here", "", "").size());
    }

    @Test
    public void advancedSearchCombinesDateAndOrganiser() {
        assertEquals(1, db.searchEvents("", "01/02/2030", "test soc").size());
        assertEquals(0, db.searchEvents("", "02/02/2030", "test soc").size());
    }

    @Test
    public void searchesSessionsByNameAndDescription() {
        addSession("Opening", "09:00", "Welcome talk");
        addSession("Panel", "10:00", "Cloud security");
        assertEquals(1, db.getSessions(eventId, "open").size());
        assertEquals(1, db.getSessions(eventId, "SECURITY").size());
        assertEquals(0, db.getSessions(eventId, "missing").size());
    }
}
