package com.thanh.eventmanageradmin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.thanh.eventmanageradmin.adapter.EventAdapter;
import com.thanh.eventmanageradmin.data.EventDatabaseHelper;
import com.thanh.eventmanageradmin.model.Event;

import java.util.List;

/**
 * Launcher screen: shows every saved event in a RecyclerView. Tapping a card opens it
 * for editing; the + button opens {@link EventFormActivity} to add a new event.
 */
public class MainActivity extends AppCompatActivity {

    private EventDatabaseHelper dbHelper;
    private EventAdapter adapter;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle(R.string.title_events);
        InsetsHelper.applySystemBarInsets(findViewById(R.id.main_root));

        dbHelper = EventDatabaseHelper.getInstance(this);

        RecyclerView recyclerView = findViewById(R.id.recycler_events);
        emptyText = findViewById(R.id.text_empty);
        adapter = new EventAdapter(this::openEditScreen);
        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fab_add_event);
        fab.setOnClickListener(v ->
                startActivity(new Intent(this, EventFormActivity.class)));
    }

    /**
     * Reloads events from the database every time the screen becomes visible,
     * so adds, edits and deletes made on the form screen appear straight away.
     */
    @Override
    protected void onResume() {
        super.onResume();
        List<Event> events = dbHelper.getAllEvents();
        adapter.setEvents(events);
        emptyText.setVisibility(events.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /**
     * Opens the form in edit mode for the tapped event.
     */
    private void openEditScreen(Event event) {
        Intent intent = new Intent(this, EventFormActivity.class);
        intent.putExtra(EventFormActivity.EXTRA_EVENT_ID, event.getId());
        startActivity(intent);
    }
}
