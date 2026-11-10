package com.thanh.BMICalculator;

/**
 * BMI categories (WHO adult classification).
 * Each category has its own label, advice and colour from resources.
 */
public enum BmiCategory {

    UNDERWEIGHT(R.string.category_underweight, R.string.advice_underweight, R.color.bmi_underweight),
    NORMAL(R.string.category_normal, R.string.advice_normal, R.color.bmi_normal),
    OVERWEIGHT(R.string.category_overweight, R.string.advice_overweight, R.color.bmi_overweight),
    OBESE(R.string.category_obese, R.string.advice_obese, R.color.bmi_obese);

    public static final double NORMAL_MIN = 18.5;
    public static final double OVERWEIGHT_MIN = 25.0;
    public static final double OBESE_MIN = 30.0;

    private final int labelRes;
    private final int adviceRes;
    private final int colorRes;

    BmiCategory(int labelRes, int adviceRes, int colorRes) {
        this.labelRes = labelRes;
        this.adviceRes = adviceRes;
        this.colorRes = colorRes;
    }

    public int getLabelRes() {
        return labelRes;
    }

    public int getAdviceRes() {
        return adviceRes;
    }

    public int getColorRes() {
        return colorRes;
    }

    public static BmiCategory fromBmi(double bmi) {
        if (bmi < NORMAL_MIN) {
            return UNDERWEIGHT;
        } else if (bmi < OVERWEIGHT_MIN) {
            return NORMAL;
        } else if (bmi < OBESE_MIN) {
            return OVERWEIGHT;
        } else {
            return OBESE;
        }
    }
}
