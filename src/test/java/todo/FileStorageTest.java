package todo;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Unit tests for FileStorage.
 * **Validates: Requirements 5.1, 5.2**
 */
public class FileStorageTest {
    
    private static final String TEST_FILE = "test_todos.txt";
    private FileStorage storage;
    
    @Before
    public void setUp() {
        storage = new FileStorage(TEST_FILE);
        // Clean up any existing test file
        new File(TEST_FILE).delete();
    }
    
    @After
    public void tearDown() {
        // Clean up test file
        new File(TEST_FILE).delete();
    }
    
    @Test
    public void testWriteAndRead() throws IOException {
        String content = "1|Buy groceries|false\n2|Finish report|true";
        
        storage.write(content);
        String readContent = storage.read();
        
        assertEquals("Content should match after write and read", content, readContent);
    }
    
    @Test
    public void testExists() throws IOException {
        assertFalse("File should not exist initially", storage.exists());
        
        storage.write("test content");
        
        assertTrue("File should exist after write", storage.exists());
    }
    
    @Test
    public void testReadNonExistentFile() throws IOException {
        String content = storage.read();
        
        assertEquals("Reading non-existent file should return empty string", "", content);
    }
    
    @Test
    public void testDelete() throws IOException {
        storage.write("test content");
        assertTrue("File should exist after write", storage.exists());
        
        boolean deleted = storage.delete();
        
        assertTrue("Delete should return true", deleted);
        assertFalse("File should not exist after delete", storage.exists());
    }
    
    @Test
    public void testWriteEmptyContent() throws IOException {
        storage.write("");
        
        assertTrue("File should exist after writing empty content", storage.exists());
        assertEquals("Content should be empty", "", storage.read());
    }
    
    @Test
    public void testWriteMultipleLines() throws IOException {
        String content = "line1\nline2\nline3";
        
        storage.write(content);
        String readContent = storage.read();
        
        assertEquals("Multi-line content should be preserved", content, readContent);
    }
    
    @Test
    public void testOverwriteExistingFile() throws IOException {
        storage.write("original content");
        storage.write("new content");
        
        String readContent = storage.read();
        
        assertEquals("Content should be overwritten", "new content", readContent);
    }
}
