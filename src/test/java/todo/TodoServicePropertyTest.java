package todo;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import java.io.File;
import java.util.List;
import java.util.Random;

/**
 * Property-based tests for TodoService.
 */
public class TodoServicePropertyTest {
    
    private static final String TEST_FILE = "test_service_todos.txt";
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
     * **Feature: java-todo-app, Property 2: Whitespace-only descriptions are rejected**
     * **Validates: Requirements 1.2**
     * 
     * For any string composed entirely of whitespace characters (including empty string),
     * attempting to add it as a task SHALL be rejected, and the task list SHALL remain unchanged.
     */
    @Test
    public void testWhitespaceOnlyDescriptionsRejected() {
        for (int i = 0; i < NUM_ITERATIONS; i++) {
            // Clean up for each iteration
            new File(TEST_FILE).delete();
            repository = new FileTodoRepository(storage);
            service = new TodoService(repository);
            
            // Generate whitespace-only string
            String whitespaceOnly = generateWhitespaceString();
            int initialSize = service.getAllTasks().size();
            
            // Attempt to add
            TodoItem result = service.addTask(whitespaceOnly);
            
            // Verify rejection
            assertNull("Whitespace-only description should be rejected", result);
            assertEquals("Task list should remain unchanged", 
                        initialSize, service.getAllTasks().size());
        }
    }
    
    @Test
    public void testEmptyStringRejected() {
        TodoItem result = service.addTask("");
        assertNull("Empty string should be rejected", result);
        assertEquals("Task list should be empty", 0, service.getAllTasks().size());
    }
    
    @Test
    public void testNullDescriptionRejected() {
        TodoItem result = service.addTask(null);
        assertNull("Null description should be rejected", result);
        assertEquals("Task list should be empty", 0, service.getAllTasks().size());
    }
    
    /**
     * **Feature: java-todo-app, Property 5: Mark complete updates status**
     * **Validates: Requirements 3.1**
     * 
     * For any existing TodoItem in the task list, marking it as complete 
     * SHALL change its completion status to true.
     */
    @Test
    public void testMarkCompleteUpdatesStatus() {
        for (int i = 0; i < NUM_ITERATIONS; i++) {
            // Clean up for each iteration
            new File(TEST_FILE).delete();
            repository = new FileTodoRepository(storage);
            service = new TodoService(repository);
            
            // Add a task
            String description = generateValidDescription();
            TodoItem added = service.addTask(description);
            assertNotNull("Task should be added", added);
            assertFalse("New task should be incomplete", added.isCompleted());
            
            // Mark as complete
            boolean result = service.markComplete(added.getId());
            
            // Verify
            assertTrue("Mark complete should succeed", result);
            assertTrue("Task should exist", service.getTask(added.getId()).isPresent());
            assertTrue("Task should be marked complete", service.getTask(added.getId()).get().isCompleted());
        }
    }
    
    /**
     * **Feature: java-todo-app, Property 6: Delete removes task from list**
     * **Validates: Requirements 4.1**
     * 
     * For any existing TodoItem in the task list, deleting it by ID 
     * SHALL remove it from the list, reducing the list size by one.
     */
    @Test
    public void testDeleteRemovesTask() {
        for (int i = 0; i < NUM_ITERATIONS; i++) {
            // Clean up for each iteration
            new File(TEST_FILE).delete();
            repository = new FileTodoRepository(storage);
            service = new TodoService(repository);
            
            // Add multiple tasks
            int numTasks = random.nextInt(5) + 1;
            for (int j = 0; j < numTasks; j++) {
                service.addTask(generateValidDescription());
            }
            
            List<TodoItem> tasks = service.getAllTasks();
            int initialSize = tasks.size();
            
            // Delete a random task
            int deleteIndex = random.nextInt(tasks.size());
            int deleteId = tasks.get(deleteIndex).getId();
            
            boolean result = service.deleteTask(deleteId);
            
            // Verify
            assertTrue("Delete should succeed", result);
            assertEquals("List size should decrease by one", 
                        initialSize - 1, service.getAllTasks().size());
            assertFalse("Deleted task should not exist", service.getTask(deleteId).isPresent());
        }
    }
    
    /**
     * **Feature: java-todo-app, Property 7: Operations on non-existent items return error**
     * **Validates: Requirements 3.2, 4.2**
     * 
     * For any ID that does not exist in the task list, attempting to mark complete 
     * or delete SHALL return an error indication without modifying the task list.
     */
    @Test
    public void testOperationsOnNonExistentItemsReturnError() {
        for (int i = 0; i < NUM_ITERATIONS; i++) {
            // Clean up for each iteration
            new File(TEST_FILE).delete();
            repository = new FileTodoRepository(storage);
            service = new TodoService(repository);
            
            // Add some tasks
            int numTasks = random.nextInt(5);
            for (int j = 0; j < numTasks; j++) {
                service.addTask(generateValidDescription());
            }
            
            int initialSize = service.getAllTasks().size();
            
            // Generate non-existent ID
            int nonExistentId = 9999 + random.nextInt(1000);
            
            // Test mark complete on non-existent
            boolean markResult = service.markComplete(nonExistentId);
            assertFalse("Mark complete on non-existent should fail", markResult);
            assertEquals("List should be unchanged after failed mark complete", 
                        initialSize, service.getAllTasks().size());
            
            // Test delete on non-existent
            boolean deleteResult = service.deleteTask(nonExistentId);
            assertFalse("Delete on non-existent should fail", deleteResult);
            assertEquals("List should be unchanged after failed delete", 
                        initialSize, service.getAllTasks().size());
        }
    }
    
    private String generateWhitespaceString() {
        int length = random.nextInt(10) + 1;
        StringBuilder sb = new StringBuilder();
        String whitespaceChars = " \t\n\r";
        
        for (int i = 0; i < length; i++) {
            sb.append(whitespaceChars.charAt(random.nextInt(whitespaceChars.length())));
        }
        return sb.toString();
    }
    
    private String generateValidDescription() {
        int length = random.nextInt(30) + 1;
        StringBuilder sb = new StringBuilder();
        String chars = "abcdefghijklmnopqrstuvwxyz ";
        
        // Ensure at least one non-whitespace
        sb.append(chars.charAt(random.nextInt(chars.length() - 1)));
        
        for (int i = 1; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
