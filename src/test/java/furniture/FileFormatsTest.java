package furniture;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class FileFormatsTest {

    private List<FurnitureSet> sampleList() {
        return List.of(
                new FurnitureSet(1, "Гостиная", "Милан", "Дуб", 5, 45000.0, Validator.parseDate("2024-03-15")),
                new FurnitureSet(2, "Спальня", "Верона", "Бук", 4, 38500.5, Validator.parseDate("2023-11-02"))
        );
    }

    @Test
    void txtWriteAndReadRoundTrip(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("test.txt");
        TxtFileWriter.write(file.toString(), sampleList());

        List<FurnitureSet> read = TxtFileReader.read(file.toString());
        assertEquals(2, read.size());
        assertEquals("Милан", read.get(0).getModel());
        assertEquals(38500.5, read.get(1).getPrice(), 0.001);
        assertEquals("2023-11-02", Validator.formatDate(read.get(1).getReleaseDate()));
    }

    @Test
    void txtReadSkipsMalformedLinesAndMissingFile(@TempDir Path tempDir) throws Exception {
        assertTrue(TxtFileReader.read(tempDir.resolve("missing.txt").toString()).isEmpty());

        Path file = tempDir.resolve("bad.txt");
        Files.writeString(file,
                "1;Гостиная;Милан;Дуб;5;45000.0;2024-03-15\n"
                        + "\n"
                        + "4;Детская;Радуга;Сосна;4;много;2024-01-10\n"
                        + "5;Кухня;Прованс;МДФ;6;52000.0;2024-13-45\n",
                StandardCharsets.UTF_8);

        List<FurnitureSet> read = TxtFileReader.read(file.toString());
        assertEquals(1, read.size());
        assertEquals(1, read.get(0).getId());
    }

    @Test
    void xmlWriteAndReadRoundTrip(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("data.xml");
        XmlFile.write(file.toString(), sampleList());

        List<FurnitureSet> read = XmlFile.read(file.toString());
        assertEquals(2, read.size());
        assertEquals("Гостиная", read.get(0).getType());
        assertEquals("Верона", read.get(1).getModel());
        assertEquals("2024-03-15", Validator.formatDate(read.get(0).getReleaseDate()));
    }

    @Test
    void xmlReadSkipsInvalidElements(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("bad.xml");
        String xml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <furnitureSets>
                    <furnitureSet id="1">
                        <type>Гостиная</type>
                        <model>Милан</model>
                        <material>Дуб</material>
                        <piecesCount>5</piecesCount>
                        <price>45000.0</price>
                        <releaseDate>2024-03-15</releaseDate>
                    </furnitureSet>
                    <furnitureSet id="-3">
                        <type>Спальня</type>
                        <model>Верона</model>
                        <material>Бук</material>
                        <piecesCount>4</piecesCount>
                        <price>38500.0</price>
                        <releaseDate>2023-11-02</releaseDate>
                    </furnitureSet>
                    <furnitureSet id="2">
                        <type>Кухня</type>
                        <model>Прованс</model>
                        <material>МДФ</material>
                        <piecesCount>6</piecesCount>
                        <price>52000.0</price>
                        <releaseDate>2024-13-45</releaseDate>
                    </furnitureSet>
                </furnitureSets>
                """;
        Files.writeString(file, xml, StandardCharsets.UTF_8);

        List<FurnitureSet> read = XmlFile.read(file.toString());
        assertEquals(1, read.size());
        assertEquals(1, read.get(0).getId());
    }

    @Test
    void jsonWriteAndReadRoundTrip(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("data.json");
        JsonFile.write(file.toString(), sampleList());

        List<FurnitureSet> read = JsonFile.read(file.toString());
        assertEquals(2, read.size());
        assertEquals("Милан", read.get(0).getModel());
        assertEquals("2023-11-02", Validator.formatDate(read.get(1).getReleaseDate()));
    }

    @Test
    void jsonReadSkipsInvalidElementsAndBadDates(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("bad.json");
        String json = """
                [
                  {
                    "id": 1,
                    "type": "Гостиная",
                    "model": "Милан",
                    "material": "Дуб",
                    "piecesCount": 5,
                    "price": 45000.0,
                    "releaseDate": "2024-03-15"
                  },
                  {
                    "id": 2,
                    "type": "Кухня",
                    "model": "Прованс",
                    "material": "МДФ",
                    "piecesCount": 6,
                    "price": 52000.0,
                    "releaseDate": "2024-13-45"
                  },
                  {
                    "id": 3,
                    "type": "Детская",
                    "model": "Радуга",
                    "material": "Сосна",
                    "piecesCount": 4,
                    "price": -100.0,
                    "releaseDate": "2024-01-10"
                  }
                ]
                """;
        Files.writeString(file, json, StandardCharsets.UTF_8);

        List<FurnitureSet> read = JsonFile.read(file.toString());
        assertEquals(1, read.size());
        assertEquals(1, read.get(0).getId());
    }
}