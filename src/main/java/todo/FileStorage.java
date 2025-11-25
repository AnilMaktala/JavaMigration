package todo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * File-based storage for persisting todo data.
 */
public class FileStorage {
    
    private static final String DEFAULT_FILE_PATH = "todos.txt";
    private final Path path;
    
    public FileStorage() {
        this.path = Paths.get(DEFAULT_FILE_PATH);
    }
    
    public FileStorage(String filePath) {
        this.path = Paths.get(filePath);
    }
    
    /**
     * Write content to the storage file.
     * @param content the content to write
     * @throws IOException if writing fails
     */
    public void write(String content) throws IOException {
        Files.write(path, content.getBytes(StandardCharsets.UTF_8));
    }
    
    /**
     * Read content from the storage file.
     * @return the file content, or empty string if file doesn't exist
     * @throws IOException if reading fails (other than file not found)
     */
    public String read() throws IOException {
        if (!exists()) {
            return "";
        }
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    }
    
    /**
     * Check if the storage file exists.
     * @return true if the file exists, false otherwise
     */
    public boolean exists() {
        return Files.exists(path);
    }
    
    /**
     * Delete the storage file.
     * @return true if deletion was successful, false otherwise
     */
    public boolean delete() {
        try {
            return Files.deleteIfExists(path);
        } catch (IOException e) {
            return false;
        }
    }
    
    /**
     * Get the file path.
     * @return the file path
     */
    public String getFilePath() {
        return path.toString();
    }
}
