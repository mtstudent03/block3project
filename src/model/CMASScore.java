package model;

import java.time.LocalDate;

/**
 * Represents a single CMAS (Childhood Myositis Assessment Scale) score
 * recorded on a specific date for a patient.
 *
 * The CMAS score measures muscle strength and physical function in children
 * with Juvenile Dermatomyositis (JDM).
 *
 * Score ranges:
 *   0  - 3  : Severe impairment
 *   4  - 9  : Significant impairment (uses a different sub-scale)
 *   10 - 52 : Mild to no impairment (higher is better)
 */
public class CMASScore {

    // The date this CMAS score was recorded
    private LocalDate date;

    // The actual score value (0 to 52)
    private int score;

    // The score range category, e.g. "CMAS Score > 10" or "CMAS Score 4-9"
    private String scoreCategory;

    /**
     * Creates a new CMASScore with a date, numeric score, and category label.
     *
     * @param date          The date the score was recorded
     * @param score         The numeric CMAS score (0–52)
     * @param scoreCategory The category label from the dataset (e.g. "CMAS Score > 10")
     */
    public CMASScore(LocalDate date, int score, String scoreCategory) {
        this.date = date;
        this.score = score;
        this.scoreCategory = scoreCategory;
    }

    // --- Getters ---

    /**
     * Returns the date this score was recorded.
     * @return the score date
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Returns the numeric CMAS score.
     * @return score value between 0 and 52
     */
    public int getScore() {
        return score;
    }

    /**
     * Returns the score category label.
     * @return score category string
     */
    public String getScoreCategory() {
        return scoreCategory;
    }

    /**
     * Returns a human-readable summary of this CMAS score.
     * Example: "CMAS Score on 2021-07-06: 46 (CMAS Score > 10)"
     *
     * @return formatted string
     */
    @Override
    public String toString() {
        return "CMAS Score on " + date + ": " + score + " (" + scoreCategory + ")";
    }
}
