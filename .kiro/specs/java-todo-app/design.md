# Design Document: Java Todo Application

## Overview

This document describes the design for a command-line Todo application built using Java 5.0. The application provides basic task management functionality including creating, viewing, completing, and deleting tasks. Data persistence is achieved through file-based storage using a simple text format.

The application follows a layered architecture with clear separation between the user interface, business logic, and data persistence layers. Java 5.0 features such as generics, enhanced for loops, and enums are utilized where appropriate.

## Architecture

```mermaid
graph TB
    subgraph "Presentation Layer"
        CLI[TodoCLI]
    end
    
    subgraph "Business Logic Layer"
        TS[TodoService]
    end
    
    subgraph "Data Layer"
        TR[TodoRepository]
        FS[FileStorage]
    end
    
    subgraph "Domain"
        TI[TodoItem]
    end
    
    CLI --> TS
    TS --> TR
    TR --> FS
    TS --> TI
    TR --> TI
```

The application uses a three-layer architecture:
- **Presentation Layer**: Handles user input/output via command-line
- **Business Logic Layer**: Contains core application logic and validation
- **Data Layer**: Manages persistence to file storage

## Components and Interfaces

### 1. TodoItem (Domain Model)

```java
public class TodoItem {
    private int id;
    private String description;
    private boolean completed;
    
    // Constructor, getters, setters
    public TodoItem(int id, String description);
    public int getId();
    public String getDescription();
    public boolean isCompleted();
    public void setCompleted(boolean completed);
}
```

### 2. TodoRepository (Data Access)

```java
public interface TodoRepository {
    List<TodoItem> findAll();
    TodoItem findById(int id);
    void save(TodoItem item);
    void delete(int id);
    void saveAll(List<TodoItem> items);
    int getNextId();
}
```

### 3. FileStorage (Persistence)

```java
public class FileStorage {
    private static final String FILE_PATH = "todos.txt";
    
    public void write(String content);
    public String read();
    public boolean exists();
}
```

### 4. TodoSerializer (Serialization)

```java
public class TodoSerializer {
    // Format: id|description|completed
    public String serialize(List<TodoItem> items);
    public List<TodoItem> deserialize(String content);
    public String serializeItem(TodoItem item);
    public TodoItem deserializeItem(String line);
}
```

### 5. TodoService (Business Logic)

```java
public class TodoService {
    private TodoRepository repository;
    
    public TodoItem addTask(String description);
    public List<TodoItem> getAllTasks();
    public boolean markComplete(int id);
    public boolean deleteTask(int id);
}
```

### 6. TodoCLI (User Interface)

```java
public class TodoCLI {
    private TodoService service;
    private Scanner scanner;
    
    public void run();
    public void displayMenu();
    public void handleCommand(String command);
    public String formatTask(TodoItem item);
}
```

## Data Models

### TodoItem

| Field | Type | Description |
|-------|------|-------------|
| id | int | Unique identifier for the task |
| description | String | Task description text |
| completed | boolean | Completion status (false by default) |

### File Storage Format

Tasks are stored in a pipe-delimited text file format:
```
id|description|completed
1|Buy groceries|false
2|Finish report|true
```

This format was chosen for:
- Simplicity and human readability
- Easy parsing with Java 5.0 String.split()
- Compatibility with the Java 5.0 constraint (no JSON libraries required)

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

Based on the prework analysis, the following correctness properties have been identified:

### Property 1: Adding a task grows the task list
*For any* valid (non-empty, non-whitespace) task description, adding it to the task list SHALL result in the task list size increasing by exactly one, and the new task SHALL have a unique identifier.
**Validates: Requirements 1.1, 1.3**

### Property 2: Whitespace-only descriptions are rejected
*For any* string composed entirely of whitespace characters (including empty string), attempting to add it as a task SHALL be rejected, and the task list SHALL remain unchanged.
**Validates: Requirements 1.2**

### Property 3: Serialization round-trip consistency
*For any* valid list of TodoItems, serializing to text format and then deserializing SHALL produce an equivalent list with identical ids, descriptions, and completion statuses.
**Validates: Requirements 5.3, 5.4**

### Property 4: Persistence consistency after operations
*For any* task operation (add, complete, delete), the persisted storage SHALL immediately reflect the current state of the task list.
**Validates: Requirements 1.4, 3.3, 4.3**

### Property 5: Mark complete updates status
*For any* existing TodoItem in the task list, marking it as complete SHALL change its completion status to true.
**Validates: Requirements 3.1**

### Property 6: Delete removes task from list
*For any* existing TodoItem in the task list, deleting it by ID SHALL remove it from the list, reducing the list size by one.
**Validates: Requirements 4.1**

### Property 7: Operations on non-existent items return error
*For any* ID that does not exist in the task list, attempting to mark complete or delete SHALL return an error indication without modifying the task list.
**Validates: Requirements 3.2, 4.2**

### Property 8: Display contains all task information
*For any* TodoItem, the formatted display output SHALL contain the item's ID, description, and completion status.
**Validates: Requirements 2.1, 2.2**

### Property 9: Invalid commands are rejected
*For any* string that does not match a valid command, the application SHALL indicate an error and display available commands.
**Validates: Requirements 6.2**

## Error Handling

### Input Validation Errors
- Empty or whitespace-only task descriptions: Display "Error: Task description cannot be empty"
- Invalid task ID format: Display "Error: Invalid task ID"
- Non-existent task ID: Display "Error: Task not found"

### File I/O Errors
- File not found on load: Initialize empty task list (not an error condition)
- File read error: Display "Error: Could not read tasks file" and initialize empty list
- File write error: Display "Error: Could not save tasks"
- Corrupted data: Display "Error: Tasks file is corrupted" and initialize empty list

### Command Errors
- Unrecognized command: Display "Unknown command. Type 'help' for available commands"
- Missing arguments: Display specific error for each command

## Testing Strategy

### Unit Testing Framework
JUnit 4 will be used for unit testing, as it is compatible with Java 5.0.

### Property-Based Testing Framework
QuickCheck-style testing will be implemented using junit-quickcheck library for property-based tests. Each property test will run a minimum of 100 iterations.

### Test Categories

#### Unit Tests
- TodoItem: Constructor, getters, setters
- TodoSerializer: Individual item serialization/deserialization
- TodoService: Input validation, business logic
- TodoCLI: Command parsing, output formatting

#### Property-Based Tests
Each correctness property will be implemented as a property-based test:

1. **Property 1 Test**: Generate random valid descriptions, verify list growth and unique IDs
2. **Property 2 Test**: Generate whitespace-only strings, verify rejection
3. **Property 3 Test**: Generate random TodoItem lists, verify round-trip equality
4. **Property 4 Test**: Perform random operations, verify storage matches in-memory state
5. **Property 5 Test**: Generate tasks, mark complete, verify status change
6. **Property 6 Test**: Generate tasks, delete random ones, verify removal
7. **Property 7 Test**: Generate non-existent IDs, verify error handling
8. **Property 8 Test**: Generate tasks, verify display contains all fields
9. **Property 9 Test**: Generate invalid command strings, verify error response

### Test Annotations
Each property-based test will be tagged with:
```java
// **Feature: java-todo-app, Property {number}: {property_text}**
```

### Integration Tests
- End-to-end workflow: Add → View → Complete → Delete → Verify persistence
- Application startup with existing data file
- Application startup with missing/corrupted data file
