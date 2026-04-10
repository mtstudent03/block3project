import java.util.ArrayList;
import java.util.List;

public class Patient {
    private String id;
    private String name;
    private List<Visit> visits;
    
    // THIS is the line that was missing!
    private ProgressionStatus status; 

    public Patient(String id, String name) {
        this.id = id;
        this.name = name;
        this.visits = new ArrayList<>();
        this.status = ProgressionStatus.STABLE; // Default status
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Visit> getVisits() {
        return visits;
    }

    public void addVisit(Visit visit) {
        visits.add(visit);
    }

    public ProgressionStatus getStatus() {
        return status;
    }

    // Your added method for the Analyzer
    public void setStatus(ProgressionStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Patient ID: " + id + ", Name: " + name + ", Status: " + status;
    }
}
