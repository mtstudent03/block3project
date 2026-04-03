package model;

/**
 * Represents the disease progression status of a JDM patient.
 *
 * This enum is assigned to a patient by the ProgressionAnalyzer (Person 3)
 * based on their CMAS scores and biomarker trends over time.
 *
 * Values:
 *   IMPROVING  - Patient's condition is getting better
 *   STABLE     - Patient's condition is not changing significantly
 *   WORSENING  - Patient's condition is getting worse
 *   UNKNOWN    - Not enough data to determine a status yet
 */
public enum ProgressionStatus {
    IMPROVING,
    STABLE,
    WORSENING,
    UNKNOWN
}
