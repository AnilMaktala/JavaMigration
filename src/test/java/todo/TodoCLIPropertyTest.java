package todo;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.util.Random;

/**
 * Property-based tests for TodoCLI.
 */
public class TodoCLIPropertyTest {
    
    private static final String TEST_FILE = "test_cli_todos.txt";
    private FileStorage storage;
    private FileTodoRepository repository;
    private TodoService service;
    private Random random;
    private static final int NUM_ITERATIONS = 100;
    
    @Before
    public void setUp() {
        new File(TEST_FILE).delete();
        storage = new FileStorage(TEST_FILE);
        repository = new FileTodoRepository(storage);
        service = new TodoService(repository);
        random = new Random(42);
    }
    
    @After
    public void tearDown() {
        new File(TEST_FILE).delete();
    }
    
    /**
     * **Feature: java-todo-app, Property 8: Display contains all task information**
     * **Validates: Requirements 2.1, 2.2**
     * 
     * For any TodoItem, the formatted display output SHALL contain the item's ID, 
     * description, and completion status.
     */
    @Test
    public void testDisplayContainsAllTaskInformation() {
        ByteArrayOutputStream outStream = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outStream);
        ByteArrayInputStream in = new ByteArrayInputStream("".getBytes());
        TodoCLI cli = new TodoCLI(service, in, out);
        
        for (int i = 0; i < NUM_ITERATIONS; i++) {
            // Generate random task
            int id = random.nextInt(1000) + 1;
            String description = generateValidDescription();
            boolean completed = random.nextBoolean();
            
            TodoItem item = new TodoItem(id, description, completed);
            
            // Format the task
            String formatted = cli.formatTask(item);
            
            // Verify all information is present
            assertTrue("Formatted output should contain ID", 
                      formatted.contains(String.valueOf(id)));
            assertTrue("Formatted output should contain description", 
                      formatted.contains(description));
            
            // Verify completion status indicator
            if (completed) {
                assertTrue("Completed task should show [x]", formatted.contains("[x]"));
            } else {
                assertTrue("Incomplete task should show [ ]", formatted.contains("[ ]"));
            }
        }
    }
    
    @Test
    public void testFormatTaskStructure() {
        ByteArrayOutputStream outStream = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outStream);
        ByteArrayInputStream in = new ByteArrayInputStream("".getBytes());
        TodoCLI cli = new TodoCLI(service, in, out);
        
        // Test incomplete task
        TodoItem incomplete = new TodoItem(1, "Test task", false);
        String formatted = cli.formatTask(incomplete);
        assertEquals("Format should be #id [ ] description", "#1 [ ] Test task", formatted);
        
        // Test complete task
        TodoItem complete = new TodoItem(2, "Done task", true);
        formatted = cli.formatTask(complete);
        assertEquals("Format should be #id [x] description", "#2 [x] Done task", formatted);
    }
    
    /**
     * **Feature: java-todo-app, Property 9: Invalid commands are rejected**
     * **Validates: Requirements 6.2**
     * 
     * For any string that does not match a valid command, the application 
     * SHALL indicate an error and display available commands.
     */
    @Test
    public void testInvalidCommandsRejected() {
        for (int i = 0; i < NUM_ITERATIONS; i++) {
            // Clean up for each iteration
            new File(TEST_FILE).delete();
            repository = new FileTodoRepository(storage);
            service = new TodoService(repository);
            
            ByteArrayOutputStream outStream = new ByteArrayOutputStream();
            PrintStream out = new PrintStream(outStream);
            ByteArrayInputStream in = new ByteArrayInputStream("".getBytes());
            TodoCLI cli = new TodoCLI(service, in, out);
            
            // Generate invalid command
            String invalidCommand = generateInvalidCommand();
            
            // Handle the command
            String result = cli.handleCommand(invalidCommand);
            
            // Verify rejection
            assertEquals("Invalid command should return 'unknown'", "unknown", result);
            
            String output = outStream.toString();
            assertTrue("Output should mention unknown command", 
                      output.contains("Unknown command"));
            assertTrue("Output should suggest help", 
                      output.contains("help"));
        }
    }
    
    @Test
    public void testValidCommandsAccepted() {
        ByteArrayOutputStream outStream = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outStream);
        ByteArrayInputStream in = new ByteArrayInputStream("".getBytes());
        TodoCLI cli = new TodoCLI(service, in, out);
        
        // Test valid commands
        assertNotEquals("'add' should not return 'unknown'", 
                       "unknown", cli.handleCommand("add Test task"));
        assertNotEquals("'list' should not return 'unknown'", 
                       "unknown", cli.handleCommand("list"));
        assertNotEquals("'help' should not return 'unknown'", 
                       "unknown", cli.handleCommand("help"));
    }
    
    private String generateValidDescription() {
        int length = random.nextInt(30) + 1;
        StringBuilder sb = new StringBuilder();
        String chars = "abcdefghijklmnopqrstuvwxyz ";
        
        sb.append(chars.charAt(random.nextInt(chars.length() - 1)));
        for (int i = 1; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
    
    private String generateInvalidCommand() {
        String[] validCommands = {"add", "list", "complete", "delete", "help", "exit", "quit"};
        String invalid;
        
        do {
            int length = random.nextInt(10) + 1;
            StringBuilder sb = new StringBuilder();
            String chars = "abcdefghijklmnopqrstuvwxyz";
            
            for (int i = 0; i < length; i++) {
                sb.append(chars.charAt(random.nextInt(chars.length())));
            }
            invalid = sb.toString();
        } while (isValidCommand(invalid, validCommands));
        
        return invalid;
    }
    
    private boolean isValidCommand(String cmd, String[] validCommands) {
        for (int i = 0; i < validCommands.length; i++) {
            if (validCommands[i].equals(cmd)) {
                return true;
            }
        }
        return false;
    }
}
