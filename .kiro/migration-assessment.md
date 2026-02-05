# Migration Assessment: Java 8 to Java 11

## Summary
Migration of the Todo application from Java 8 to Java 11. The codebase already uses modern Java 8 idioms (streams, Optional, NIO Files API), so this migration focuses on:
1. Updating compiler/runtime version to Java 11
2. Applying Java 9-11 language enhancements where beneficial
3. Updating dependencies for Java 11 compatibility

## Current State
- Compiler source/target: 1.8
- Already uses: Streams, Optional, NIO Files API, Lambda expressions, Method references
- Test framework: JUnit 4.13.2 with junit-quickcheck 0.9.1

## Files to be Modified

| File | Changes | Risk |
|------|---------|------|
| `pom.xml` | Update compiler source/target to 11, update plugin versions | Low |
| `src/main/java/todo/TodoService.java` | Use `Optional.isEmpty()` instead of `!isPresent()` | Low |
| `src/main/java/todo/TodoSerializer.java` | Use `String.isBlank()` instead of `trim().isEmpty()`, use `var` for local variables | Low |
| `src/main/java/todo/TodoCLI.java` | Use `String.isBlank()` | Low |
| `src/main/java/todo/FileStorage.java` | Use `Files.readString()`/`Files.writeString()` (Java 11) | Low |

## Java 11 Enhancements to Apply

### 1. String API Improvements (Java 11)
- `String.isBlank()` - replaces `str.trim().isEmpty()`
- `String.strip()` - Unicode-aware trim
- `String.lines()` - split string into stream of lines

### 2. Optional Improvements (Java 11)
- `Optional.isEmpty()` - cleaner than `!isPresent()`

### 3. Files API Improvements (Java 11)
- `Files.readString(Path)` - simpler file reading
- `Files.writeString(Path, String)` - simpler file writing

### 4. Local Variable Type Inference (Java 10)
- `var` keyword for local variables with initializers

### 5. Collection Factory Methods (Java 9)
- `List.of()`, `Set.of()`, `Map.of()` for immutable collections

## Dependency Changes

### pom.xml Updates
```xml
<!-- Update compiler version -->
<maven.compiler.source>11</maven.compiler.source>
<maven.compiler.target>11</maven.compiler.target>

<!-- Or use release flag (preferred for Java 9+) -->
<maven.compiler.release>11</maven.compiler.release>

<!-- Update maven-compiler-plugin -->
<version>3.11.0</version>
```

### Dependencies Status
- JUnit 4.13.2: Compatible with Java 11 ✓
- junit-quickcheck 0.9.1: Compatible with Java 11 ✓

## Risk Assessment

### Low Risk
- Compiler version update (straightforward)
- `String.isBlank()` replacement (same semantics for ASCII)
- `Optional.isEmpty()` (exact inverse of `isPresent()`)
- `Files.readString()`/`writeString()` (same behavior, cleaner API)
- `var` keyword (no runtime change, just syntax)

### Medium Risk
- None identified

### High Risk
- None identified

## Testing Impact
- All existing tests should pass without modification
- No API changes that affect test assertions
- Property-based tests will continue to work

## Rollback Plan
1. Revert pom.xml compiler settings to 1.8
2. Revert any Java 11 API usage (isBlank, isEmpty, readString, etc.)
3. All changes are backward-compatible patterns, easy to revert

## Migration Checklist
- [x] Create migration branch (`migration/java8-to-java11`)
- [x] Update pom.xml compiler version to 11 (using `release` flag)
- [x] Update maven-compiler-plugin version to 3.11.0
- [x] Replace `!optional.isPresent()` with `optional.isEmpty()`
- [x] Replace `str.trim().isEmpty()` with `str.isBlank()`
- [x] Update FileStorage to use `Files.readString()`/`writeString()`
- [x] Run full test suite - **All tests passing**

## Migration Complete
Completed on: November 25, 2025
