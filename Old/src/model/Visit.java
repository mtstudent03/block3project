package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single medical visit (appointment) for a patient.
 *
 * A Visit is a date-based snapshot of the patient's health. It can contain:
 *   - One CMAS score (may be null if not measured that day)
 *   - A list of BiomarkerResults (lab tests done on or around that date)
 *
 * A Patient has many Visits over time (longitudinal data).
 */
public class Visit {

    // The date of this visit/appointment
    private LocalDate date;

    // The CMAS score recorded during this visit (can be null if not measured)
    private CMASScore cmasScore;

    // All lab/biomarker results linked to this visit
    private List<BiomarkerResult> biomarkerResults;

    /**
     * Creates a new Visit for a given date, with no scores or results yet.
     *
     * @param date The date of this visit
     */
    public Visit(LocalDate date) {
        this.date = date;
        this.cmasScore = null;
        this.biomarkerResults = new ArrayList<>();
    }

    /**
     * Creates a new Visit with a date and a CMAS score already set.
     *
     * @param date      The date of this visit
     * @param cmasScore The CMAS score recorded during this visit
     */
    public Visit(LocalDate date, CMASScore cmasScore) {
        this.date = date;
        this.cmasScore = cmasScore;
        this.biomarkerResults = new ArrayList<>();
    }

    // --- Getters ---

    /**
     * Returns the date of this visit.
     * @return visit date
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Returns the CMAS score for this visit.
     * May return null if no CMAS score was recorded on this date.
     *
     * @return CMASScore object, or null
     */
    public CMASScore getCmasScore() {
        return cmasScore;
    }

    /**
     * Returns all biomarker results for this visit.
     * @return list of BiomarkerResult objects (may be empty)
     */
    public List<BiomarkerResult> getBiomarkerResults() {
        return biomarkerResults;
    }

    // --- Setters ---

    /**
     * Sets the CMAS score for this visit.
     * @param cmasScore the CMAS score to set
     */
    public void setCmasScore(CMASScore cmasScore) {
        this.cmasScore = cmasScore;
    }

    // --- Helper methods ---

    /**
     * Adds a single biomarker result to this visit.
     * @param result the BiomarkerResult to add
     */
    public void addBiomarkerResult(BiomarkerResult result) {
        biomarkerResults.add(result);
    }

    /**
     * Returns true if this visit has a CMAS score recorded.
     * @return true if cmasScore is not null
     */
    public boolean hasCmasScore() {
        return cmasScore != null;
    }

    /**
     * Returns the number of biomarker results in this visit.
     * @return count of biomarker results
     */
    public int getBiomarkerCount() {
        return biomarkerResults.size();
    }

    /**
     * Returns a human-readable summary of this visit.
     * Example:
     *   Visit on 2021-07-06:
     *     CMAS: CMAS Score on 2021-07-06: 46 (CMAS Score > 10)
     *     Lab results: 3
     *
     * @return formatted string
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Visit on ").append(date).append(":\n");

        if (cmasScore != null) {
            sb.append("  CMAS: ").append(cmasScore).append("\n");
        } else {
            sb.append("  CMAS: (not recorded)\n");
        }

        sb.append("  Lab results: ").append(biomarkerResults.size()).append("\n");

        return sb.toString();
    }
}
