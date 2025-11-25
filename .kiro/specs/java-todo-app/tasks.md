# Implementation Plan

- [x] 1. Set up project structure and build configuration
  - Create directory structure: `src/main/java/todo`, `src/test/java/todo`
  - Create build script or compile instructions for Java 5.0
  - Set up JUnit 4 dependency for testing
  - _Requirements: 6.1_

- [x] 2. Implement TodoItem domain model
  - [x] 2.1 Create TodoItem class with id, description, and completed fields
    - Implement constructor, getters, and setters
    - Implement equals() and hashCode() for comparison in tests
    - _Requirements: 1.1, 1.3_
  - [x] 2.2 Write property test for TodoItem creation
    - **Property 1: Adding a task grows the task list**
    - **Validates: Requirements 1.1, 1.3**

- [x] 3. Implement TodoSerializer for persistence format
  - [x] 3.1 Create TodoSerializer class with serialize/deserialize methods
    - Implement serializeItem() to convert TodoItem to pipe-delimited string
    - Implement deserializeItem() to parse pipe-delimited string to TodoItem
    - Implement serialize() for list of items
    - Implement deserialize() for full file content
    - Handle edge cases: empty content, malformed lines
    - _Requirements: 5.3, 5.4_
  - [x] 3.2 Write property test for serialization round-trip
    - **Property 3: Serialization round-trip consistency**
    - **Validates: Requirements 5.3, 5.4**

- [x] 4. Implement FileStorage for file operations
  - [x] 4.1 Create FileStorage class with read/write/exists methods
    - Implement write() to save content to todos.txt
    - Implement read() to load content from todos.txt
    - Implement exists() to check if file exists
    - Handle IOException gracefully
    - _Requirements: 5.1, 5.2, 5.5_
  - [x] 4.2 Write unit tests for FileStorage
    - Test file creation, reading, writing
    - Test handling of missing file
    - _Requirements: 5.1, 5.2_

- [x] 5. Implement TodoRepository for data access
  - [x] 5.1 Create TodoRepository interface and FileTodoRepository implementation
    - Implement findAll() to return all tasks
    - Implement findById() to find task by ID
    - Implement save() to add/update a task
    - Implement delete() to remove a task by ID
    - Implement saveAll() to persist all tasks
    - Implement getNextId() for unique ID generation
    - Wire FileStorage and TodoSerializer
    - _Requirements: 1.4, 3.3, 4.3, 5.1_
  - [x] 5.2 Write property test for persistence consistency
    - **Property 4: Persistence consistency after operations**
    - **Validates: Requirements 1.4, 3.3, 4.3**

- [x] 6. Checkpoint - Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [x] 7. Implement TodoService business logic
  - [x] 7.1 Create TodoService class with core operations
    - Implement addTask() with description validation
    - Implement getAllTasks() to retrieve all tasks
    - Implement markComplete() to update task status
    - Implement deleteTask() to remove a task
    - Validate empty/whitespace descriptions
    - _Requirements: 1.1, 1.2, 2.1, 3.1, 4.1_
  - [x] 7.2 Write property test for whitespace rejection
    - **Property 2: Whitespace-only descriptions are rejected**
    - **Validates: Requirements 1.2**
  - [x] 7.3 Write property test for mark complete
    - **Property 5: Mark complete updates status**
    - **Validates: Requirements 3.1**
  - [x] 7.4 Write property test for delete operation
    - **Property 6: Delete removes task from list**
    - **Validates: Requirements 4.1**
  - [x] 7.5 Write property test for non-existent item operations
    - **Property 7: Operations on non-existent items return error**
    - **Validates: Requirements 3.2, 4.2**

- [x] 8. Implement TodoCLI user interface
  - [x] 8.1 Create TodoCLI class with command handling
    - Implement run() main loop
    - Implement displayMenu() to show available commands
    - Implement handleCommand() to parse and execute commands
    - Implement formatTask() to display a single task
    - Support commands: add, list, complete, delete, help, exit
    - _Requirements: 6.1, 6.2, 6.3_
  - [x] 8.2 Write property test for display formatting
    - **Property 8: Display contains all task information**
    - **Validates: Requirements 2.1, 2.2**
  - [x] 8.3 Write property test for invalid command handling
    - **Property 9: Invalid commands are rejected**
    - **Validates: Requirements 6.2**

- [x] 9. Create main application entry point
  - [x] 9.1 Create Main class with main() method
    - Wire all components together
    - Initialize TodoCLI and start the application
    - _Requirements: 6.1_

- [x] 10. Final Checkpoint - Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.
