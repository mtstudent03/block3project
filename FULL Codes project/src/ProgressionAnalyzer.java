import java.util.List;

public class ProgressionAnalyzer {

    /**
     * Medical Logic: 
     * - CMAS Up + Biomarkers Down = IMPROVING
     * - CMAS Down or Biomarkers Up = WORSENING
     * - Otherwise = STABLE
     */
    public void analyzeAndSetStatus(Patient patient) {
        List<Visit> visits = patient.getVisits();

        // Need at least two visits to determine a trend
        if (visits.size() < 2) {
            patient.setStatus(ProgressionStatus.STABLE);
            return;
        }

        // Get the two most recent visits
        Visit current = visits.get(visits.size() - 1);
        Visit previous = visits.get(visits.size() - 2);

        // CMAS Logic: Safely extract the score
        int currentCMAS = 0;
        if (current.hasCmasScore()) {
            currentCMAS = current.getCmasScore().getScore(); 
        }

        int previousCMAS = 0;
        if (previous.hasCmasScore()) {
            previousCMAS = previous.getCmasScore().getScore();
        }

        // Biomarker Logic: We use CXCL10 as the primary indicator
        double currentCXCL10 = getBiomarkerValue(current, "CXCL10");
        double previousCXCL10 = getBiomarkerValue(previous, "CXCL10");

        // Determination
        boolean cmasImproving = currentCMAS > previousCMAS;
        boolean bioImproving = currentCXCL10 < previousCXCL10;

        if (cmasImproving && bioImproving) {
            patient.setStatus(ProgressionStatus.IMPROVING);
        } else if (currentCMAS < previousCMAS || currentCXCL10 > previousCXCL10) {
            patient.setStatus(ProgressionStatus.WORSENING);
        } else {
            patient.setStatus(ProgressionStatus.STABLE);
        }
    }

    // Helper to find specific biomarker using Person 1's built-in methods
    private double getBiomarkerValue(Visit visit, String name) {
        for (BiomarkerResult res : visit.getBiomarkerResults()) {
            if (res.getName().equalsIgnoreCase(name)) {
                // Using Person 1's awesome helper method!
                return res.getNumericValue(); 
            }
        }
        return 0.0; 
    }
}
