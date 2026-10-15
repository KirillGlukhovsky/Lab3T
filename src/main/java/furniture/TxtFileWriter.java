package furniture;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class TxtFileWriter {
    public static void write(String path, Collection<FurnitureSet> items) throws IOException {
        List<String> lines = new ArrayList<>();
        for (FurnitureSet s : items) {
            lines.add(String.join(";",
                    String.valueOf(s.getId()),
                    s.getType(),
                    s.getModel(),
                    s.getMaterial(),
                    String.valueOf(s.getPiecesCount()),
                    String.valueOf(s.getPrice()),
                    Validator.formatDate(s.getReleaseDate())));
        }
        Files.write(Paths.get(path), lines, StandardCharsets.UTF_8);
    }
}
