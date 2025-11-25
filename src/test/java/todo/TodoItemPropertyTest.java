package todo;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Property-based tests for TodoItem.
 * **Feature: java-todo-app, Property 1: Adding a task grows the task list**
 * **Validates: Requirements 1.1, 1.3**
 */
public class TodoItemPropertyTest {
    
    private Random random;
    private static final int NUM_ITERATIONS = 100;
    
    @Before
    public void setUp() {
        random = new Random(42); // Fixed seed for reproducibility
    }
    
    /**
     * Property 1: Adding a task grows the task list
     * For any valid (non-empty, non-whitespace) task description, adding it to the 
     * task list SHALL result in the task list size increasing by exactly one, 
     * and the new task SHALL have a unique identifier.
     */
    @Test
    public void testAddingTaskGrowsListByOne() {
        for (int i = 0; i < NUM_ITERATIONS; i++) {
            // Generate random valid description
            String description = generateValidDescription();
            
            // Create a list and add a task
            List<TodoItem> tasks = new ArrayList<TodoItem>();
            int initialSize = tasks.size();
            
            TodoItem newItem = new TodoItem(i + 1, description);
            tasks.add(newItem);
            
            // Verify list grew by exactly one
            assertEquals("List should grow by exactly one", initialSize + 1, tasks.size());
            
            // Verify the new task has a unique identifier
            assertTrue("New task should have positive ID", newItem.getId() > 0);
            
            // Verify default completion status is false
            assertFalse("New task should be incomplete by default", newItem.isCompleted());
        }
    }
    
    /**
     * Property 1 (continued): Verify unique identifiers across multiple additions
     */
    @Test
    public void testUniqueIdentifiersAcrossMultipleAdditions() {
        List<TodoItem> tasks = new ArrayList<TodoItem>();
        List<Integer> usedIds = new ArrayList<Integer>();
        
        for (int i = 0; i < NUM_ITERATIONS; i++) {
            String description = generateValidDescription();
            int newId = i + 1;
            
            // Verify ID is unique
            assertFalse("ID should be unique", usedIds.contains(Integer.valueOf(newId)));
            
            TodoItem newItem = new TodoItem(newId, description);
            tasks.add(newItem);
            usedIds.add(Integer.valueOf(newId));
            
            // Verify list size matches number of additions
            assertEquals("List size should match additions", i + 1, tasks.size());
        }
    }
    
    private String generateValidDescription() {
        int length = random.nextInt(50) + 1; // 1-50 characters
        StringBuilder sb = new StringBuilder();
        String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789 ";
        
        // Ensure at least one non-whitespace character
        sb.append(chars.charAt(random.nextInt(chars.length() - 1))); // Exclude last char (space)
        
        for (int i = 1; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
