---
inclusion: fileMatch
fileMatchPattern: "**/*.java"
---

# Java 5 to Java 8+ Migration Guidelines

This steering document provides guidelines for migrating Java 5 style code to modern Java 8+ idioms.

## Core Principles

1. Create a new migration branch before starting (e.g., `migration/java5-to-java8`)
2. **Create an assessment document before making any code changes** (see Assessment Document section below)
3. **Wait for user review and explicit permission before proceeding with code changes**
4. Migrate incrementally - one pattern at a time
5. Run tests after each change
6. Preserve existing behavior exactly
7. Prefer readability over cleverness

## Assessment Document (Required Before Migration)

Before making any code changes, create an assessment document at `.kiro/migration-assessment.md` that includes:

### Required Sections

1. **Summary**: Brief overview of the migration scope
2. **Files to be Modified**: List all Java files that will be changed with a brief description of changes
3. **Dependency Changes**: Any updates to `pom.xml` (compiler version, new dependencies, etc.)
4. **Risk Assessment**: Categorize changes by risk level (Low/Medium/High)
5. **Testing Impact**: Which tests may need updates
6. **Rollback Plan**: How to revert if issues arise

### Example Assessment Format

```markdown
# Migration Assessment: Java 5 to Java 8

## Summary
Migration of [X] files from Java 5 patterns to Java 8+ idioms.

## Files to be Modified
| File | Changes | Risk |
|------|---------|------|
| `src/main/java/todo/TodoService.java` | Streams, Optional | Medium |
| `src/main/java/todo/FileStorage.java` | Try-with-resources, NIO | Low |

## Dependency Changes
- `pom.xml`: Update maven-compiler-plugin source/target from 1.5 to 1.8

## Risk Assessment
- **Low Risk**: Diamond operator, try-with-resources
- **Medium Risk**: Stream conversions, Optional returns
- **High Risk**: None identified

## Testing Impact
- Tests using null checks may need Optional assertions

## Rollback Plan
- Revert to previous commit on migration branch
- Or merge main back if needed
```

### Workflow

1. Analyze the codebase
2. Generate the assessment document
3. **Present the assessment to the user and ask for explicit permission to proceed**
4. Only after user approval, begin making code changes
5. Follow the incremental migration approach

## Branch Strategy

Always create a dedicated migration branch when migrating from one Java version to another:

```bash
# Create and switch to migration branch
git checkout -b migration/java5-to-java8

# After migration is complete and tested, merge to main
git checkout main
git merge migration/java5-to-java8
```

This allows for easy rollback if issues arise and keeps the main branch stable during migration.

## Migration Patterns

### 1. Diamond Operator (Low Risk)

Replace explicit type parameters with diamond operator:

```java
// Before
List<TodoItem> items = new ArrayList<TodoItem>();
Map<String, Integer> map = new HashMap<String, Integer>();

// After
List<TodoItem> items = new ArrayList<>();
Map<String, Integer> map = new HashMap<>();
```

### 2. Try-with-Resources (Low Risk)

Replace manual resource management with try-with-resources:

```java
// Before
BufferedReader reader = null;
try {
    reader = new BufferedReader(new FileReader(path));
    // use reader
} finally {
    if (reader != null) {
        try { reader.close(); } catch (IOException e) { }
    }
}

// After
try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
    // use reader
}
```

### 3. Enhanced For-Each with Streams (Medium Risk)

Replace indexed loops with streams:

```java
// Before
List<String> results = new ArrayList<String>();
for (int i = 0; i < items.size(); i++) {
    TodoItem item = items.get(i);
    if (item.isCompleted()) {
        results.add(item.getDescription());
    }
}

// After
List<String> results = items.stream()
    .filter(TodoItem::isCompleted)
    .map(TodoItem::getDescription)
    .collect(Collectors.toList());
```

### 4. Lambda Expressions (Medium Risk)

Replace anonymous inner classes with lambdas:

```java
// Before
Collections.sort(items, new Comparator<TodoItem>() {
    public int compare(TodoItem a, TodoItem b) {
        return Integer.compare(a.getId(), b.getId());
    }
});

// After
items.sort(Comparator.comparingInt(TodoItem::getId));
```

### 5. Optional for Null Safety (Medium Risk)

Replace nullable returns with Optional:

```java
// Before
public TodoItem findById(int id) {
    for (TodoItem item : items) {
        if (item.getId() == id) {
            return item;
        }
    }
    return null;
}

// After
public Optional<TodoItem> findById(int id) {
    return items.stream()
        .filter(item -> item.getId() == id)
        .findFirst();
}
```

