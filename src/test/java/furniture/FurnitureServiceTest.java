package furniture;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class FurnitureServiceTest {

    private FurnitureSet item(int id, String type, String model, double price, String date) {
        return new FurnitureSet(id, type, model, "Дуб", 4, price, Validator.parseDate(date));
    }

    @Test
    void addUpdateDeleteSynchronizesStoragesAndTxt(@TempDir Path tempDir) throws Exception {
        Path txt = tempDir.resolve("data.txt");
        FurnitureService service = new FurnitureService(txt.toString());

        service.add(item(1, "Гостиная", "Милан", 45000.0, "2024-03-15"));
        service.add(item(2, "Спальня", "Верона", 38500.5, "2023-11-02"));
        assertEquals(2, service.getList().getAll().size());
        assertEquals(2, service.getMap().getAll().size());

        service.update(item(2, "Спальня", "Верона Люкс", 41000.0, "2024-01-20"));
        assertEquals("Верона Люкс", service.getList().get(2).getModel());
        assertEquals("Верона Люкс", service.getMap().get(2).getModel());

        assertTrue(service.delete(1));
        assertFalse(service.delete(1));

        FurnitureService reloaded = new FurnitureService(txt.toString());
        reloaded.loadFromTxt();
        assertEquals(1, reloaded.getList().getAll().size());
        assertEquals("Верона Люкс", reloaded.getMap().get(2).getModel());
    }

    @Test
    void duplicateAddAndMissingUpdateThrow(@TempDir Path tempDir) throws Exception {
        Path txt = tempDir.resolve("data.txt");
        FurnitureService service = new FurnitureService(txt.toString());
        service.add(item(1, "Гостиная", "Милан", 45000.0, "2024-03-15"));

        assertThrows(IllegalArgumentException.class,
                () -> service.add(item(1, "Кухня", "Прованс", 50000.0, "2024-04-01")));
        assertThrows(IllegalArgumentException.class,
                () -> service.update(item(99, "Кухня", "Прованс", 50000.0, "2024-04-01")));
    }

    @Test
    void loadFromTxtSkipsInvalidAndDuplicateIds(@TempDir Path tempDir) throws Exception {
        Path txt = tempDir.resolve("data.txt");
        String content = String.join(System.lineSeparator(),
                "1;Гостиная;Милан;Дуб;5;45000.0;2024-03-15",
                "1;Дубль;Милан;Дуб;5;45000.0;2024-03-15",
                "4;Детская;Радуга;Сосна;4;много;2024-01-10",
                "2;Спальня;Верона;Бук;4;38500.5;2023-11-02");
        Files.writeString(txt, content, StandardCharsets.UTF_8);

        FurnitureService service = new FurnitureService(txt.toString());
        service.loadFromTxt();

        assertEquals(2, service.getList().getAll().size());
        assertEquals("Гостиная", service.getMap().get(1).getType());
        assertEquals("Спальня", service.getMap().get(2).getType());
    }

    @Test
    void sortedByAllSupportedFields(@TempDir Path tempDir) throws Exception {
        FurnitureService service = new FurnitureService(tempDir.resolve("data.txt").toString());
        service.add(item(3, "Спальня", "Верона", 38000.0, "2023-11-02"));
        service.add(item(1, "Гостиная", "Милан", 45000.0, "2024-03-15"));
        service.add(item(2, "Кабинет", "Берлин", 27000.0, "2024-06-20"));

        List<FurnitureSet> byType = service.sorted(1);
        assertEquals(List.of(1, 2, 3), byType.stream().map(FurnitureSet::getId).toList());

        List<FurnitureSet> byModel = service.sorted(2);
        assertEquals(List.of(2, 3, 1), byModel.stream().map(FurnitureSet::getId).toList());

        List<FurnitureSet> byPrice = service.sorted(3);
        assertEquals(List.of(2, 3, 1), byPrice.stream().map(FurnitureSet::getId).toList());

        List<FurnitureSet> byDate = service.sorted(4);
        assertEquals(List.of(3, 1, 2), byDate.stream().map(FurnitureSet::getId).toList());

        List<FurnitureSet> byId = service.sorted(5);
        assertEquals(List.of(1, 2, 3), byId.stream().map(FurnitureSet::getId).toList());

        assertThrows(IllegalArgumentException.class, () -> service.sorted(9));
    }
}