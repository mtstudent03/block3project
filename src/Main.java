import model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Simple demo to show that all model classes work correctly.
 *
 * This is NOT the final application — it is just a test/demo
 * so Person 2 (DataLoader) and Person 3 (CLI) can see how to use these classes.
 *
 * Run this class to verify everything compiles and prints correctly.
 */
public class Main {

    public static void main(String[] args) {

        // --- Step 1: Create a Patient ---
        Patient patient = new Patient(
            "55e2d179-d738-47d1-b88c-606833ce4d31",
            "Patient X"
        );

        // --- Step 2: Create some Visits ---

        // Visit 1: early visit with a low CMAS score (patient was worse)
        LocalDate date1 = LocalDate.of(2017, 5, 29);
        CMASScore score1 = new CMASScore(date1, 8, "CMAS Score > 10");
        Visit visit1 = new Visit(date1, score1);

        // Add some biomarker results to Visit 1
        visit1.addBiomarkerResult(new BiomarkerResult(
            "CXCL10",
            "450.2",
            "pg/ml",
            "cytokines",
            LocalDateTime.of(2017, 5, 29, 9, 0)
        ));
        visit1.addBiomarkerResult(new BiomarkerResult(
            "Galectin-9",
            "1200.0",
            "pg/ml",
            "cytokines",
            LocalDateTime.of(2017, 5, 29, 9, 0)
        ));

        // Visit 2: later visit, CMAS score improved
        LocalDate date2 = LocalDate.of(2021, 7, 6);
        CMASScore score2 = new CMASScore(date2, 46, "CMAS Score > 10");
        Visit visit2 = new Visit(date2, score2);

        visit2.addBiomarkerResult(new BiomarkerResult(
            "CXCL10",
            "142.5",
            "pg/ml",
            "cytokines",
            LocalDateTime.of(2021, 7, 6, 10, 30)
        ));

        // Visit 3: most recent visit, no CMAS this time
        LocalDate date3 = LocalDate.of(2023, 10, 7);
        Visit visit3 = new Visit(date3);  // no CMAS score on this date

        visit3.addBiomarkerResult(new BiomarkerResult(
            "Sodium",
            "141",
            "mmol/L",
            "Blood Chemistry",
            LocalDateTime.of(2023, 10, 7, 13, 20)
        ));

        // --- Step 3: Add visits to the patient ---
        patient.addVisit(visit1);
        patient.addVisit(visit2);
        patient.addVisit(visit3);

        // --- Step 4: Simulate what ProgressionAnalyzer (Person 3) will do ---
        // (In the real app, Person 3 calculates this automatically)
        patient.setProgressionStatus(ProgressionStatus.IMPROVING);

        // --- Step 5: Print everything ---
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
        System.out.println("Most recent visit: " + patient.getMostRecentVisit().getDate());
        System.out.println("Progression status: " + patient.getProgressionStatus());
    }
}
