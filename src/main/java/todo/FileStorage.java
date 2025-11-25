package todo;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * File-based storage for persisting todo data.
 */
public class FileStorage {
    
    private static final String DEFAULT_FILE_PATH = "todos.txt";
    private String filePath;
    
    public FileStorage() {
        this.filePath = DEFAULT_FILE_PATH;
    }
    
    public FileStorage(String filePath) {
        this.filePath = filePath;
    }
    
    /**
     * Write content to the storage file.
     * @param content the content to write
     * @throws IOException if writing fails
     */
    public void write(String content) throws IOException {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(filePath));
            writer.write(content);
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    // Ignore close exception
                }
            }
        }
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
        
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(filePath));
            StringBuilder content = new StringBuilder();
            String line;
            boolean firstLine = true;
            
            while ((line = reader.readLine()) != null) {
                if (!firstLine) {
                    content.append("\n");
                }
                content.append(line);
                firstLine = false;
            }
            return content.toString();
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    // Ignore close exception
                }
            }
        }
    }
    
    /**
     * Check if the storage file exists.
     * @return true if the file exists, false otherwise
     */
    public boolean exists() {
        File file = new File(filePath);
        return file.exists();
    }
    
    /**
     * Delete the storage file.
     * @return true if deletion was successful, false otherwise
     */
    public boolean delete() {
        File file = new File(filePath);
        return file.delete();
    }
    
    /**
     * Get the file path.
     * @return the file path
     */
    public String getFilePath() {
        return filePath;
    }
}
