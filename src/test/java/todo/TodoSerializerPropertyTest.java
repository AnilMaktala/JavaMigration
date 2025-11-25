package todo;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Property-based tests for TodoSerializer.
 * **Feature: java-todo-app, Property 3: Serialization round-trip consistency**
 * **Validates: Requirements 5.3, 5.4**
 */
public class TodoSerializerPropertyTest {
    
    private TodoSerializer serializer;
    private Random random;
    private static final int NUM_ITERATIONS = 100;
    
    @Before
    public void setUp() {
        serializer = new TodoSerializer();
        random = new Random(42);
    }
    
    /**
     * Property 3: Serialization round-trip consistency
     * For any valid list of TodoItems, serializing to text format and then 
     * deserializing SHALL produce an equivalent list with identical ids, 
     * descriptions, and completion statuses.
     */
    @Test
    public void testSerializationRoundTrip() {
        for (int i = 0; i < NUM_ITERATIONS; i++) {
            // Generate random list of TodoItems
            List<TodoItem> originalItems = generateRandomTodoList();
            
            // Serialize
            String serialized = serializer.serialize(originalItems);
            
            // Deserialize
            List<TodoItem> deserializedItems = serializer.deserialize(serialized);
            
            // Verify round-trip produces equivalent list
            assertEquals("List sizes should match after round-trip", 
                        originalItems.size(), deserializedItems.size());
            
            for (int j = 0; j < originalItems.size(); j++) {
                TodoItem original = originalItems.get(j);
                TodoItem deserialized = deserializedItems.get(j);
                
                assertEquals("IDs should match", original.getId(), deserialized.getId());
                assertEquals("Descriptions should match", 
                            original.getDescription(), deserialized.getDescription());
                assertEquals("Completion status should match", 
                            original.isCompleted(), deserialized.isCompleted());
            }
        }
    }
    
    /**
     * Property 3 (edge case): Empty list round-trip
     */
    @Test
    public void testEmptyListRoundTrip() {
        List<TodoItem> emptyList = new ArrayList<TodoItem>();
        
        String serialized = serializer.serialize(emptyList);
        List<TodoItem> deserialized = serializer.deserialize(serialized);
        
        assertEquals("Empty list should remain empty after round-trip", 0, deserialized.size());
    }
    
    /**
     * Property 3 (edge case): Single item round-trip
     */
    @Test
    public void testSingleItemRoundTrip() {
        for (int i = 0; i < NUM_ITERATIONS; i++) {
            List<TodoItem> singleItemList = new ArrayList<TodoItem>();
            singleItemList.add(generateRandomTodoItem(i + 1));
            
            String serialized = serializer.serialize(singleItemList);
            List<TodoItem> deserialized = serializer.deserialize(serialized);
            
            assertEquals("Single item list should have size 1", 1, deserialized.size());
            assertEquals("Item should match after round-trip", 
                        singleItemList.get(0), deserialized.get(0));
        }
    }
    
    /**
     * Property 3 (edge case): Descriptions with special characters
     */
    @Test
    public void testSpecialCharactersRoundTrip() {
        List<TodoItem> items = new ArrayList<TodoItem>();
        items.add(new TodoItem(1, "Task with pipe | character", false));
        items.add(new TodoItem(2, "Task with backslash \\ character", true));
        items.add(new TodoItem(3, "Task with both \\| characters", false));
        
        String serialized = serializer.serialize(items);
        List<TodoItem> deserialized = serializer.deserialize(serialized);
        
        assertEquals("List size should match", items.size(), deserialized.size());
        for (int i = 0; i < items.size(); i++) {
            assertEquals("Item " + i + " should match", items.get(i), deserialized.get(i));
        }
    }
    
    private List<TodoItem> generateRandomTodoList() {
        int size = random.nextInt(10); // 0-9 items
        List<TodoItem> items = new ArrayList<TodoItem>();
        
        for (int i = 0; i < size; i++) {
            items.add(generateRandomTodoItem(i + 1));
        }
        return items;
    }
    
    private TodoItem generateRandomTodoItem(int id) {
        String description = generateRandomDescription();
        boolean completed = random.nextBoolean();
        return new TodoItem(id, description, completed);
    }
    
    private String generateRandomDescription() {
        int length = random.nextInt(50) + 1;
        StringBuilder sb = new StringBuilder();
        String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789 !@#$%^&*()";
        
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
