package todo;

/**
 * Main entry point for the Todo application.
 */
public class Main {
    
    public static void main(String[] args) {
        // Initialize components
        FileStorage storage = new FileStorage();
        TodoRepository repository = new FileTodoRepository(storage);
        TodoService service = new TodoService(repository);
        TodoCLI cli = new TodoCLI(service);
        
        // Run the application
        cli.run();
    }
}
