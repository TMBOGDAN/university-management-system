package main;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

import actions.Actions;
import model.User;

public class ConsoleMenu {

    private DatabaseManager db;
    private Actions actions;
    private Scanner scanner;
    private User currentUser;

    public ConsoleMenu() throws SQLException {
        this.scanner = new Scanner(System.in);
        this.db = new DatabaseManager();

        if (!login()) {
            System.out.println("Authentication failed. Exiting...");
            System.exit(0);
        }

        this.actions = new Actions(db, currentUser, scanner);
    }

    private boolean login() {
        System.out.println("========== LOGIN ==========");

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        try {
            currentUser = db.authenticate(email, password);

            if (currentUser != null) {
                System.out.println("\n========== Welcome " + currentUser.getName() + " ==========");
                if (currentUser.isAdmin()) {
                    System.out.println("Role: ADMIN");
                } else if (currentUser.isTeacher()) {
                    System.out.println("Role: TEACHER");
                } else {
                    System.out.println("Role: STUDENT");
                }
                if (currentUser.getFacultyName() != null && !currentUser.getFacultyName().isEmpty()) {
                    System.out.println("Faculty: " + currentUser.getFacultyName());
                }
                System.out.println();
                return true;
            }

            System.out.println("Invalid credentials!");
            return false;

        } catch (SQLException e) {
            System.err.println("Login error: " + e.getMessage());
            return false;
        }
    }

    public void run() {
        boolean running = true;

        while (running) {
            displayMenu();
            int choice = getUserChoice();

            switch (choice) {
                case 0:
                    running = false;
                    break;

                default:
                    executeAction(choice);
            }

            System.out.println();
        }

        cleanup();
    }

    private void executeAction(int choice) {
        List<String> availableActions = actions.getAvailableActions();

        if (choice > 0 && choice <= availableActions.size()) {
            try {
                actions.executeAction(choice);
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        } else {
            System.out.println("Invalid choice");
        }
    }

    private void displayMenu() {
        System.out.println("========== CATALOG SYSTEM MENU ==========");
        System.out.print("User: " + currentUser.getEmail());
        
        if (currentUser.isAdmin()) {
            System.out.println(" (ADMIN)");
        } else if (currentUser.isTeacher()) {
            System.out.println(" (TEACHER)");
        } else {
            System.out.println(" (STUDENT)");
        }

        if (currentUser.getFacultyName() != null && !currentUser.getFacultyName().isEmpty()) {
            System.out.println("Faculty: " + currentUser.getFacultyName());
        }

        System.out.println();

        List<String> availableActions = actions.getAvailableActions();
        for (int i = 0; i < availableActions.size(); i++) {
            System.out.println((i + 1) + ". " + availableActions.get(i));
        }

        System.out.println("0. Exit");
    }

    private int getUserChoice() {
        System.out.print("Enter choice: ");
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (Exception e) {
            return -1;
        }
    }

    private void cleanup() {
        try {
            db.close();
            scanner.close();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
}
