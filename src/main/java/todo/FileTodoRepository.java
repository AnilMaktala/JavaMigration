package todo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * File-based implementation of TodoRepository.
 */
public class FileTodoRepository implements TodoRepository {
    
    private final FileStorage storage;
    private final TodoSerializer serializer;
    private List<TodoItem> items;
    private int nextId;
    
    public FileTodoRepository() {
        this(new FileStorage());
    }
    
    public FileTodoRepository(FileStorage storage) {
        this.storage = storage;
        this.serializer = new TodoSerializer();
        this.items = new ArrayList<>();
        this.nextId = 1;
        load();
    }
    
    private void load() {
        try {
            String content = storage.read();
            items = serializer.deserialize(content);
            
            // Calculate next ID based on existing items
            nextId = items.stream()
                    .mapToInt(TodoItem::getId)
                    .max()
                    .orElse(0) + 1;
        } catch (IOException e) {
            System.err.println("Error: Could not read tasks file");
            items = new ArrayList<>();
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
    
    @Override
    public List<TodoItem> findAll() {
        return new ArrayList<>(items);
    }
    
    @Override
    public Optional<TodoItem> findById(int id) {
        return items.stream()
                .filter(item -> item.getId() == id)
                .findFirst();
    }
    
    @Override
    public void save(TodoItem item) {
        // Check if item already exists
        Optional<TodoItem> existing = findById(item.getId());
        if (existing.isPresent()) {
            // Update existing item
            int index = items.indexOf(existing.get());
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
    
    @Override
    public boolean delete(int id) {
        Optional<TodoItem> item = findById(id);
        if (item.isPresent()) {
            items.remove(item.get());
            persist();
            return true;
        }
        return false;
    }
    
    @Override
    public void saveAll(List<TodoItem> newItems) {
        this.items = new ArrayList<>(newItems);
        
        // Recalculate next ID
        nextId = items.stream()
                .mapToInt(TodoItem::getId)
                .max()
                .orElse(0) + 1;
        persist();
    }
    
    @Override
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
