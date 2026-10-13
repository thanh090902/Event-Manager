package com.thanh.eventmanageradmin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.thanh.eventmanageradmin.adapter.EventAdapter;

/**
 * Launcher screen: shows every event in a RecyclerView and opens
 * {@link AddEventActivity} when the + button is tapped.
 */
public class MainActivity extends AppCompatActivity {

    private EventAdapter adapter;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle(R.string.title_events);
        InsetsHelper.applySystemBarInsets(findViewById(R.id.main_root));

        RecyclerView recyclerView = findViewById(R.id.recycler_events);
        emptyText = findViewById(R.id.text_empty);
        adapter = new EventAdapter(EventRepository.getInstance().getEvents());
        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fab_add_event);
        fab.setOnClickListener(v ->
                startActivity(new Intent(this, AddEventActivity.class)));
    }

    /**
     * Refreshes the list every time the screen becomes visible,
     * so an event added on the Add Event screen appears straight away.
     */
    @Override
    protected void onResume() {
        super.onResume();
        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    /**
     * Shows the "No events yet" message only when the list is empty.
     */
    private void updateEmptyState() {
        boolean isEmpty = adapter.getItemCount() == 0;
        emptyText.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }
}
