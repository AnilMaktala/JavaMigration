# Migration Assessment: Java 5 to Java 8

## Summary
Migration of 8 main source files and 6 test files from Java 5 patterns to Java 8+ idioms. The pom.xml already has Java 8 compiler settings, so the focus is on modernizing the code patterns.

## Files to be Modified

| File | Changes | Risk |
|------|---------|------|
| `src/main/java/todo/FileStorage.java` | Try-with-resources, NIO Files API | Low |
| `src/main/java/todo/FileTodoRepository.java` | Diamond operator, Streams, Optional | Medium |
| `src/main/java/todo/TodoService.java` | Optional returns, Streams | Medium |
| `src/main/java/todo/TodoRepository.java` | Optional return types in interface | Medium |
| `src/main/java/todo/TodoSerializer.java` | Diamond operator, Streams, String.join | Medium |
| `src/main/java/todo/TodoCLI.java` | Diamond operator, enhanced for-each | Low |
| `src/main/java/todo/TodoItem.java` | Objects.equals/hash, @Override annotations | Low |
| `src/main/java/todo/Main.java` | No changes needed | None |

### Test Files (may need updates for Optional handling)
| File | Changes | Risk |
|------|---------|------|
| `src/test/java/todo/TodoServicePropertyTest.java` | Optional assertions | Low |
| `src/test/java/todo/TodoRepositoryPropertyTest.java` | Optional assertions | Low |
| `src/test/java/todo/TodoSerializerPropertyTest.java` | Diamond operator | Low |
| `src/test/java/todo/TodoItemPropertyTest.java` | Diamond operator | Low |
| `src/test/java/todo/TodoCLIPropertyTest.java` | No changes needed | None |
| `src/test/java/todo/FileStorageTest.java` | No changes needed | None |

## Dependency Changes
- `pom.xml`: Already configured for Java 1.8 - no changes needed

## Detailed Changes by File

### FileStorage.java
- Replace try-finally with try-with-resources for BufferedReader/BufferedWriter
- Use NIO Files API (Files.readAllBytes, Files.write) for simpler I/O
- Use StandardCharsets.UTF_8

### FileTodoRepository.java
- Diamond operator: `new ArrayList<TodoItem>()` → `new ArrayList<>()`
- Stream for finding max ID: indexed loop → `items.stream().mapToInt().max()`
- Stream for findById: indexed loop → `items.stream().filter().findFirst()`
- Return Optional from findById

### TodoService.java
- Return Optional from getTask() and findById() calls
- Use Optional.map() for null-safe operations
- Use String.isEmpty() instead of length() > 0

### TodoRepository.java (Interface)
- Change `TodoItem findById(int id)` to `Optional<TodoItem> findById(int id)`

### TodoSerializer.java
- Diamond operator for ArrayList
- Stream for serialize: StringBuilder loop → Collectors.joining
- Stream for deserialize: indexed loop → Arrays.stream().filter().map()

### TodoCLI.java
- Diamond operator (if any)
- Enhanced for-each for list iteration
- Handle Optional returns from service

### TodoItem.java
- Add @Override annotations to equals, hashCode, toString
- Use Objects.equals() and Objects.hash() for cleaner implementation

## Risk Assessment

### Low Risk
- Diamond operator changes (purely syntactic)
- Try-with-resources (same behavior, cleaner code)
- @Override annotations (compile-time only)
- NIO Files API (well-tested replacement)

### Medium Risk
- Stream conversions (must preserve iteration order and behavior)
- Optional return types (requires updates to callers)
- Interface changes (TodoRepository.findById)

### High Risk
- None identified

## Testing Impact

1. **TodoServicePropertyTest.java**: Tests using `assertNull()` for `getTask()` will need to use `assertFalse(optional.isPresent())` or `assertTrue(optional.isEmpty())`

2. **TodoRepositoryPropertyTest.java**: Tests using `findById()` will need Optional handling

3. **Other tests**: Primarily need diamond operator updates for consistency

## Rollback Plan

1. Create migration branch before starting: `git checkout -b migration/java5-to-java8`
2. Commit after each logical change group
3. If issues arise:
   - Revert specific commits if isolated
   - Or `git checkout main` to abandon migration branch entirely
4. Run full test suite after each change to catch regressions early

## Migration Order (Recommended)

1. **Phase 1 - Low Risk**: Diamond operator, @Override annotations
2. **Phase 2 - Low Risk**: Try-with-resources in FileStorage
3. **Phase 3 - Medium Risk**: NIO Files API in FileStorage
4. **Phase 4 - Medium Risk**: Streams in TodoSerializer
5. **Phase 5 - Medium Risk**: Optional in TodoRepository interface + FileTodoRepository
6. **Phase 6 - Medium Risk**: Update TodoService and TodoCLI for Optional
7. **Phase 7**: Update tests for Optional assertions
8. **Final**: Run full test suite, verify all functionality

## Estimated Effort
- Code changes: ~1-2 hours
- Testing and verification: ~30 minutes
- Total: ~2 hours
