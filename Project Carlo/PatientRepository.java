import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Repository class to store and manage Patient data.
 * Acts as an in-memory database for the application.
 */
public class PatientRepository {
    // Map for quick lookup by Patient ID
    private Map<String, Patient> patients;

    public PatientRepository() {
        this.patients = new HashMap<>();
    }

    /**
     * Adds a patient to the repository.
     * @param patient The patient object to store.
     */
    public void addPatient(Patient patient) {
        if (patient != null && patient.getId() != null) {
            patients.put(patient.getId(), patient);
        }
    }

    /**
     * Retrieves a patient by their unique ID.
     * @param id The patient ID.
     * @return The Patient object, or null if not found.
     */
    public Patient getById(String id) {
        return patients.get(id);
    }

    /**
     * Returns all patients currently in the repository.
     * @return A collection of all patients.
     */
    public Collection<Patient> getAll() {
        return patients.values();
    }
    
    /**
     * Returns the total count of patients.

     */
    public int getCount() {
        return patients.size();
    }
}
