import data.DataLoader;
import model.*;

import java.sql.SQLException;

/**
 * Demo entry point that loads patient data from projectDatabase.db and prints it.
 */
public class Main {

    public static void main(String[] args) {
        String dbPath = args.length > 0 ? args[0] : "projectDatabase.db";
        String patientId = args.length > 1 ? args[1] : null;

        Patient patient;
        try {
            DataLoader dataLoader = new DataLoader(dbPath);
            patient = patientId == null
                ? dataLoader.loadFirstPatient()
                : dataLoader.loadPatientById(patientId);
        } catch (SQLException e) {
            System.err.println("Failed to load patient from database: " + e.getMessage());
            return;
        }

        if (patient == null) {
            System.out.println("No patient found in database.");
            return;
        }

        System.out.println("=== EPD - Electronic Patient Dossier ===\n");
        System.out.println(patient);
        System.out.println();

        System.out.println("--- Visit History (sorted by date) ---");
        for (Visit visit : patient.getVisitsSortedByDate()) {
            System.out.println(visit);

            // Print each biomarker result in this visit
            for (BiomarkerResult result : visit.getBiomarkerResults()) {
                System.out.println("    " + result);
            }
        }

        System.out.println("\n--- Summary ---");
        System.out.println("Total visits: " + patient.getVisitCount());
        System.out.println("Visits with CMAS score: " + patient.getVisitsWithCmasScore().size());
        Visit mostRecentVisit = patient.getMostRecentVisit();
        System.out.println("Most recent visit: " + (mostRecentVisit == null ? "N/A" : mostRecentVisit.getDate()));
        System.out.println("Progression status: " + patient.getProgressionStatus());
    }
}
