package com.thanh.BMICalculator;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class BmiCalculatorTest {

    private static final double DELTA = 0.01;

    @Test
    public void parseNumber_validInput() {
        assertEquals(70.5, BmiCalculator.parseNumber("70.5"), DELTA);
        assertEquals(70.5, BmiCalculator.parseNumber("70,5"), DELTA);
        assertEquals(170, BmiCalculator.parseNumber(" 170 "), DELTA);
    }

    @Test
    public void parseNumber_invalidInput() {
        assertNull(BmiCalculator.parseNumber(""));
        assertNull(BmiCalculator.parseNumber("   "));
        assertNull(BmiCalculator.parseNumber("abc"));
        assertNull(BmiCalculator.parseNumber("1.2.3"));
        assertNull(BmiCalculator.parseNumber("."));
        assertNull(BmiCalculator.parseNumber(null));
    }

    @Test
    public void weightConversion() {
        assertEquals(45.36, BmiCalculator.lbToKg(100), DELTA);
        assertEquals(220.46, BmiCalculator.kgToLb(100), DELTA);
    }

    @Test
    public void heightConversion() {
        assertEquals(175, BmiCalculator.mToCm(1.75), DELTA);
        assertEquals(1.75, BmiCalculator.cmToM(175), DELTA);
        // 5 ft 10 in = 70 in = 177.8 cm
        assertEquals(177.8, BmiCalculator.feetInchesToCm(5, 10), DELTA);

        double[] ftIn = BmiCalculator.cmToFeetInches(177.8);
        assertEquals(5, ftIn[0], DELTA);
        assertEquals(10, ftIn[1], DELTA);
    }

    @Test
    public void cmToFeetInches_noTwelveInches() {
        // 182.8 cm is 71.97 in, should become 6 ft 0 in and not 5 ft 12 in
        double[] ftIn = BmiCalculator.cmToFeetInches(182.8);
        assertEquals(6, ftIn[0], DELTA);
        assertEquals(0, ftIn[1], DELTA);
    }

    @Test
    public void rangeChecks() {
        assertTrue(BmiCalculator.isWeightInRange(20));
        assertTrue(BmiCalculator.isWeightInRange(300));
        assertFalse(BmiCalculator.isWeightInRange(19.9));
        assertFalse(BmiCalculator.isWeightInRange(301));

        assertTrue(BmiCalculator.isHeightInRange(50));
        assertTrue(BmiCalculator.isHeightInRange(250));
        assertFalse(BmiCalculator.isHeightInRange(49));
        assertFalse(BmiCalculator.isHeightInRange(251));

        assertFalse(BmiCalculator.isFeetInRange(0));
        assertFalse(BmiCalculator.isInchesInRange(12));
        assertFalse(BmiCalculator.isInchesInRange(-1));
    }

    @Test
    public void calculateBmi() {
        // 70 kg, 175 cm -> 22.857 -> 22.9
        assertEquals(22.9, BmiCalculator.calculateBmi(70, 175), DELTA);
        assertEquals(31.2, BmiCalculator.calculateBmi(100, 179), DELTA);
    }

    @Test
    public void categoryFromBmi() {
        assertEquals(BmiCategory.UNDERWEIGHT, BmiCategory.fromBmi(18.4));
        assertEquals(BmiCategory.NORMAL, BmiCategory.fromBmi(18.5));
        assertEquals(BmiCategory.NORMAL, BmiCategory.fromBmi(24.9));
        assertEquals(BmiCategory.OVERWEIGHT, BmiCategory.fromBmi(25.0));
        assertEquals(BmiCategory.OVERWEIGHT, BmiCategory.fromBmi(29.9));
        assertEquals(BmiCategory.OBESE, BmiCategory.fromBmi(30.0));
    }
}
