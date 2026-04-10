import java.util.Scanner;

public class EPDMenu {
    private PatientRepository repository;
    private ProgressionAnalyzer analyzer;
    private Scanner scanner;

    public EPDMenu(PatientRepository repository) {
        this.repository = repository;
        this.analyzer = new ProgressionAnalyzer();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("========================================");
        System.out.println("JDM Disease Progression Tracker");
        System.out.println("Monitoring muscle weakness in children");
        System.out.println("========================================");

        while (true) {
            System.out.println("\n1. View All Patients & Trends");
            System.out.println("2. Search Patient by ID");
            System.out.println("3. Exit");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine();
            if (choice.equals("1")) {
                displayAll();
            } else if (choice.equals("2")) {
                search();
            } else if (choice.equals("3")) {
                System.out.println("Closing system...");
                break;
            } else {
                System.out.println("Invalid option, try again.");
            }
        }
    }

    private void displayAll() {
        System.out.printf("%-10s | %-15s | %-12s%n", "ID", "Name", "Status");
        System.out.println("--------------------------------------------");
        for (Patient p : repository.getAll()) {
            analyzer.analyzeAndSetStatus(p);
            System.out.printf("%-10s | %-15s | %-12s%n", p.getId(), p.getName(), p.getStatus());
        }
    }

    private void search() {
        System.out.print("Enter Patient ID: ");
        String id = scanner.nextLine();
        Patient p = repository.getById(id);

        if (p != null) {
            analyzer.analyzeAndSetStatus(p);
            System.out.println("\n--- Patient Dossier ---");
            System.out.println("Name: " + p.getName());
            System.out.println("Disease Status: " + p.getStatus());
            System.out.println("Total Visits: " + p.getVisits().size());
        } else {
            System.out.println("Error: Patient ID not found.");
        }
    }
}
