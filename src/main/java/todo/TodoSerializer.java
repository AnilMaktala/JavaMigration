package todo;

import java.util.ArrayList;
import java.util.List;

/**
 * Serializer for converting TodoItems to/from pipe-delimited text format.
 * Format: id|description|completed
 */
public class TodoSerializer {
    
    private static final String DELIMITER = "|";
    private static final String LINE_SEPARATOR = "\n";
    
    /**
     * Serialize a list of TodoItems to a string.
     * @param items the list of items to serialize
     * @return the serialized string representation
     */
    public String serialize(List<TodoItem> items) {
        if (items == null || items.isEmpty()) {
            return "";
        }
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            TodoItem item = items.get(i);
            sb.append(serializeItem(item));
            if (i < items.size() - 1) {
                sb.append(LINE_SEPARATOR);
            }
        }
        return sb.toString();
    }
    
    /**
     * Deserialize a string to a list of TodoItems.
     * @param content the string content to deserialize
     * @return the list of TodoItems
     */
    public List<TodoItem> deserialize(String content) {
        List<TodoItem> items = new ArrayList<TodoItem>();
        
        if (content == null || content.trim().length() == 0) {
            return items;
        }
        
        String[] lines = content.split(LINE_SEPARATOR);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.length() > 0) {
                TodoItem item = deserializeItem(line);
                if (item != null) {
                    items.add(item);
                }
            }
        }
        return items;
    }
    
    /**
     * Serialize a single TodoItem to a pipe-delimited string.
     * @param item the item to serialize
     * @return the serialized string
     */
    public String serializeItem(TodoItem item) {
        if (item == null) {
            return "";
        }
        // Escape pipe characters in description
        String escapedDescription = escapeDelimiter(item.getDescription());
        return item.getId() + DELIMITER + escapedDescription + DELIMITER + item.isCompleted();
    }
    
    /**
     * Deserialize a pipe-delimited string to a TodoItem.
     * @param line the line to deserialize
     * @return the TodoItem, or null if parsing fails
     */
    public TodoItem deserializeItem(String line) {
        if (line == null || line.trim().length() == 0) {
            return null;
        }
        
        // Split by delimiter, but handle escaped delimiters
        String[] parts = splitByDelimiter(line);
        
        if (parts.length < 3) {
            return null;
        }
        
        try {
            int id = Integer.parseInt(parts[0].trim());
            String description = unescapeDelimiter(parts[1]);
            boolean completed = Boolean.valueOf(parts[2].trim()).booleanValue();
            return new TodoItem(id, description, completed);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    private String escapeDelimiter(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\", "\\\\").replace("|", "\\|");
    }
    
    private String unescapeDelimiter(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\|", "|").replace("\\\\", "\\");
    }
    
    private String[] splitByDelimiter(String line) {
        List<String> parts = new ArrayList<String>();
        StringBuilder current = new StringBuilder();
        boolean escaped = false;
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (escaped) {
                current.append(c);
                escaped = false;
            } else if (c == '\\') {
                current.append(c);
                escaped = true;
            } else if (c == '|') {
                parts.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        parts.add(current.toString());
        
        return parts.toArray(new String[parts.size()]);
    }
}
