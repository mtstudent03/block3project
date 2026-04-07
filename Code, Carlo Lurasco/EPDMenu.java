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
        boolean running = true;
        while (running) {
            System.out.println("\n--- JDM Electronic Patient Dossier ---");
            System.out.println("1. View All Patients & Status");
            System.out.println("2. Detailed Patient Lookup");
            System.out.println("3. Exit");
            System.out.print("Option: ");

            String input = scanner.nextLine();
            switch (input) {
                case "1" -> showAll();
                case "2" -> lookup();
                case "3" -> running = false;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void showAll() {
        System.out.println("\nPatient ID | Name | Current Status");
        for (Patient p : repository.getAll()) {
            analyzer.analyzeAndSetStatus(p);
            System.out.printf("%-11s | %-5s | %s%n", p.getId(), p.getName(), p.getStatus());
        }
    }

    private void lookup() {
        System.out.print("Enter ID: ");
        String id = scanner.nextLine();
        Patient p = repository.getById(id);
        if (p != null) {
            analyzer.analyzeAndSetStatus(p);
            System.out.println("Patient: " + p.getName());
            System.out.println("Trend: " + p.getStatus());
            System.out.println("Visits recorded: " + p.getVisits().size());
        } else {
            System.out.println("Patient not found.");
        }
    }
}