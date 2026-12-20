package furniture;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

public class ErrorLog {
    public static final String LOG_FILE = "errors.log";

    public static synchronized void write(String message) {
        String line = LocalDateTime.now() + " " + message;
        System.out.println(line);
        try {
            Files.write(Paths.get(LOG_FILE),
                    (line + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.out.println("Не удалось записать в лог: " + e.getMessage());
        }
    }
}