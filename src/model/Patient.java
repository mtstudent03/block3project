package model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Represents a JDM (Juvenile Dermatomyositis) patient.
 *
 * A Patient is the central class of this application.
 * It holds all the information about one patient, including:
 *   - Their unique ID and name (from Patient.csv)
 *   - A list of Visits over time (longitudinal health data)
 *   - A ProgressionStatus (assigned by ProgressionAnalyzer in Person 3)
 *
 * This is the top-level object that Person 2's DataLoader will build
 * and Person 3's CLI will display.
 */
public class Patient {

    // Unique identifier from the dataset (UUID format)
    private String patientId;

    // The patient's name (e.g. "Patient X")
    private String name;

    // All visits this patient has had, in any order
    private List<Visit> visits;

    // The current progression status — set by ProgressionAnalyzer later
    private ProgressionStatus progressionStatus;

    /**
     * Creates a new Patient with an ID and name.
     * Visits start empty, and status starts as UNKNOWN.
     *
     * @param patientId Unique patient ID (UUID string from dataset)
     * @param name      The patient's name
     */
    public Patient(String patientId, String name) {
        this.patientId = patientId;
        this.name = name;
        this.visits = new ArrayList<>();
        this.progressionStatus = ProgressionStatus.UNKNOWN;
    }

    // --- Getters ---

    /**
     * Returns the unique patient ID.
     * @return UUID string
     */
    public String getPatientId() {
        return patientId;
    }

    /**
     * Returns the patient's name.
     * @return patient name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns all visits for this patient (in the order they were added).
     * @return list of Visit objects
     */
    public List<Visit> getVisits() {
        return visits;
    }

    /**
     * Returns the patient's current disease progression status.
     * Will be UNKNOWN until ProgressionAnalyzer runs.
     *
     * @return ProgressionStatus enum value
     */
    public ProgressionStatus getProgressionStatus() {
        return progressionStatus;
    }

    // --- Setters ---

    /**
     * Sets the disease progression status.
     * This is called by ProgressionAnalyzer (Person 3), not here.
     *
     * @param status the new progression status
     */
    public void setProgressionStatus(ProgressionStatus status) {
        this.progressionStatus = status;
    }

    // --- Helper methods ---

    /**
     * Adds a visit to this patient's history.
     * @param visit the Visit to add
     */
    public void addVisit(Visit visit) {
        visits.add(visit);
    }

    /**
     * Returns the total number of visits for this patient.
     * @return number of visits
     */
    public int getVisitCount() {
        return visits.size();
    }

    /**
     * Returns all visits sorted from oldest to newest by date.
     * Useful for analyzing disease progression over time.
     *
     * @return new list of visits sorted by date (ascending)
     */
    public List<Visit> getVisitsSortedByDate() {
        List<Visit> sorted = new ArrayList<>(visits);
        sorted.sort(Comparator.comparing(Visit::getDate));
        return sorted;
    }

    /**
     * Returns the most recent visit (latest date), or null if there are no visits.
     *
     * @return the latest Visit, or null
     */
    public Visit getMostRecentVisit() {
        if (visits.isEmpty()) {
            return null;
        }
        return visits.stream()
                .max(Comparator.comparing(Visit::getDate))
                .orElse(null);
    }

    /**
     * Returns all visits that have a CMAS score recorded.
     * Useful for progression analysis that needs CMAS data.
     *
     * @return list of visits with a CMAS score (may be empty)
     */
    public List<Visit> getVisitsWithCmasScore() {
        List<Visit> result = new ArrayList<>();
        for (Visit visit : visits) {
            if (visit.hasCmasScore()) {
                result.add(visit);
            }
        }
        return result;
    }

    /**
     * Returns a human-readable summary of this patient.
     * Example:
     *   Patient: Patient X (ID: 55e2d179-...)
     *   Status: IMPROVING
     *   Total visits: 12
     *
     * @return formatted string
     */
    @Override
    public String toString() {
        return "Patient: " + name + " (ID: " + patientId + ")\n"
             + "  Status: " + progressionStatus + "\n"
             + "  Total visits: " + visits.size();
    }
}
