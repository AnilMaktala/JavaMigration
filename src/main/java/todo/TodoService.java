package todo;

import java.util.List;
import java.util.Optional;

/**
 * Business logic service for managing todo items.
 */
public class TodoService {
    
    private final TodoRepository repository;
    
    public TodoService(TodoRepository repository) {
        this.repository = repository;
    }
    
    /**
     * Add a new task with the given description.
     * @param description the task description
     * @return the created TodoItem, or null if description is invalid
     */
    public TodoItem addTask(String description) {
        if (!isValidDescription(description)) {
            return null;
        }
        
        int id = repository.getNextId();
        TodoItem item = new TodoItem(id, description.trim());
        repository.save(item);
        return item;
    }
    
    /**
     * Get all tasks.
     * @return list of all todo items
     */
    public List<TodoItem> getAllTasks() {
        return repository.findAll();
    }
    
    /**
     * Mark a task as complete.
     * @param id the task ID
     * @return true if successful, false if task not found
     */
    public boolean markComplete(int id) {
        Optional<TodoItem> itemOpt = repository.findById(id);
        if (!itemOpt.isPresent()) {
            return false;
        }
        
        TodoItem item = itemOpt.get();
        item.setCompleted(true);
        repository.save(item);
        return true;
    }
    
    /**
     * Delete a task.
     * @param id the task ID
     * @return true if successful, false if task not found
     */
    public boolean deleteTask(int id) {
        return repository.delete(id);
    }
    
    /**
     * Check if a description is valid (non-empty, non-whitespace).
     * @param description the description to validate
     * @return true if valid, false otherwise
     */
    public boolean isValidDescription(String description) {
        if (description == null) {
            return false;
        }
        return !description.trim().isEmpty();
    }
    
    /**
     * Get a task by ID.
     * @param id the task ID
     * @return an Optional containing the task, or empty if not found
     */
    public Optional<TodoItem> getTask(int id) {
        return repository.findById(id);
    }
}
