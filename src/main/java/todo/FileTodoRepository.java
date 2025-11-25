package todo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * File-based implementation of TodoRepository.
 */
public class FileTodoRepository implements TodoRepository {
    
    private FileStorage storage;
    private TodoSerializer serializer;
    private List<TodoItem> items;
    private int nextId;
    
    public FileTodoRepository() {
        this(new FileStorage());
    }
    
    public FileTodoRepository(FileStorage storage) {
        this.storage = storage;
        this.serializer = new TodoSerializer();
        this.items = new ArrayList<TodoItem>();
        this.nextId = 1;
        load();
    }
    
    private void load() {
        try {
            String content = storage.read();
            items = serializer.deserialize(content);
            
            // Calculate next ID based on existing items
            nextId = 1;
            for (int i = 0; i < items.size(); i++) {
                TodoItem item = items.get(i);
                if (item.getId() >= nextId) {
                    nextId = item.getId() + 1;
                }
            }
        } catch (IOException e) {
            System.err.println("Error: Could not read tasks file");
            items = new ArrayList<TodoItem>();
            nextId = 1;
        }
    }
    
    private void persist() {
        try {
            String content = serializer.serialize(items);
            storage.write(content);
        } catch (IOException e) {
            System.err.println("Error: Could not save tasks");
        }
    }
    
    public List<TodoItem> findAll() {
        return new ArrayList<TodoItem>(items);
    }
    
    public TodoItem findById(int id) {
        for (int i = 0; i < items.size(); i++) {
            TodoItem item = items.get(i);
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }
    
    public void save(TodoItem item) {
        // Check if item already exists
        TodoItem existing = findById(item.getId());
        if (existing != null) {
            // Update existing item
            int index = items.indexOf(existing);
            items.set(index, item);
        } else {
            // Add new item
            items.add(item);
            if (item.getId() >= nextId) {
                nextId = item.getId() + 1;
            }
        }
        persist();
    }
    
    public boolean delete(int id) {
        TodoItem item = findById(id);
        if (item != null) {
            items.remove(item);
            persist();
            return true;
        }
        return false;
    }
    
    public void saveAll(List<TodoItem> newItems) {
        this.items = new ArrayList<TodoItem>(newItems);
        
        // Recalculate next ID
        nextId = 1;
        for (int i = 0; i < items.size(); i++) {
            TodoItem item = items.get(i);
            if (item.getId() >= nextId) {
                nextId = item.getId() + 1;
            }
        }
        persist();
    }
    
    public int getNextId() {
        return nextId++;
    }
    
    /**
     * Get the current count of items (for testing).
     * @return the number of items
     */
    public int count() {
        return items.size();
    }
}
