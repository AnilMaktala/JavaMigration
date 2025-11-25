package todo;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for TodoItem data access.
 */
public interface TodoRepository {
    
    /**
     * Find all todo items.
     * @return list of all todo items
     */
    List<TodoItem> findAll();
    
    /**
     * Find a todo item by its ID.
     * @param id the item ID
     * @return an Optional containing the todo item, or empty if not found
     */
    Optional<TodoItem> findById(int id);
    
    /**
     * Save a todo item (add or update).
     * @param item the item to save
     */
    void save(TodoItem item);
    
    /**
     * Delete a todo item by its ID.
     * @param id the item ID
     * @return true if deleted, false if not found
     */
    boolean delete(int id);
    
    /**
     * Save all todo items.
     * @param items the list of items to save
     */
    void saveAll(List<TodoItem> items);
    
    /**
     * Get the next available unique ID.
     * @return the next ID
     */
    int getNextId();
}
