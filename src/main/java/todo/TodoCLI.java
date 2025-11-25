package todo;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/**
 * Command-line interface for the Todo application.
 */
public class TodoCLI {
    
    private TodoService service;
    private Scanner scanner;
    private PrintStream out;
    private boolean running;
    
    public TodoCLI(TodoService service) {
        this(service, System.in, System.out);
    }
    
    public TodoCLI(TodoService service, InputStream in, PrintStream out) {
        this.service = service;
        this.scanner = new Scanner(in);
        this.out = out;
        this.running = true;
    }
    
    /**
     * Run the main application loop.
     */
    public void run() {
        out.println("Welcome to Todo Application!");
        displayMenu();
        
        while (running) {
            out.print("\n> ");
            if (scanner.hasNextLine()) {
                String input = scanner.nextLine().trim();
                if (input.length() > 0) {
                    handleCommand(input);
                }
            } else {
                break;
            }
        }
        
        out.println("Goodbye!");
    }
    
    /**
     * Display available commands.
     */
    public void displayMenu() {
        out.println("\nAvailable commands:");
        out.println("  add <description>  - Add a new task");
        out.println("  list               - List all tasks");
        out.println("  complete <id>      - Mark a task as complete");
        out.println("  delete <id>        - Delete a task");
        out.println("  help               - Show this help message");
        out.println("  exit               - Exit the application");
    }
    
    /**
     * Handle a user command.
     * @param input the user input
     * @return the response message (for testing)
     */
    public String handleCommand(String input) {
        String[] parts = input.split("\\s+", 2);
        String command = parts[0].toLowerCase();
        String args = parts.length > 1 ? parts[1] : "";
        
        String response;
        
        if (command.equals("add")) {
            response = handleAdd(args);
        } else if (command.equals("list")) {
            response = handleList();
        } else if (command.equals("complete")) {
            response = handleComplete(args);
        } else if (command.equals("delete")) {
            response = handleDelete(args);
        } else if (command.equals("help")) {
            displayMenu();
            response = "help";
        } else if (command.equals("exit") || command.equals("quit")) {
            running = false;
            response = "exit";
        } else {
            response = handleUnknownCommand(command);
        }
        
        return response;
    }
    
    private String handleAdd(String description) {
        if (description.trim().length() == 0) {
            out.println("Error: Task description cannot be empty");
            return "error";
        }
        
        TodoItem item = service.addTask(description);
        if (item != null) {
            out.println("Added task: " + formatTask(item));
            return "added";
        } else {
            out.println("Error: Task description cannot be empty");
            return "error";
        }
    }
    
    private String handleList() {
        List<TodoItem> tasks = service.getAllTasks();
        
        if (tasks.isEmpty()) {
            out.println("No tasks found. Add a task with 'add <description>'");
            return "empty";
        }
        
        out.println("\nTasks:");
        for (int i = 0; i < tasks.size(); i++) {
            out.println("  " + formatTask(tasks.get(i)));
        }
        return "listed";
    }
    
    private String handleComplete(String idStr) {
        int id;
        try {
            id = Integer.parseInt(idStr.trim());
        } catch (NumberFormatException e) {
            out.println("Error: Invalid task ID");
            return "error";
        }
        
        if (service.markComplete(id)) {
            TodoItem item = service.getTask(id);
            out.println("Completed: " + formatTask(item));
            return "completed";
        } else {
            out.println("Error: Task not found");
            return "error";
        }
    }
    
    private String handleDelete(String idStr) {
        int id;
        try {
            id = Integer.parseInt(idStr.trim());
        } catch (NumberFormatException e) {
            out.println("Error: Invalid task ID");
            return "error";
        }
        
        if (service.deleteTask(id)) {
            out.println("Deleted task #" + id);
            return "deleted";
        } else {
            out.println("Error: Task not found");
            return "error";
        }
    }
    
    /**
     * Handle unknown command.
     * @param command the unknown command
     * @return error response
     */
    public String handleUnknownCommand(String command) {
        out.println("Unknown command: " + command);
        out.println("Type 'help' for available commands");
        return "unknown";
    }
    
    /**
     * Format a task for display.
     * @param item the task to format
     * @return the formatted string
     */
    public String formatTask(TodoItem item) {
        String status = item.isCompleted() ? "[x]" : "[ ]";
        return "#" + item.getId() + " " + status + " " + item.getDescription();
    }
    
    /**
     * Check if the CLI is still running.
     * @return true if running
     */
    public boolean isRunning() {
        return running;
    }
    
    /**
     * Stop the CLI.
     */
    public void stop() {
        running = false;
    }
}
