package com.thanh.BMICalculator;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.DecimalFormat;
import java.util.Locale;

/**
 * The only screen of the app. The user enters weight and height,
 * chooses the units and gets the BMI with a colour coded category.
 */
public class MainActivity extends AppCompatActivity {

    // Inputs
    private MaterialButtonToggleGroup toggleWeightUnit;
    private MaterialButtonToggleGroup toggleHeightUnit;
    private TextInputLayout tilWeight, tilHeight, tilFeet, tilInches;
    private TextInputEditText etWeight, etHeight, etFeet, etInches;
    private LinearLayout layoutFeetInches;
    private Button btnCalculate, btnReset;

    // Result
    private MaterialCardView cardResult;
    private TextView tvBmiValue, tvCategory, tvAdvice, tvMarker;
    private View layoutMarker;
    private NestedScrollView scrollView;

    // The colour scale on the result card goes from BMI 15 to 40
    private static final double SCALE_MIN = 15;
    private static final double SCALE_MAX = 40;

    // Keys for saving the state when the screen is rotated
    private static final String KEY_WEIGHT_UNIT = "weight_unit";
    private static final String KEY_HEIGHT_UNIT = "height_unit";
    private static final String KEY_BMI = "bmi";

    // Selected units (id of the checked toggle button)
    private int weightUnit = R.id.btnKg;
    private int heightUnit = R.id.btnCm;

    // BMI shown on the result card, null if there is no result
    private Double currentBmi = null;

    // true while Android puts back the old text after rotation
    private boolean isRestoring = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        findViews();
        setupWindowInsets();

        if (savedInstanceState != null) {
            weightUnit = savedInstanceState.getInt(KEY_WEIGHT_UNIT, R.id.btnKg);
            heightUnit = savedInstanceState.getInt(KEY_HEIGHT_UNIT, R.id.btnCm);
            updateWeightUnitViews();
            updateHeightUnitViews();
        }

        setupUnitToggles();
        setupInputListeners();

