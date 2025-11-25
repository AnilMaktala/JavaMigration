package todo;

/**
 * Domain model representing a single todo item.
 */
public class TodoItem {
    private int id;
    private String description;
    private boolean completed;

    public TodoItem(int id, String description) {
        this.id = id;
        this.description = description;
        this.completed = false;
    }

    public TodoItem(int id, String description, boolean completed) {
        this.id = id;
        this.description = description;
        this.completed = completed;
    }

    public int getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        TodoItem other = (TodoItem) obj;
        return id == other.id && 
               completed == other.completed && 
               (description == null ? other.description == null : description.equals(other.description));
    }

    public int hashCode() {
        int result = id;
        result = 31 * result + (description != null ? description.hashCode() : 0);
        result = 31 * result + (completed ? 1 : 0);
        return result;
    }

    public String toString() {
        return "TodoItem{id=" + id + ", description='" + description + "', completed=" + completed + "}";
    }
}
