package com.thanh.eventmanageradmin;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.thanh.eventmanageradmin.adapter.EventAdapter;
import com.thanh.eventmanageradmin.adapter.SessionAdapter;
import com.thanh.eventmanageradmin.data.EventDatabaseHelper;
import com.thanh.eventmanageradmin.model.Event;
import com.thanh.eventmanageradmin.model.Session;
import com.thanh.eventmanageradmin.util.FormUtils;
import com.thanh.eventmanageradmin.util.InsetsHelper;

import java.util.List;

/**
 * Shows all the details of one event and lists its sessions. From here the user can edit
 * or delete the event, share its schedule, search its sessions and add new ones.
 */
public class EventDetailsActivity extends AppCompatActivity {

    /** Intent extra holding the id of the event to show. */
    public static final String EXTRA_EVENT_ID = "com.thanh.eventmanageradmin.EXTRA_DETAILS_ID";

    private EventDatabaseHelper dbHelper;
    private long eventId;
    private Event event;

    private EventAdapter.EventViewHolder eventCard;
    private TextView descriptionText;
    private TextView emailText;
    private TextView phoneText;
    private TextView sessionsTotalText;
    private TextView sessionsEmptyText;
    private TextInputEditText sessionSearchEdit;
    private SessionAdapter sessionAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);
        setTitle(R.string.title_event_details);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        InsetsHelper.applySystemBarInsets(findViewById(R.id.details_root));

        dbHelper = EventDatabaseHelper.getInstance(this);
        eventId = getIntent().getLongExtra(EXTRA_EVENT_ID, Event.NO_ID);

        View card = findViewById(R.id.card_event);
        card.setClickable(false);
        card.setFocusable(false);
        // The session total is shown as the heading of the list on this screen
        card.findViewById(R.id.text_event_sessions).setVisibility(View.GONE);
        eventCard = new EventAdapter.EventViewHolder(card);
        descriptionText = findViewById(R.id.text_event_description);
        emailText = findViewById(R.id.text_event_email);
        phoneText = findViewById(R.id.text_event_phone);
        sessionsTotalText = findViewById(R.id.text_sessions_total);
        sessionsEmptyText = findViewById(R.id.text_sessions_empty);

        RecyclerView recyclerView = findViewById(R.id.recycler_sessions);
        sessionAdapter = new SessionAdapter(this::openSession);
        recyclerView.setAdapter(sessionAdapter);

        sessionSearchEdit = findViewById(R.id.edit_session_search);
        FormUtils.onTextChanged(sessionSearchEdit, text -> loadSessions());

        findViewById(R.id.fab_add_session).setOnClickListener(v -> {
            Intent intent = new Intent(this, SessionFormActivity.class);
            intent.putExtra(SessionFormActivity.EXTRA_EVENT_ID, eventId);
            startActivity(intent);
        });
    }

    /**
     * Reloads from the database so edits and new sessions appear straight away.
     */
    @Override
    protected void onResume() {
        super.onResume();
        event = dbHelper.getEvent(eventId);
        if (event == null) {
            Toast.makeText(this, R.string.msg_event_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        eventCard.bind(event);
        setOptionalText(descriptionText, event.getDescription());
        setOptionalText(emailText, event.getEmail());
        setOptionalText(phoneText, event.getPhone());
        sessionsTotalText.setText(getString(R.string.sessions_total, event.getSessionCount()));
        loadSessions();
    }

    private static void setOptionalText(TextView view, String text) {
        view.setText(text);
        view.setVisibility(text.isEmpty() ? View.GONE : View.VISIBLE);
    }

    /**
     * Shows the sessions matching the search box.
     */
    private void loadSessions() {
        String text = FormUtils.textOf(sessionSearchEdit);
        List<Session> sessions = dbHelper.getSessions(eventId, text);
        sessionAdapter.setSessions(sessions);
        sessionsEmptyText.setText(text.isEmpty() ? R.string.empty_sessions
                : R.string.empty_sessions_search);
        sessionsEmptyText.setVisibility(sessions.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openSession(Session session) {
        Intent intent = new Intent(this, SessionDetailsActivity.class);
        intent.putExtra(SessionDetailsActivity.EXTRA_SESSION_ID, session.getId());
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_event_details, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_edit) {
            Intent intent = new Intent(this, EventFormActivity.class);
            intent.putExtra(EventFormActivity.EXTRA_EVENT_ID, eventId);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_export) {
            shareSchedule();
            return true;
        } else if (id == R.id.action_delete) {
            confirmDelete();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Sends the event's schedule as plain text to any app the user picks.
     */
    private void shareSchedule() {
        List<Session> sessions = dbHelper.getSessions(eventId, "");
        if (sessions.isEmpty()) {
            Toast.makeText(this, R.string.msg_no_sessions_to_export, Toast.LENGTH_SHORT).show();
            return;
        }
        StringBuilder schedule = new StringBuilder(
                getString(R.string.schedule_title, event.getName(), event.getDate()));
        for (Session session : sessions) {
            schedule.append('\n').append(getString(R.string.schedule_line,
                    session.getTime(), session.getName(), session.getType()));
        }
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, event.getName());
        intent.putExtra(Intent.EXTRA_TEXT, schedule.toString());
        startActivity(Intent.createChooser(intent, getString(R.string.action_export_schedule)));
    }

    /**
     * Asks for confirmation, stating how many sessions will be deleted with the event.
     */
    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_with_sessions, event.getName(),
                        event.getSessionCount()))
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    dbHelper.deleteEvent(eventId);
                    Toast.makeText(this, getString(R.string.msg_event_deleted, event.getName()),
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .show();
    }
}
