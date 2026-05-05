package oopProject.ui.states;

import oopProject.models.users.User;
import oopProject.services.AcademicFacade;
import oopProject.services.UniversityJournal;

import java.util.Scanner;


public final class ConsoleContext {

    private MenuState          currentState;
    private User               currentUser;   // null when not logged in
    private boolean            running;

    // Injected dependencies (shared across all states)
    private final AcademicFacade    facade;
    private final UniversityJournal journal;
    private final Scanner           scanner;

    
    public ConsoleContext(AcademicFacade facade, UniversityJournal journal) {
        this.facade       = facade;
        this.journal      = journal;
        this.scanner      = new Scanner(System.in);
        this.running      = true;
        this.currentState = new AuthMenuState(); // package-private, invisible to Main
    }

    /** Delegates to the current state's handle() method. */
    public void execute() {
        currentState.handle(this);
    }

    public boolean isRunning() {
        return running;
    }

    public void stop() {
        running = false;
        scanner.close();
    }

    
    public void setState(MenuState newState) {
        this.currentState = newState;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        if (user != null) {
            journal.subscribe(user);   // auto-subscribe on login
        }
    }

    public void clearCurrentUser() {
        if (currentUser != null) {
            journal.unsubscribe(currentUser);   // unsubscribe on logout
        }
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public AcademicFacade getFacade()       { return facade; }
    public UniversityJournal getJournal()   { return journal; }
    public Scanner getScanner()             { return scanner; }

    
    public String readLine(String prompt) {
        System.out.print("  " + prompt);
        String line = "";
        while (line.isBlank()) {
            line = scanner.nextLine().trim();
            if (line.equalsIgnoreCase("/switch")) throw new oopProject.exceptions.SwitchSessionException();
            if (line.isBlank()) System.out.print("  " + prompt);
        }
        return line;
    }

    
    public int readChoice(String prompt) {
        while (true) {
            System.out.print("  " + prompt);
            String raw = scanner.nextLine().trim();
            if (raw.equalsIgnoreCase("/switch")) throw new oopProject.exceptions.SwitchSessionException();
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                System.out.println("  \u001B[31m[!] Invalid input. Please enter a number.\u001B[0m");
            }
        }
    }

    
    public double readDouble(String prompt) {
        while (true) {
            System.out.print("  " + prompt);
            String raw = scanner.nextLine().trim().replace(',', '.');
            if (raw.equalsIgnoreCase("/switch")) throw new oopProject.exceptions.SwitchSessionException();
            try {
                return Double.parseDouble(raw);
            } catch (NumberFormatException e) {
                System.out.println("  \u001B[31m[!] Invalid input. Enter a number (e.g. 25 or 25.5).\u001B[0m");
            }
        }
    }

    /** Prints a formatted error banner. */
    public void showError(String message) {
        System.out.println("  \u001B[31m[ERROR] " + message + "\u001B[0m");
    }

    /** Prints a formatted success message. */
    public void showSuccess(String message) {
        System.out.println("  \u001B[32m[OK] " + message + "\u001B[0m");
    }
}
