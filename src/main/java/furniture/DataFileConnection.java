package furniture;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

public class DataFileConnection {
    private static volatile DataFileConnection instance;
    private String filePath;

    private DataFileConnection() {
        this.filePath = FurnitureService.TXT_FILE;
    }

    public static DataFileConnection getInstance() {
        if (instance == null) {
            synchronized (DataFileConnection.class) {
                if (instance == null) {
                    instance = new DataFileConnection();
                }
            }
        }
        return instance;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("путь к файлу не должен быть пустым");
        }
        this.filePath = filePath.trim();
    }

    public List<FurnitureSet> readAll() throws IOException {
        return TxtFileReader.read(filePath);
    }

    public void writeAll(Collection<FurnitureSet> items) throws IOException {
        TxtFileWriter.write(filePath, items);
    }
}