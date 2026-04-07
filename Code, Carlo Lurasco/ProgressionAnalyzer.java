import java.util.List;

public class ProgressionAnalyzer {

    public void analyzeAndSetStatus(Patient patient) {
        List<Visit> visits = patient.getVisits();

        // Need at least two data points to see a trend
        if (visits.size() < 2) {
            patient.setStatus(ProgressionStatus.STABLE);
            return;
        }

        Visit current = visits.get(visits.size() - 1);
        Visit previous = visits.get(visits.size() - 2);

        // CMAS logic: Higher is better 
        int currentCMAS = current.getCmasScore().getValue();
        int previousCMAS = previous.getCmasScore().getValue();

        // Biomarker logic: Lower is better (Active disease has high biomarkers) 
        // Assuming Person 1/2 provide a way to get the primary biomarker (e.g., CXCL10)
        double currentBio = current.getBiomarkerResult("CXCL10").getValue();
        double previousBio = previous.getBiomarkerResult("CXCL10").getValue();

        if (currentCMAS > previousCMAS && currentBio < previousBio) {
            patient.setStatus(ProgressionStatus.IMPROVING);
        } else if (currentCMAS < previousCMAS && currentBio > previousBio) {
            patient.setStatus(ProgressionStatus.WORSENING);
        } else {
            patient.setStatus(ProgressionStatus.STABLE);
        }
    }
}