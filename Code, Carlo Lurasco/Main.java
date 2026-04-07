public class Main {
    public static void main(String[] args) {
        // 1. Initialize the Repository (Person 2)
        PatientRepository repo = new PatientRepository();

        // 2. Load the actual JDM data (Person 2)
        DataLoader loader = new DataLoader(repo);
        loader.loadFromCSV("JDM_Data_2026.csv"); // Use the actual filename provided in the case [cite: 6]

        // 3. Start the EPD Menu (You - Person 3)
        EPDMenu menu = new EPDMenu(repo);
        menu.start(); [cite: 22]
    }
}