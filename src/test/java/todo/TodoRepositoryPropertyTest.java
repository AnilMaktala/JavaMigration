package todo;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import java.io.File;
import java.util.List;
import java.util.Random;

/**
 * Property-based tests for TodoRepository persistence.
 * **Feature: java-todo-app, Property 4: Persistence consistency after operations**
 * **Validates: Requirements 1.4, 3.3, 4.3**
 */
public class TodoRepositoryPropertyTest {
    
    private static final String TEST_FILE = "test_repo_todos.txt";
    private FileStorage storage;
    private FileTodoRepository repository;
    private Random random;
    private static final int NUM_ITERATIONS = 100;
    
    @Before
    public void setUp() {
        new File(TEST_FILE).delete();
        storage = new FileStorage(TEST_FILE);
        repository = new FileTodoRepository(storage);
        random = new Random(42);
    }
    
    @After
    public void tearDown() {
        new File(TEST_FILE).delete();
    }
    
    /**
     * Property 4: Persistence consistency after operations
     * For any task operation (add, complete, delete), the persisted storage 
     * SHALL immediately reflect the current state of the task list.
     */
    @Test
    public void testPersistenceAfterAdd() {
        for (int i = 0; i < NUM_ITERATIONS; i++) {
            // Clean up for each iteration
            new File(TEST_FILE).delete();
            repository = new FileTodoRepository(storage);
            
            String description = generateRandomDescription();
            int id = repository.getNextId();
            TodoItem item = new TodoItem(id, description);
            
            // Add item
            repository.save(item);
            
            // Create new repository to read from file
            FileTodoRepository freshRepo = new FileTodoRepository(storage);
            List<TodoItem> persistedItems = freshRepo.findAll();
            
            // Verify persistence
            assertEquals("Persisted list should have 1 item", 1, persistedItems.size());
            assertEquals("Persisted item should match", item, persistedItems.get(0));
        }
    }
    
    @Test
    public void testPersistenceAfterComplete() {
        for (int i = 0; i < NUM_ITERATIONS; i++) {
            // Clean up for each iteration
            new File(TEST_FILE).delete();
            repository = new FileTodoRepository(storage);
            
            // Add an item
            int id = repository.getNextId();
            TodoItem item = new TodoItem(id, generateRandomDescription());
            repository.save(item);
            
            // Mark as complete
            item.setCompleted(true);
            repository.save(item);
            
            // Create new repository to read from file
            FileTodoRepository freshRepo = new FileTodoRepository(storage);
            TodoItem persistedItem = freshRepo.findById(id);
            
            // Verify persistence
            assertNotNull("Item should be persisted", persistedItem);
            assertTrue("Item should be marked complete", persistedItem.isCompleted());
        }
    }
    
    @Test
    public void testPersistenceAfterDelete() {
        for (int i = 0; i < NUM_ITERATIONS; i++) {
            // Clean up for each iteration
            new File(TEST_FILE).delete();
            repository = new FileTodoRepository(storage);
            
            // Add multiple items
            int numItems = random.nextInt(5) + 2; // 2-6 items
            for (int j = 0; j < numItems; j++) {
                int id = repository.getNextId();
                repository.save(new TodoItem(id, generateRandomDescription()));
            }
            
            // Delete a random item
            List<TodoItem> items = repository.findAll();
            int deleteIndex = random.nextInt(items.size());
            int deleteId = items.get(deleteIndex).getId();
            repository.delete(deleteId);
            
            // Create new repository to read from file
            FileTodoRepository freshRepo = new FileTodoRepository(storage);
            List<TodoItem> persistedItems = freshRepo.findAll();
            
            // Verify persistence
            assertEquals("Persisted list should have one less item", 
                        numItems - 1, persistedItems.size());
            assertNull("Deleted item should not exist", freshRepo.findById(deleteId));
        }
    }
    
    @Test
    public void testPersistenceConsistencyAcrossOperations() {
        // Perform random sequence of operations and verify consistency
        for (int i = 0; i < 50; i++) {
            int operation = random.nextInt(3);
            
            switch (operation) {
                case 0: // Add
                    int id = repository.getNextId();
                    repository.save(new TodoItem(id, generateRandomDescription()));
                    break;
                case 1: // Complete
                    List<TodoItem> items = repository.findAll();
                    if (!items.isEmpty()) {
                        TodoItem item = items.get(random.nextInt(items.size()));
                        item.setCompleted(true);
                        repository.save(item);
                    }
                    break;
                case 2: // Delete
                    List<TodoItem> allItems = repository.findAll();
                    if (!allItems.isEmpty()) {
                        int deleteId = allItems.get(random.nextInt(allItems.size())).getId();
                        repository.delete(deleteId);
                    }
                    break;
            }
            
            // Verify in-memory state matches persisted state
            FileTodoRepository freshRepo = new FileTodoRepository(storage);
            List<TodoItem> inMemory = repository.findAll();
            List<TodoItem> persisted = freshRepo.findAll();
            
            assertEquals("In-memory and persisted sizes should match", 
                        inMemory.size(), persisted.size());
        }
    }
    
    private String generateRandomDescription() {
        int length = random.nextInt(30) + 1;
        StringBuilder sb = new StringBuilder();
        String chars = "abcdefghijklmnopqrstuvwxyz ";
        
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString().trim();
    }
}
