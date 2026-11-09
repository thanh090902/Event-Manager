package com.thanh.eventmanageradmin;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.thanh.eventmanageradmin.adapter.EventAdapter;
import com.thanh.eventmanageradmin.cloud.CloudUploader;
import com.thanh.eventmanageradmin.cloud.SyncState;
import com.thanh.eventmanageradmin.data.EventDatabaseHelper;
import com.thanh.eventmanageradmin.model.Event;
import com.thanh.eventmanageradmin.util.FormUtils;
import com.thanh.eventmanageradmin.util.InsetsHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Launcher screen: lists and searches saved events and uploads them to the cloud.
 * Tapping a card opens {@link EventDetailsActivity}; the + button opens
 * {@link EventFormActivity} to add a new event.
 */
public class MainActivity extends AppCompatActivity {

    private static final String STATE_FILTER_DATE = "filter_date";
    private static final String STATE_FILTER_ORGANISER = "filter_organiser";

    private EventDatabaseHelper dbHelper;
    private CloudUploader cloudUploader;
    private SyncState syncState;
    private EventAdapter adapter;
    private TextView emptyText;
    private TextInputEditText searchEdit;
    private Chip filterChip;
    private String filterDate = "";
    private String filterOrganiser = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle(R.string.title_events);
        InsetsHelper.applySystemBarInsets(findViewById(R.id.main_root));

        dbHelper = EventDatabaseHelper.getInstance(this);
        cloudUploader = new CloudUploader(this);
        syncState = new SyncState(this);

        if (savedInstanceState != null) {
            filterDate = savedInstanceState.getString(STATE_FILTER_DATE, "");
            filterOrganiser = savedInstanceState.getString(STATE_FILTER_ORGANISER, "");
        }

        RecyclerView recyclerView = findViewById(R.id.recycler_events);
        emptyText = findViewById(R.id.text_empty);
        adapter = new EventAdapter(this::openDetails);
        recyclerView.setAdapter(adapter);

        searchEdit = findViewById(R.id.edit_search);
        FormUtils.onTextChanged(searchEdit, text -> loadEvents());
        TextInputLayout searchLayout = findViewById(R.id.layout_search);
        searchLayout.setEndIconOnClickListener(v -> showAdvancedSearch());

        filterChip = findViewById(R.id.chip_filter);
        filterChip.setOnCloseIconClickListener(v -> applyFilters("", ""));
        updateFilterChip();

        FloatingActionButton fab = findViewById(R.id.fab_add_event);
        fab.setOnClickListener(v ->
                startActivity(new Intent(this, EventFormActivity.class)));
    }

    /**
     * Reloads events every time the screen becomes visible, so changes made on other
     * screens appear straight away, and sends any pending changes to the cloud.
     */
    @Override
    protected void onResume() {
        super.onResume();
        loadEvents();
        updateSyncSubtitle();
        if (syncState.hasPendingChanges() && cloudUploader.isConfigured()
                && cloudUploader.isOnline()) {
            upload(false);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_FILTER_DATE, filterDate);
        outState.putString(STATE_FILTER_ORGANISER, filterOrganiser);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_upload) {
            upload(true);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Shows the events matching the search box and the advanced filters.
     */
    private void loadEvents() {
        String text = FormUtils.textOf(searchEdit);
        List<Event> events = dbHelper.searchEvents(text, filterDate, filterOrganiser);
        adapter.setEvents(events);

        boolean searching = !text.isEmpty() || !filterDate.isEmpty()
                || !filterOrganiser.isEmpty();
        emptyText.setText(searching ? R.string.empty_search : R.string.empty_events);
        emptyText.setVisibility(events.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /**
     * Opens the dialog for searching by date and organiser, pre-filled with active filters.
     */
    private void showAdvancedSearch() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_advanced_search, null);
        TextInputEditText dateEdit = view.findViewById(R.id.edit_filter_date);
        TextInputEditText organiserEdit = view.findViewById(R.id.edit_filter_organiser);
        TextInputLayout dateLayout = view.findViewById(R.id.layout_filter_date);
        dateEdit.setText(filterDate);
        organiserEdit.setText(filterOrganiser);
        dateEdit.setOnClickListener(v -> FormUtils.showDatePicker(this, dateEdit));
        dateLayout.setEndIconOnClickListener(v -> FormUtils.showDatePicker(this, dateEdit));

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.title_advanced_search)
                .setView(view)
                .setNeutralButton(R.string.btn_clear, (dialog, which) -> applyFilters("", ""))
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.btn_search, (dialog, which) -> applyFilters(
                        FormUtils.textOf(dateEdit), FormUtils.textOf(organiserEdit)))
                .show();
    }

    /**
     * Stores the advanced filters, shows them in the chip and refreshes the list.
     */
    private void applyFilters(String date, String organiser) {
        filterDate = date;
        filterOrganiser = organiser;
        updateFilterChip();
        loadEvents();
    }

    private void updateFilterChip() {
        List<String> parts = new ArrayList<>();
        if (!filterDate.isEmpty()) {
            parts.add(getString(R.string.filter_date, filterDate));
        }
        if (!filterOrganiser.isEmpty()) {
            parts.add(getString(R.string.filter_organiser, filterOrganiser));
        }
        filterChip.setText(String.join(getString(R.string.filter_separator), parts));
        filterChip.setVisibility(parts.isEmpty() ? View.GONE : View.VISIBLE);
    }

    /**
     * Uploads all events on a background thread.
     *
     * @param showResult true when the user asked for the upload, so every outcome is
     *                   shown; automatic uploads only update the subtitle
     */
    private void upload(boolean showResult) {
        setSubtitle(R.string.sync_uploading);
        cloudUploader.uploadAll(result -> {
            updateSyncSubtitle();
            if (showResult) {
                Toast.makeText(this, messageFor(result), Toast.LENGTH_LONG).show();
            }
        });
    }

    private int messageFor(CloudUploader.Result result) {
        switch (result) {
            case SUCCESS:
                return R.string.msg_upload_success;
            case NO_NETWORK:
                return R.string.msg_upload_no_network;
            case NOT_CONFIGURED:
                return R.string.msg_upload_not_configured;
            default:
                return R.string.msg_upload_failed;
        }
    }

    private void updateSyncSubtitle() {
        if (!cloudUploader.isConfigured()) {
            setSubtitle(R.string.msg_upload_not_configured);
        } else {
            setSubtitle(syncState.hasPendingChanges() ? R.string.sync_pending
                    : R.string.sync_all_uploaded);
        }
    }

    private void setSubtitle(int textRes) {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setSubtitle(textRes);
        }
    }

    /**
     * Opens the full details of the tapped event.
     */
    private void openDetails(Event event) {
        Intent intent = new Intent(this, EventDetailsActivity.class);
        intent.putExtra(EventDetailsActivity.EXTRA_EVENT_ID, event.getId());
        startActivity(intent);
    }
}
