package model;

import java.time.LocalDateTime;

/**
 * Represents a single biomarker measurement taken from a lab test.
 *
 * In the JDM dataset, biomarkers are lab results such as:
 *   - CXCL10  (a cytokine, measured in pg/ml)
 *   - Galectin-9 (a cytokine, measured in pg/ml)
 *   - Sodium, Calcium, and many other blood values
 *
 * Each BiomarkerResult belongs to a specific Visit (via the Visit class).
 */
public class BiomarkerResult {

    // The English name of the biomarker, e.g. "CXCL10" or "Sodium"
    private String name;

    // The measured value as a String because some values are not numbers (e.g. "Positive")
    private String value;

    // The unit of measurement, e.g. "pg/ml", "mmol/L" (can be empty)
    private String unit;

    // The group this lab result belongs to, e.g. "cytokines", "Blood Chemistry"
    private String group;

    // The exact date and time this measurement was taken
    private LocalDateTime dateTime;

    /**
     * Creates a new BiomarkerResult.
     *
     * @param name     The English name of the biomarker (e.g. "CXCL10")
     * @param value    The measured value as a String (e.g. "142" or "Positive")
     * @param unit     The unit of the measurement (e.g. "pg/ml"), can be empty
     * @param group    The lab group this result belongs to (e.g. "cytokines")
     * @param dateTime The date and time the measurement was taken
     */
    public BiomarkerResult(String name, String value, String unit, String group, LocalDateTime dateTime) {
        this.name = name;
        this.value = value;
        this.unit = unit;
        this.group = group;
        this.dateTime = dateTime;
    }

    // --- Getters ---

    /**
     * Returns the name of the biomarker.
     * @return biomarker name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the measured value as a String.
     * @return measurement value
     */
    public String getValue() {
        return value;
    }

    /**
     * Tries to return the value as a number (double).
     * Returns -1.0 if the value is not a valid number.
     *
     * @return numeric value, or -1.0 if not numeric
     */
    public double getNumericValue() {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return -1.0;
        }
    }

    /**
     * Returns the unit of this measurement (e.g. "pg/ml").
     * @return unit string, may be empty
     */
    public String getUnit() {
        return unit;
    }

    /**
     * Returns the lab group this result belongs to (e.g. "cytokines").
     * @return group name
     */
    public String getGroup() {
        return group;
    }

    /**
     * Returns the date and time this measurement was taken.
     * @return LocalDateTime of the measurement
     */
    public LocalDateTime getDateTime() {
        return dateTime;
    }

    /**
     * Returns a human-readable summary of this biomarker result.
     * Example: "[cytokines] CXCL10: 142.5 pg/ml (2021-07-06T10:00)"
     *
     * @return formatted string
     */
    @Override
    public String toString() {
        String unitDisplay = (unit == null || unit.isEmpty()) ? "" : " " + unit;
        return "[" + group + "] " + name + ": " + value + unitDisplay + " (" + dateTime + ")";
    }
}
