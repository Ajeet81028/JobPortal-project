import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class JobPortal {
    // Simple in-memory storage
    private static List<Job> jobs = new ArrayList<>();
    private static List<Application> applications = new ArrayList<>();
    private static int jobIdCounter = 1;
    private static int applicationIdCounter = 1;

    // Job model
    static class Job {
        int id;
        String title;
        String company;
        String location;
        String description;
        String postedBy; // employer name

        Job(int id, String title, String company, String location, String description, String postedBy) {
            this.id = id;
            this.title = title;
            this.company = company;
            this.location = location;
            this.description = description;
            this.postedBy = postedBy;
        }

        @Override
        public String toString() {
            return String.format("ID: %d | %s at %s (%s)\n   %s\n   Posted by: %s",
                    id, title, company, location, description, postedBy);
        }
    }

    // Application model
    static class Application {
        int id;
        int jobId;
        String applicantName;
        String resumeText; // simple text resume
        String status; // e.g., "Applied"

        Application(int id, int jobId, String applicantName, String resumeText) {
            this.id = id;
            this.jobId = jobId;
            this.applicantName = applicantName;
            this.resumeText = resumeText;
            this.status = "Applied";
        }

        @Override
        public String toString() {
            return String.format("AppID: %d | JobID: %d | Applicant: %s | Status: %s\n   Resume: %s",
                    id, jobId, applicantName, status, resumeText);
        }
    }

    // Main menu and program flow
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to Simple Job Portal!");

        while (true) {
            System.out.println("\nSelect role:");
            System.out.println("1. Employer");
            System.out.println("2. Applicant");
            System.out.println("3. Exit");
            System.out.print("Choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    employerMenu(scanner);
                    break;
                case "2":
                    applicantMenu(scanner);
                    break;
                case "3":
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // Employer actions (no authentication for simplicity)
    private static void employerMenu(Scanner scanner) {
        System.out.print("Enter employer name: ");
        String employerName = scanner.nextLine().trim();
        while (true) {
            System.out.println("\nEmployer Menu:");
            System.out.println("1. Post a job");
            System.out.println("2. View my posted jobs");
            System.out.println("3. Delete a job");
            System.out.println("4. Back to main menu");
            System.out.print("Choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    postJob(scanner, employerName);
                    break;
                case "2":
                    viewJobsByEmployer(employerName);
                    break;
                case "3":
                    deleteJob(scanner, employerName);
                    break;
                case "4":
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void postJob(Scanner scanner, String employerName) {
        System.out.print("Job title: ");
        String title = scanner.nextLine().trim();
        System.out.print("Company: ");
        String company = scanner.nextLine().trim();
        System.out.print("Location: ");
        String location = scanner.nextLine().trim();
        System.out.print("Short description: ");
        String description = scanner.nextLine().trim();

        Job job = new Job(jobIdCounter++, title, company, location, description, employerName);
        jobs.add(job);
        System.out.println("Job posted successfully with ID " + job.id);
    }

    private static void viewJobsByEmployer(String employerName) {
        System.out.println("\nJobs posted by " + employerName + ":");
        boolean found = false;
        for (Job job : jobs) {
            if (job.postedBy.equalsIgnoreCase(employerName)) {
                System.out.println(job);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No jobs found.");
        }
    }

    private static void deleteJob(Scanner scanner, String employerName) {
        System.out.print("Enter job ID to delete: ");
        String input = scanner.nextLine().trim();
        try {
            int id = Integer.parseInt(input);
            Job toRemove = null;
            for (Job job : jobs) {
                if (job.id == id && job.postedBy.equalsIgnoreCase(employerName)) {
                    toRemove = job;
                    break;
                }
            }
            if (toRemove != null) {
                jobs.remove(toRemove);
                // optionally remove related applications
                applications.removeIf(app -> app.jobId == id);
                System.out.println("Job removed.");
            } else {
                System.out.println("Job not found or you are not the poster.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
        }
    }

    // Applicant actions
    private static void applicantMenu(Scanner scanner) {
        System.out.print("Enter your name: ");
        String applicantName = scanner.nextLine().trim();
        while (true) {
            System.out.println("\nApplicant Menu:");
            System.out.println("1. View all jobs");
            System.out.println("2. Search jobs by keyword");
            System.out.println("3. Apply to a job");
            System.out.println("4. View my applications");
            System.out.println("5. Back to main menu");
            System.out.print("Choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    viewAllJobs();
                    break;
                case "2":
                    searchJobs(scanner);
                    break;
                case "3":
                    applyToJob(scanner, applicantName);
                    break;
                case "4":
                    viewApplicationsByApplicant(applicantName);
                    break;
                case "5":
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void viewAllJobs() {
        System.out.println("\nAvailable jobs:");
        if (jobs.isEmpty()) {
            System.out.println("No jobs posted yet.");
            return;
        }
        for (Job job : jobs) {
            System.out.println(job);
        }
    }

    private static void searchJobs(Scanner scanner) {
        System.out.print("Enter keyword (title/company/location/description): ");
        String keyword = scanner.nextLine().trim().toLowerCase();
        boolean found = false;
        System.out.println("Search results:");
        for (Job job : jobs) {
            if (job.title.toLowerCase().contains(keyword) ||
                    job.company.toLowerCase().contains(keyword) ||
                    job.location.toLowerCase().contains(keyword) ||
                    job.description.toLowerCase().contains(keyword)) {
                System.out.println(job);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No matching jobs found.");
        }
    }

    private static void applyToJob(Scanner scanner, String applicantName) {
        System.out.print("Enter job ID to apply: ");
        String input = scanner.nextLine().trim();
        try {
            int id = Integer.parseInt(input);
            Job chosen = null;
            for (Job job : jobs) {
                if (job.id == id) {
                    chosen = job;
                    break;
                }
            }
            if (chosen == null) {
                System.out.println("Job ID not found.");
                return;
            }

            System.out.print("Enter a brief resume text: ");
            String resume = scanner.nextLine().trim();

            Application app = new Application(applicationIdCounter++, id, applicantName, resume);
            applications.add(app);
            System.out.println("Applied successfully. Application ID: " + app.id);
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
        }
    }

    private static void viewApplicationsByApplicant(String applicantName) {
        System.out.println("\nYour applications:");
        boolean found = false;
        for (Application app : applications) {
            if (app.applicantName.equalsIgnoreCase(applicantName)) {
                System.out.println(app);
                found = true;
            }
        }
        if (!found) {
            System.out.println("You have not applied to any jobs yet.");
        }
    }
}