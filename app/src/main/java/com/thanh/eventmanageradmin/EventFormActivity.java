package com.thanh.eventmanageradmin;

import android.os.Bundle;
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
import com.thanh.eventmanageradmin.util.DateValidator;
import com.thanh.eventmanageradmin.util.FormUtils;
import com.thanh.eventmanageradmin.util.InputValidator;
import com.thanh.eventmanageradmin.util.InsetsHelper;

import java.util.Arrays;
import java.util.List;

/**
 * Form for adding a new event or editing an existing one.
 * Started without extras it adds; started with {@link #EXTRA_EVENT_ID} it edits that event.
 * Every field is validated, duplicates are rejected, and the details are shown back to the
 * user for confirmation before the event is written to the SQLite database.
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
    private TextInputLayout emailLayout;
    private TextInputLayout phoneLayout;
    private TextInputEditText nameEdit;
    private TextInputEditText dateEdit;
    private TextInputEditText locationEdit;
    private TextInputEditText organiserEdit;
    private TextInputEditText descriptionEdit;
    private TextInputEditText emailEdit;
    private TextInputEditText phoneEdit;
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
        emailLayout = findViewById(R.id.layout_email);
        phoneLayout = findViewById(R.id.layout_phone);
        nameEdit = findViewById(R.id.edit_name);
        dateEdit = findViewById(R.id.edit_date);
        locationEdit = findViewById(R.id.edit_location);
        organiserEdit = findViewById(R.id.edit_organiser);
        descriptionEdit = findViewById(R.id.edit_description);
        emailEdit = findViewById(R.id.edit_email);
        phoneEdit = findViewById(R.id.edit_phone);
        typeSpinner = findViewById(R.id.spinner_type);
        statusGroup = findViewById(R.id.radio_group_status);
        MaterialButton saveButton = findViewById(R.id.button_save);

        // Both the field and its calendar icon open the date picker
        dateEdit.setOnClickListener(v -> FormUtils.showDatePicker(this, dateEdit));
        dateLayout.setEndIconOnClickListener(v -> FormUtils.showDatePicker(this, dateEdit));

        FormUtils.clearErrorOnEdit(nameEdit, nameLayout);
        FormUtils.clearErrorOnEdit(dateEdit, dateLayout);
        FormUtils.clearErrorOnEdit(locationEdit, locationLayout);
        FormUtils.clearErrorOnEdit(organiserEdit, organiserLayout);
        FormUtils.clearErrorOnEdit(emailEdit, emailLayout);
        FormUtils.clearErrorOnEdit(phoneEdit, phoneLayout);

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

        saveButton.setOnClickListener(v -> onSaveClicked());
    }

    /**
     * Handles the Up arrow by closing this screen.
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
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
        descriptionEdit.setText(event.getDescription());
        emailEdit.setText(event.getEmail());
        phoneEdit.setText(event.getPhone());

        List<String> types = Arrays.asList(getResources().getStringArray(R.array.event_types));
        int typeIndex = types.indexOf(event.getType());
        typeSpinner.setSelection(Math.max(typeIndex, 0));

        statusGroup.check(radioIdForStatus(event.getStatus()));
    }

    /**
     * Validates the form and, if it is valid, shows the details for confirmation.
     */
    private void onSaveClicked() {
        if (!validateForm()) {
            Toast.makeText(this, R.string.msg_fix_errors, Toast.LENGTH_SHORT).show();
            return;
        }
        Event event = buildEvent();
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_confirm_title)
                .setMessage(buildSummary(event))
                .setNegativeButton(R.string.btn_back_to_edit, null)
                .setPositiveButton(R.string.btn_confirm, (dialog, which) -> saveEvent(event))
                .show();
    }

    private Event buildEvent() {
        return new Event(
                currentId(),
                FormUtils.textOf(nameEdit),
                FormUtils.textOf(dateEdit),
                FormUtils.textOf(locationEdit),
                FormUtils.textOf(organiserEdit),
                typeSpinner.getSelectedItem().toString(),
                selectedStatus(),
                FormUtils.textOf(descriptionEdit),
                FormUtils.textOf(emailEdit),
                FormUtils.textOf(phoneEdit));
    }

    private long currentId() {
        return existingEvent == null ? Event.NO_ID : existingEvent.getId();
    }

    private String buildSummary(Event event) {
        return line(R.string.label_name, event.getName())
                + line(R.string.label_date, event.getDate())
                + line(R.string.label_location, event.getLocation())
                + line(R.string.label_organiser, event.getOrganiser())
                + line(R.string.label_type_short, event.getType())
                + line(R.string.label_status_short, event.getStatus())
                + line(R.string.label_description, event.getDescription())
                + line(R.string.label_email, event.getEmail())
                + line(R.string.label_phone, event.getPhone());
    }

    private String line(int labelRes, String value) {
        String shown = value.isEmpty() ? getString(R.string.not_provided) : value;
        return getString(R.string.detail_line, getString(labelRes), shown) + "\n";
    }

    /**
     * Inserts the new event or updates the existing one, then closes the screen.
     */
    private void saveEvent(Event event) {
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
     * Checks every field and shows an error under each invalid one.
     * All fields are checked (not just the first failure) so the user sees every problem at once.
     *
     * @return true if all fields are valid
     */
    private boolean validateForm() {
        boolean valid = true;

        String name = FormUtils.textOf(nameEdit);
        if (name.isEmpty()) {
            nameLayout.setError(getString(R.string.error_name_required));
            valid = false;
        } else if (name.length() < NAME_MIN_LENGTH || name.length() > NAME_MAX_LENGTH) {
            nameLayout.setError(getString(R.string.error_name_length));
            valid = false;
        } else {
            nameLayout.setError(null);
        }

        String date = FormUtils.textOf(dateEdit);
        if (date.isEmpty()) {
            dateLayout.setError(getString(R.string.error_date_required));
            valid = false;
        } else if (!DateValidator.isValidDate(date)) {
            dateLayout.setError(getString(R.string.error_date_format));
            valid = false;
        } else {
            dateLayout.setError(null);
        }

        valid &= FormUtils.requireText(locationEdit, locationLayout,
                getString(R.string.error_location_required));
        valid &= FormUtils.requireText(organiserEdit, organiserLayout,
                getString(R.string.error_organiser_required));

        // Optional fields are only checked when something was entered
        String email = FormUtils.textOf(emailEdit);
        if (!email.isEmpty() && !InputValidator.isValidEmail(email)) {
            emailLayout.setError(getString(R.string.error_email_format));
            valid = false;
        } else {
            emailLayout.setError(null);
        }

        String phone = FormUtils.textOf(phoneEdit);
        if (!phone.isEmpty() && !InputValidator.isValidPhone(phone)) {
            phoneLayout.setError(getString(R.string.error_phone_format));
            valid = false;
        } else {
            phoneLayout.setError(null);
        }

        if (valid && dbHelper.eventExists(name, date, currentId())) {
            nameLayout.setError(getString(R.string.error_event_duplicate));
            valid = false;
        }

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
}
