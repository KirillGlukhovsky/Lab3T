package furniture;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class TxtFileReader {
    public static List<FurnitureSet> read(String path) throws IOException {
        List<FurnitureSet> result = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) {
            return result;
        }
        List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.trim().isEmpty()) {
                continue;
            }
            try {
                result.add(Validator.parseFields(line.split(";", -1)));
            } catch (IllegalArgumentException e) {
                ErrorLog.write("Файл " + path + ", строка " + (i + 1) + " пропущена (" + e.getMessage() + "): " + line);
            }
        }
        return result;
    }
}