        btnCalculate.setOnClickListener(v -> calculate());
        btnReset.setOnClickListener(v -> resetForm());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_WEIGHT_UNIT, weightUnit);
        outState.putInt(KEY_HEIGHT_UNIT, heightUnit);
        if (currentBmi != null) {
            outState.putDouble(KEY_BMI, currentBmi);
        }
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        // the text watchers should not clear the errors while the text is put back
        isRestoring = true;
        super.onRestoreInstanceState(savedInstanceState);
        isRestoring = false;

        if (savedInstanceState.containsKey(KEY_BMI)) {
            showResult(savedInstanceState.getDouble(KEY_BMI));
        }
    }

    private void findViews() {
        toggleWeightUnit = findViewById(R.id.toggleWeightUnit);
        toggleHeightUnit = findViewById(R.id.toggleHeightUnit);

        tilWeight = findViewById(R.id.tilWeight);
        tilHeight = findViewById(R.id.tilHeight);
        tilFeet = findViewById(R.id.tilFeet);
        tilInches = findViewById(R.id.tilInches);

        etWeight = findViewById(R.id.etWeight);
        etHeight = findViewById(R.id.etHeight);
        etFeet = findViewById(R.id.etFeet);
        etInches = findViewById(R.id.etInches);

        layoutFeetInches = findViewById(R.id.layoutFeetInches);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnReset = findViewById(R.id.btnReset);

        cardResult = findViewById(R.id.cardResult);
        tvBmiValue = findViewById(R.id.tvBmiValue);
        tvCategory = findViewById(R.id.tvCategory);
        tvAdvice = findViewById(R.id.tvAdvice);
        tvMarker = findViewById(R.id.tvMarker);
        layoutMarker = findViewById(R.id.layoutMarker);
        scrollView = findViewById(R.id.scrollView);
    }

    /**
     * The app is drawn edge-to-edge, so add padding for the status bar,
     * navigation bar and keyboard to keep the content visible.
     */
    private void setupWindowInsets() {
        View root = findViewById(R.id.main);

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            scrollView.setPadding(0, 0, 0, Math.max(bars.bottom, ime.bottom));
            return WindowInsetsCompat.CONSUMED;
        });
    }

    private void setupUnitToggles() {
        toggleWeightUnit.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                onWeightUnitChanged(checkedId);
            }
        });
        toggleHeightUnit.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                onHeightUnitChanged(checkedId);
            }
        });
    }

    /**
     * Clears the error of a field as soon as the user edits it.
     * The old result is hidden because it does not match the new input.
     */
    private void setupInputListeners() {
        addClearErrorWatcher(etWeight, tilWeight);
        addClearErrorWatcher(etHeight, tilHeight);
        addClearErrorWatcher(etFeet, tilFeet);
        addClearErrorWatcher(etInches, tilInches);

        // pressing "Done" on the keyboard does the same as the Calculate button
        TextView.OnEditorActionListener doneListener = (v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                calculate();
                return true;
            }
            return false;
        };
        etHeight.setOnEditorActionListener(doneListener);
        etInches.setOnEditorActionListener(doneListener);
    }

    private void addClearErrorWatcher(TextInputEditText editText, TextInputLayout layout) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isRestoring) {
                    return;
                }
                layout.setError(null);
                hideResult();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    /**
     * Converts the weight already typed in to the new unit,
     * so the user does not need to type it again.
     */
    private void onWeightUnitChanged(int newUnit) {
        if (newUnit == weightUnit) {
            return;
        }

        Double weightKg = readWeightKg();
        weightUnit = newUnit;
        updateWeightUnitViews();
        tilWeight.setError(null);

        if (weightKg != null) {
            double value = weightUnit == R.id.btnKg ? weightKg : BmiCalculator.kgToLb(weightKg);
            etWeight.setText(formatForInput(value, 1));
        }
    }

    private void onHeightUnitChanged(int newUnit) {
        if (newUnit == heightUnit) {
            return;
        }

        Double heightCm = readHeightCm();
        heightUnit = newUnit;
        updateHeightUnitViews();
        tilHeight.setError(null);
        tilFeet.setError(null);
        tilInches.setError(null);

        if (heightCm == null) {
            return;
        }
        if (heightUnit == R.id.btnCm) {
            etHeight.setText(formatForInput(heightCm, 1));
        } else if (heightUnit == R.id.btnM) {
            etHeight.setText(formatForInput(BmiCalculator.cmToM(heightCm), 3));
        } else {
            double[] feetInches = BmiCalculator.cmToFeetInches(heightCm);
            etFeet.setText(formatForInput(feetInches[0], 0));
            etInches.setText(formatForInput(feetInches[1], 1));
        }
    }

    /**
     * Called when the Calculate button is pressed.
     */
    private void calculate() {
        boolean weightOk = validateWeight();
        boolean heightOk = validateHeight();
        if (!weightOk || !heightOk) {
            focusFirstError();
            return;
        }

        hideKeyboard();
        double bmi = BmiCalculator.calculateBmi(readWeightKg(), readHeightCm());
        showResult(bmi);
    }

    /**
     * Shows the BMI, the category and the advice in the colour of the category.
     */
    private void showResult(double bmi) {
        BmiCategory category = BmiCategory.fromBmi(bmi);
        int color = ContextCompat.getColor(this, category.getColorRes());

        tvBmiValue.setText(String.format(Locale.getDefault(), "%.1f", bmi));
        tvBmiValue.setTextColor(color);
        tvCategory.setText(category.getLabelRes());
        tvCategory.setTextColor(color);
        tvAdvice.setText(category.getAdviceRes());
        tvMarker.setTextColor(color);

        cardResult.setVisibility(View.VISIBLE);
        currentBmi = bmi;

        // wait until the card is laid out, then move the arrow and scroll down to the card
        cardResult.post(() -> {
            moveMarker(bmi);
            scrollView.smoothScrollTo(0, cardResult.getTop());
        });
    }

    private void hideResult() {
        cardResult.setVisibility(View.GONE);
        currentBmi = null;
    }

    /**
     * Moves the arrow above the colour scale to the position of the BMI.
     */
    private void moveMarker(double bmi) {
        double value = Math.max(SCALE_MIN, Math.min(SCALE_MAX, bmi));
        double percent = (value - SCALE_MIN) / (SCALE_MAX - SCALE_MIN);

        float x = (float) (percent * layoutMarker.getWidth()) - tvMarker.getWidth() / 2f;
        // keep the arrow inside the card
        x = Math.max(0, Math.min(x, layoutMarker.getWidth() - tvMarker.getWidth()));
        tvMarker.setTranslationX(x);
    }

    /**
     * Clears all fields, errors and the result. The selected units stay the same.
     */
    private void resetForm() {
        etWeight.setText("");
        etHeight.setText("");
        etFeet.setText("");
        etInches.setText("");

        tilWeight.setError(null);
        tilHeight.setError(null);
        tilFeet.setError(null);
        tilInches.setError(null);

        hideResult();
        scrollView.smoothScrollTo(0, 0);
        etWeight.requestFocus();
    }

    /**
     * Checks the weight field. Shows an error on the field if the input is wrong.
     * Returns true if the weight is valid.
     */
    private boolean validateWeight() {
        Double value = checkNumber(etWeight, tilWeight);
        if (value == null) {
            return false;
        }

        double kg = weightUnit == R.id.btnLb ? BmiCalculator.lbToKg(value) : value;
        if (!BmiCalculator.isWeightInRange(kg)) {
            // show the range in the unit the user selected
            double min = BmiCalculator.MIN_WEIGHT_KG;
            double max = BmiCalculator.MAX_WEIGHT_KG;
            String unit = getString(R.string.unit_kg);
            if (weightUnit == R.id.btnLb) {
                min = BmiCalculator.kgToLb(min);
                max = BmiCalculator.kgToLb(max);
                unit = getString(R.string.unit_lb);
            }
            tilWeight.setError(getString(R.string.error_weight_range, formatNumber(min), formatNumber(max), unit));
            return false;
        }
        return true;
    }

    /**
     * Checks the height field(s) of the selected unit.
     * Returns true if the height is valid.
     */
    private boolean validateHeight() {
        if (heightUnit == R.id.btnFtIn) {
            return validateFeetInches();
        }

        Double value = checkNumber(etHeight, tilHeight);
        if (value == null) {
            return false;
        }

        double cm = heightUnit == R.id.btnM ? BmiCalculator.mToCm(value) : value;
        if (!BmiCalculator.isHeightInRange(cm)) {
            double min = BmiCalculator.MIN_HEIGHT_CM;
            double max = BmiCalculator.MAX_HEIGHT_CM;
            String unit = getString(R.string.unit_cm);
            if (heightUnit == R.id.btnM) {
                min = BmiCalculator.cmToM(min);
                max = BmiCalculator.cmToM(max);
                unit = getString(R.string.unit_m);
            }
            tilHeight.setError(getString(R.string.error_height_range, formatNumber(min), formatNumber(max), unit));
            return false;
        }
        return true;
    }

    private boolean validateFeetInches() {
        Double feet = checkNumber(etFeet, tilFeet);
        if (feet == null) {
            return false;
        }
        if (!BmiCalculator.isFeetInRange(feet)) {
            tilFeet.setError(getString(R.string.error_feet_range,
                    formatNumber(BmiCalculator.MIN_FEET), formatNumber(BmiCalculator.MAX_FEET)));
            return false;
        }

        // inches is optional, but if it is filled in it must be valid
        double inches = 0;
        if (!getText(etInches).trim().isEmpty()) {
            Double value = BmiCalculator.parseNumber(getText(etInches));
            if (value == null) {
                tilInches.setError(getString(R.string.error_invalid_number));
                return false;
            }
            if (!BmiCalculator.isInchesInRange(value)) {
                tilInches.setError(getString(R.string.error_inches_range,
                        formatNumber(BmiCalculator.MAX_INCHES)));
                return false;
            }
            inches = value;
        }

        // e.g. 1 ft 0 in is still too short, so check the total height too
        double cm = BmiCalculator.feetInchesToCm(feet, inches);
        if (!BmiCalculator.isHeightInRange(cm)) {
            tilFeet.setError(getString(R.string.error_height_total,
                    formatFeetInches(BmiCalculator.MIN_HEIGHT_CM),
                    formatFeetInches(BmiCalculator.MAX_HEIGHT_CM)));
            return false;
        }
        return true;
    }

    /**
     * Checks that the field is not empty and contains a number.
     * Returns the number, or null after showing an error on the field.
     */
    private Double checkNumber(TextInputEditText editText, TextInputLayout layout) {
        String text = getText(editText);
        if (text.trim().isEmpty()) {
            layout.setError(getString(R.string.error_required));
            return null;
        }
        Double value = BmiCalculator.parseNumber(text);
        if (value == null) {
            layout.setError(getString(R.string.error_invalid_number));
            return null;
        }
        return value;
    }

    /**
     * Moves the cursor to the first field that has an error (top to bottom).
     */
    private void focusFirstError() {
        if (tilWeight.getError() != null) {
            etWeight.requestFocus();
        } else if (tilHeight.getError() != null) {
            etHeight.requestFocus();
        } else if (tilFeet.getError() != null) {
            etFeet.requestFocus();
        } else if (tilInches.getError() != null) {
            etInches.requestFocus();
        }
    }

    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            view.clearFocus();
        }
    }

    /**
     * Shows the suffix (kg or lb) of the selected weight unit.
     */
    private void updateWeightUnitViews() {
        if (weightUnit == R.id.btnLb) {
            tilWeight.setSuffixText(getString(R.string.unit_lb));
        } else {
            tilWeight.setSuffixText(getString(R.string.unit_kg));
        }
    }

    /**
     * Shows the right height field(s) for the selected unit.
     * ft-in uses two fields, cm and m use one field.
     */
    private void updateHeightUnitViews() {
        boolean isFeetInches = heightUnit == R.id.btnFtIn;
        tilHeight.setVisibility(isFeetInches ? View.GONE : View.VISIBLE);
        layoutFeetInches.setVisibility(isFeetInches ? View.VISIBLE : View.GONE);

        if (heightUnit == R.id.btnM) {
            tilHeight.setSuffixText(getString(R.string.unit_m));
        } else {
            tilHeight.setSuffixText(getString(R.string.unit_cm));
        }
    }

    /**
     * Reads the weight field and converts it to kg.
     * Returns null if the field is empty or not a number.
     */
    private Double readWeightKg() {
        Double value = BmiCalculator.parseNumber(getText(etWeight));
        if (value == null) {
            return null;
        }
        if (weightUnit == R.id.btnLb) {
            return BmiCalculator.lbToKg(value);
        }
        return value;
    }

    /**
     * Reads the height field(s) of the current unit and converts it to cm.
     * Returns null if the input is empty or not a number.
     */
    private Double readHeightCm() {
        if (heightUnit == R.id.btnFtIn) {
            Double feet = BmiCalculator.parseNumber(getText(etFeet));
            Double inches = BmiCalculator.parseNumber(getText(etInches));
            if (feet == null) {
                return null;
            }
            if (inches == null) {
                inches = 0.0; // inches can be left empty, e.g. 6 ft
            }
            return BmiCalculator.feetInchesToCm(feet, inches);
        }

        Double value = BmiCalculator.parseNumber(getText(etHeight));
        if (value == null) {
            return null;
        }
        if (heightUnit == R.id.btnM) {
            return BmiCalculator.mToCm(value);
        }
        return value;
    }

    private String getText(TextInputEditText editText) {
        if (editText.getText() == null) {
            return "";
        }
        return editText.getText().toString();
    }

    /**
     * Formats a number to put back into an input field, e.g. 70.0 -> "70".
     * Locale.US is used so the decimal separator is always a dot.
     */
    private String formatForInput(double value, int decimals) {
        String text = String.format(Locale.US, "%." + decimals + "f", value);
        if (text.contains(".")) {
            text = text.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        return text;
    }

    /**
     * Formats a number for messages, e.g. 20.0 -> "20", 44.09 -> "44.1".
     */
    private String formatNumber(double value) {
        return new DecimalFormat("#.#").format(value);
    }

    private String formatFeetInches(double cm) {
        double[] feetInches = BmiCalculator.cmToFeetInches(cm);
        return getString(R.string.format_feet_inches,
                formatNumber(feetInches[0]), formatNumber(feetInches[1]));
    }
}
