    public class Main {
    public static void main(String[] args) {
        System.out.println("--- Booting up JDM Electronic Patient Dossier ---");

        // 1. Initialize storage
        PatientRepository repository = new PatientRepository();

        // 2. Initialize DataLoader with the exact path to the database
        String databaseFile = "data/projectDatabase.db"; 
        DataLoader loader = new DataLoader(databaseFile);
        
        try {
            System.out.println("Connecting to SQLite database...");
            System.out.println("Loading all patients... (this might take a second)");
            
            // Loops through every single patient and adds them to the repository
            for (Patient p : loader.loadAllPatients()) {
                repository.addPatient(p);
            }
            
            System.out.println("Successfully loaded " + repository.getCount() + " patients into memory.");
            
        } catch (Exception e) {
            System.out.println("Error reading database: " + e.getMessage());
            System.out.println("Did you put 'projectDatabase.db' in the 'data' folder?");
        }

        // 3. Start your User Interface 
        EPDMenu menu = new EPDMenu(repository);
        menu.start();
    }
}
