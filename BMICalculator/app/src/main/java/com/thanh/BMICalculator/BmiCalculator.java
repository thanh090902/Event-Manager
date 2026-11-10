package com.thanh.BMICalculator;

/**
 * Helper class for BMI calculation and unit conversion.
 * All values are converted to kg and cm before checking the range.
 */
public class BmiCalculator {

    // Reasonable ranges (in kg and cm)
    public static final double MIN_WEIGHT_KG = 20;
    public static final double MAX_WEIGHT_KG = 300;
    public static final double MIN_HEIGHT_CM = 50;
    public static final double MAX_HEIGHT_CM = 250;

    // Limits for the feet / inches fields
    public static final double MIN_FEET = 1;
    public static final double MAX_FEET = 8;
    public static final double MAX_INCHES = 11.9;

    private static final double KG_PER_LB = 0.45359237;
    private static final double CM_PER_INCH = 2.54;
    private static final int INCHES_PER_FOOT = 12;

    /**
     * Converts the text from an input field to a number.
     * Both "." and "," are accepted as decimal separator.
     * Returns null if the text is empty or not a valid number.
     */
    public static Double parseNumber(String text) {
        if (text == null) {
            return null;
        }
        String value = text.trim().replace(',', '.');
        if (value.isEmpty()) {
            return null;
        }
        try {
            double number = Double.parseDouble(value);
            if (Double.isNaN(number) || Double.isInfinite(number)) {
                return null;
            }
            return number;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ---- weight conversion ----

    public static double lbToKg(double lb) {
        return lb * KG_PER_LB;
    }

    public static double kgToLb(double kg) {
        return kg / KG_PER_LB;
    }

    // ---- height conversion ----

    public static double mToCm(double m) {
        return m * 100;
    }

    public static double cmToM(double cm) {
        return cm / 100;
    }

    public static double feetInchesToCm(double feet, double inches) {
        return (feet * INCHES_PER_FOOT + inches) * CM_PER_INCH;
    }

    /**
     * Converts cm to feet and inches.
     * Returns an array: [0] = feet (whole number), [1] = inches.
     */
    public static double[] cmToFeetInches(double cm) {
        double totalInches = cm / CM_PER_INCH;
        double feet = Math.floor(totalInches / INCHES_PER_FOOT);
        double inches = totalInches - feet * INCHES_PER_FOOT;
        // avoid results like 5 ft 12.0 in after rounding
        if (Math.round(inches * 10) / 10.0 >= INCHES_PER_FOOT) {
            feet = feet + 1;
            inches = 0;
        }
        return new double[]{feet, inches};
    }

    // ---- range checks ----

    public static boolean isWeightInRange(double kg) {
        return kg >= MIN_WEIGHT_KG && kg <= MAX_WEIGHT_KG;
    }

    public static boolean isHeightInRange(double cm) {
        return cm >= MIN_HEIGHT_CM && cm <= MAX_HEIGHT_CM;
    }

    public static boolean isFeetInRange(double feet) {
        return feet >= MIN_FEET && feet <= MAX_FEET;
    }

    public static boolean isInchesInRange(double inches) {
        return inches >= 0 && inches <= MAX_INCHES;
    }

    // ---- BMI ----

    /**
     * BMI = weight (kg) / height (m)^2
     * The result is rounded to 1 decimal place.
     */
    public static double calculateBmi(double weightKg, double heightCm) {
        double heightM = cmToM(heightCm);
        double bmi = weightKg / (heightM * heightM);
        return Math.round(bmi * 10) / 10.0;
    }
}
