package com.thanh.eventmanageradmin.util;

import android.app.DatePickerDialog;
import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.Locale;

/**
 * Small helpers shared by the event form, the session form and the search dialog.
 */
public final class FormUtils {

    /** Called after text changes; used for live search. */
    public interface OnTextChanged {
        void onTextChanged(String text);
    }

    private FormUtils() {
    }

    /**
     * Returns the trimmed text of a field (never null).
     */
    public static String textOf(EditText edit) {
        return edit.getText() == null ? "" : edit.getText().toString().trim();
    }

    /**
     * Calls the listener with the trimmed text every time the field changes.
     */
    public static void onTextChanged(EditText edit, OnTextChanged listener) {
        edit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                listener.onTextChanged(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    /**
     * Removes a field's error message as soon as the user changes it.
     */
    public static void clearErrorOnEdit(TextInputEditText edit, TextInputLayout layout) {
        onTextChanged(edit, text -> layout.setError(null));
    }

    /**
     * Shows the given error if the field is blank, otherwise clears it.
     *
     * @return true if the field has text
     */
    public static boolean requireText(TextInputEditText edit, TextInputLayout layout,
                                      String error) {
        if (textOf(edit).isEmpty()) {
            layout.setError(error);
            return false;
        }
        layout.setError(null);
        return true;
    }

    /**
     * Opens a DatePickerDialog (starting at the field's date, or today) and writes the
     * chosen date into the field as DD/MM/YYYY.
     */
    public static void showDatePicker(Context context, EditText dateEdit) {
        Calendar calendar = Calendar.getInstance();
        String current = textOf(dateEdit);
        if (DateValidator.isValidDate(current)) {
            String[] parts = current.split("/");
            calendar.set(Integer.parseInt(parts[2]),
                    Integer.parseInt(parts[1]) - 1,
                    Integer.parseInt(parts[0]));
        }
        new DatePickerDialog(context,
                (view, year, month, dayOfMonth) ->
                        // month is 0-based in DatePicker, so add 1 for display
                        dateEdit.setText(String.format(Locale.UK, "%02d/%02d/%04d",
                                dayOfMonth, month + 1, year)),
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }
}
