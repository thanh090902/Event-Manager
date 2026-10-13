package com.thanh.eventmanageradmin;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.thanh.eventmanageradmin.data.EventDatabaseHelper;
import com.thanh.eventmanageradmin.model.Event;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Form for adding a new event or editing/deleting an existing one.
 * Started without extras it adds; started with {@link #EXTRA_EVENT_ID} it edits that event.
 * Every field is validated before the event is written to the SQLite database.
 */
public class EventFormActivity extends AppCompatActivity {

    /** Intent extra holding the id of the event to edit. */
    public static final String EXTRA_EVENT_ID = "com.thanh.eventmanageradmin.EXTRA_EVENT_ID";

    private static final int NAME_MIN_LENGTH = 2;
    private static final int NAME_MAX_LENGTH = 50;

    private EventDatabaseHelper dbHelper;
    /** The event being edited, or null when adding a new event. */
    private Event existingEvent;

    private TextInputLayout nameLayout;
    private TextInputLayout dateLayout;
    private TextInputLayout locationLayout;
    private TextInputLayout organiserLayout;
    private TextInputEditText nameEdit;
    private TextInputEditText dateEdit;
    private TextInputEditText locationEdit;
    private TextInputEditText organiserEdit;
    private Spinner typeSpinner;
    private RadioGroup statusGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_form);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        InsetsHelper.applySystemBarInsets(findViewById(R.id.form_root));

        dbHelper = EventDatabaseHelper.getInstance(this);

        nameLayout = findViewById(R.id.layout_name);
        dateLayout = findViewById(R.id.layout_date);
        locationLayout = findViewById(R.id.layout_location);
        organiserLayout = findViewById(R.id.layout_organiser);
        nameEdit = findViewById(R.id.edit_name);
        dateEdit = findViewById(R.id.edit_date);
        locationEdit = findViewById(R.id.edit_location);
        organiserEdit = findViewById(R.id.edit_organiser);
        typeSpinner = findViewById(R.id.spinner_type);
        statusGroup = findViewById(R.id.radio_group_status);
        MaterialButton saveButton = findViewById(R.id.button_save);

        // Both the field and its calendar icon open the date picker
        dateEdit.setOnClickListener(v -> showDatePicker());
        dateLayout.setEndIconOnClickListener(v -> showDatePicker());

        clearErrorOnEdit(nameEdit, nameLayout);
        clearErrorOnEdit(locationEdit, locationLayout);
        clearErrorOnEdit(organiserEdit, organiserLayout);

        long eventId = getIntent().getLongExtra(EXTRA_EVENT_ID, Event.NO_ID);
        if (eventId != Event.NO_ID) {
            existingEvent = dbHelper.getEvent(eventId);
            if (existingEvent == null) {
                Toast.makeText(this, R.string.msg_event_not_found, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            setTitle(R.string.title_edit_event);
            saveButton.setText(R.string.btn_update_event);
            // Only fill the fields on first creation; after rotation the views restore themselves
            if (savedInstanceState == null) {
                populateForm(existingEvent);
            }
        } else {
            setTitle(R.string.title_add_event);
        }

        saveButton.setOnClickListener(v -> saveEvent());
    }

    /**
     * Shows the Delete action only when editing an existing event.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (existingEvent != null) {
            getMenuInflater().inflate(R.menu.menu_event_form, menu);
        }
        return true;
    }

    /**
     * Handles the Up arrow (close the screen) and the Delete action.
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_delete) {
            confirmDelete();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Copies an existing event's values into the form fields.
     */
    private void populateForm(Event event) {
        nameEdit.setText(event.getName());
        dateEdit.setText(event.getDate());
        locationEdit.setText(event.getLocation());
        organiserEdit.setText(event.getOrganiser());

        List<String> types = Arrays.asList(getResources().getStringArray(R.array.event_types));
        int typeIndex = types.indexOf(event.getType());
        typeSpinner.setSelection(Math.max(typeIndex, 0));

        statusGroup.check(radioIdForStatus(event.getStatus()));
    }

    /**
     * Opens a DatePickerDialog (starting at the current value or today)
     * and writes the chosen date into the field as DD/MM/YYYY.
     */
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        String current = textOf(dateEdit);
        if (DateValidator.isValidDate(current)) {
            String[] parts = current.split("/");
            calendar.set(Integer.parseInt(parts[2]),
                    Integer.parseInt(parts[1]) - 1,
                    Integer.parseInt(parts[0]));
        }

        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    // month is 0-based in DatePicker, so add 1 for display
                    String date = String.format(Locale.UK, "%02d/%02d/%04d",
                            dayOfMonth, month + 1, year);
                    dateEdit.setText(date);
                    dateLayout.setError(null);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    /**
     * Validates the form; if everything is valid, inserts a new event or updates
     * the existing one in the database, then closes the screen.
     */
    private void saveEvent() {
        if (!validateForm()) {
            Toast.makeText(this, R.string.msg_fix_errors, Toast.LENGTH_SHORT).show();
            return;
        }

        long id = existingEvent == null ? Event.NO_ID : existingEvent.getId();
        Event event = new Event(
                id,
                textOf(nameEdit),
                textOf(dateEdit),
                textOf(locationEdit),
                textOf(organiserEdit),
                typeSpinner.getSelectedItem().toString(),
                selectedStatus());

        boolean success;
        int messageRes;
        if (existingEvent == null) {
            success = dbHelper.insertEvent(event) != -1;
            messageRes = R.string.msg_event_added;
        } else {
            success = dbHelper.updateEvent(event) == 1;
            messageRes = R.string.msg_event_updated;
        }

        if (!success) {
            Toast.makeText(this, R.string.msg_save_failed, Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, getString(messageRes, event.getName()), Toast.LENGTH_SHORT).show();
        finish();
    }

    /**
     * Asks the user to confirm before permanently deleting the event.
     */
    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, existingEvent.getName()))
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> deleteEvent())
                .show();
    }

    /**
     * Removes the event from the database and returns to the list.
     */
    private void deleteEvent() {
        dbHelper.deleteEvent(existingEvent.getId());
        Toast.makeText(this, getString(R.string.msg_event_deleted, existingEvent.getName()),
                Toast.LENGTH_SHORT).show();
        finish();
    }

    /**
     * Checks every field and shows an error under each invalid one.
     * All fields are checked (not just the first failure) so the user sees every problem at once.
     *
     * @return true if all fields are valid
     */
    private boolean validateForm() {
        boolean valid = true;

        String name = textOf(nameEdit);
        if (name.isEmpty()) {
            nameLayout.setError(getString(R.string.error_name_required));
            valid = false;
        } else if (name.length() < NAME_MIN_LENGTH || name.length() > NAME_MAX_LENGTH) {
            nameLayout.setError(getString(R.string.error_name_length));
            valid = false;
        } else {
            nameLayout.setError(null);
        }

        String date = textOf(dateEdit);
        if (date.isEmpty()) {
            dateLayout.setError(getString(R.string.error_date_required));
            valid = false;
        } else if (!DateValidator.isValidDate(date)) {
            dateLayout.setError(getString(R.string.error_date_format));
            valid = false;
        } else {
            dateLayout.setError(null);
        }

        valid &= requireText(locationEdit, locationLayout, R.string.error_location_required);
        valid &= requireText(organiserEdit, organiserLayout, R.string.error_organiser_required);

        // Type and status always have a value: the Spinner and RadioGroup
        // only offer fixed choices and each has a default selection.
        return valid;
    }

    /**
     * Returns the status text for the checked radio button.
     */
    private String selectedStatus() {
        int checkedId = statusGroup.getCheckedRadioButtonId();
        if (checkedId == R.id.radio_completed) {
            return getString(R.string.status_completed);
        } else if (checkedId == R.id.radio_cancelled) {
            return getString(R.string.status_cancelled);
        }
        return getString(R.string.status_upcoming);
    }

    /**
     * Returns the radio button id matching a saved status value.
     */
    private int radioIdForStatus(String status) {
        if (getString(R.string.status_completed).equals(status)) {
            return R.id.radio_completed;
        } else if (getString(R.string.status_cancelled).equals(status)) {
            return R.id.radio_cancelled;
        }
        return R.id.radio_upcoming;
    }

    /**
     * Shows the given error if the field is blank, otherwise clears it.
     *
     * @return true if the field has text
     */
    private boolean requireText(TextInputEditText edit, TextInputLayout layout, int errorRes) {
        if (textOf(edit).isEmpty()) {
            layout.setError(getString(errorRes));
            return false;
        }
        layout.setError(null);
        return true;
    }

    /**
     * Removes a field's error message as soon as the user starts typing in it.
     */
    private void clearErrorOnEdit(TextInputEditText edit, TextInputLayout layout) {
        edit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    /**
     * Returns the trimmed text of a field (never null).
     */
    private static String textOf(TextInputEditText edit) {
        return edit.getText() == null ? "" : edit.getText().toString().trim();
    }
}