### 6. String.join() and Collectors.joining()

Replace manual string concatenation:

```java
// Before
StringBuilder sb = new StringBuilder();
for (int i = 0; i < parts.size(); i++) {
    sb.append(parts.get(i));
    if (i < parts.size() - 1) {
        sb.append("|");
    }
}
return sb.toString();

// After
return String.join("|", parts);
// Or with streams
return parts.stream().collect(Collectors.joining("|"));
```

### 7. Files API (java.nio.file)

Replace old File API with NIO:

```java
// Before
BufferedReader reader = new BufferedReader(new FileReader(filePath));
// manual reading...

// After
String content = new String(Files.readAllBytes(Paths.get(filePath)), StandardCharsets.UTF_8);
// Or
List<String> lines = Files.readAllLines(Paths.get(filePath), StandardCharsets.UTF_8);
```

## Method Reference Patterns

Use method references where they improve readability:

| Lambda | Method Reference |
|--------|------------------|
| `x -> x.toString()` | `Object::toString` |
| `x -> this.process(x)` | `this::process` |
| `x -> System.out.println(x)` | `System.out::println` |
| `() -> new ArrayList<>()` | `ArrayList::new` |

## Stream Operations Quick Reference

| Operation | Purpose | Example |
|-----------|---------|---------|
| `filter` | Keep matching elements | `.filter(item -> item.isActive())` |
| `map` | Transform elements | `.map(TodoItem::getDescription)` |
| `flatMap` | Flatten nested collections | `.flatMap(List::stream)` |
| `findFirst` | Get first match as Optional | `.findFirst()` |
| `findAny` | Get any match as Optional | `.findAny()` |
| `anyMatch` | Check if any match | `.anyMatch(Item::isValid)` |
| `allMatch` | Check if all match | `.allMatch(Item::isValid)` |
| `noneMatch` | Check if none match | `.noneMatch(Item::isInvalid)` |
| `collect` | Gather results | `.collect(Collectors.toList())` |
| `forEach` | Side effects | `.forEach(System.out::println)` |
| `count` | Count elements | `.count()` |
| `reduce` | Combine elements | `.reduce(0, Integer::sum)` |

## Common Collectors

```java
// To List
.collect(Collectors.toList())

// To Set
.collect(Collectors.toSet())

// To Map
.collect(Collectors.toMap(Item::getId, Function.identity()))

// Joining strings
.collect(Collectors.joining(", "))

// Grouping
.collect(Collectors.groupingBy(Item::getCategory))

// Partitioning
.collect(Collectors.partitioningBy(Item::isActive))
```

## Optional Best Practices

```java
// Creating Optional
Optional.of(value)           // value must not be null
Optional.ofNullable(value)   // value can be null
Optional.empty()             // empty Optional

// Using Optional
optional.isPresent()         // check if value exists
optional.ifPresent(v -> ...) // execute if present
optional.orElse(default)     // get value or default
optional.orElseGet(() -> ..) // get value or compute default
optional.orElseThrow(() -> ..) // get value or throw
optional.map(v -> ...)       // transform if present
optional.flatMap(v -> ...)   // transform to Optional if present
optional.filter(v -> ...)    // filter value
```

## Anti-Patterns to Avoid

### Don't overuse streams for simple operations
```java
// Overkill
items.stream().forEach(item -> process(item));

// Better
items.forEach(this::process);
```

### Don't use Optional for fields or parameters
```java
// Bad
private Optional<String> name;
public void setName(Optional<String> name) { }

// Good - Optional is for return types
public Optional<String> getName() { }
```

### Don't ignore Optional
```java
// Bad
String value = optional.get(); // Can throw NoSuchElementException

// Good
String value = optional.orElse("default");
String value = optional.orElseThrow(() -> new IllegalStateException("Missing value"));
```

## Testing Considerations

- Property-based tests should continue to pass after migration
- Stream operations must preserve the same behavior as loops
- Optional changes may require test updates for null handling
- Use `assertThat(optional).isPresent()` for Optional assertions

## Migration Checklist

- [ ] Update pom.xml compiler source/target to 1.8
- [ ] Apply diamond operator throughout
- [ ] Convert try-finally to try-with-resources
- [ ] Migrate loops to streams where appropriate
- [ ] Introduce Optional for nullable returns
- [ ] Replace String concatenation with join/Collectors
- [ ] Update FileStorage to use NIO Files API
- [ ] Update tests for Optional handling
- [ ] Run full test suite
- [ ] Review for method reference opportunities
