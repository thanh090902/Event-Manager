package com.thanh.eventmanageradmin;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.thanh.eventmanageradmin.model.Event;

import java.util.Calendar;
import java.util.Locale;

/**
 * Form for creating a new event. Validates every field before saving
 * the event into {@link EventRepository} and returning to the list.
 */
public class AddEventActivity extends AppCompatActivity {

    private static final int NAME_MIN_LENGTH = 2;
    private static final int NAME_MAX_LENGTH = 50;

    private TextInputLayout nameLayout;
    private TextInputLayout dateLayout;
    private TextInputLayout locationLayout;
    private TextInputLayout organiserLayout;
    private TextInputEditText nameEdit;
    private TextInputEditText dateEdit;
    private TextInputEditText locationEdit;
    private TextInputEditText organiserEdit;
    private Spinner typeSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);
        setTitle(R.string.title_add_event);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        InsetsHelper.applySystemBarInsets(findViewById(R.id.add_root));

        nameLayout = findViewById(R.id.layout_name);
        dateLayout = findViewById(R.id.layout_date);
        locationLayout = findViewById(R.id.layout_location);
        organiserLayout = findViewById(R.id.layout_organiser);
        nameEdit = findViewById(R.id.edit_name);
        dateEdit = findViewById(R.id.edit_date);
        locationEdit = findViewById(R.id.edit_location);
        organiserEdit = findViewById(R.id.edit_organiser);
        typeSpinner = findViewById(R.id.spinner_type);

        // Both the field and its calendar icon open the date picker
        dateEdit.setOnClickListener(v -> showDatePicker());
        dateLayout.setEndIconOnClickListener(v -> showDatePicker());

        clearErrorOnEdit(nameEdit, nameLayout);
        clearErrorOnEdit(locationEdit, locationLayout);
        clearErrorOnEdit(organiserEdit, organiserLayout);

        findViewById(R.id.button_save).setOnClickListener(v -> saveEvent());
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
     * Validates the form; if everything is valid, stores the event and closes the screen.
     */
    private void saveEvent() {
        if (!validateForm()) {
            Toast.makeText(this, R.string.msg_fix_errors, Toast.LENGTH_SHORT).show();
            return;
        }

        Event event = new Event(
                textOf(nameEdit),
                textOf(dateEdit),
                textOf(locationEdit),
                textOf(organiserEdit),
                typeSpinner.getSelectedItem().toString());
        EventRepository.getInstance().addEvent(event);

        Toast.makeText(this, getString(R.string.msg_event_added, event.getName()),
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

        // The type always has a value because the Spinner only offers the fixed list.
        return valid;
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

    /**
     * Handles the Up arrow in the action bar by closing this screen.
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
