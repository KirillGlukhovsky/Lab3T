package furniture;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StorageTest {

    private FurnitureSet sample(int id, String model) {
        return new FurnitureSet(id, "Гостиная", model, "Дуб", 4, 30000.0, Validator.parseDate("2024-05-10"));
    }

    @Test
    void furnitureSetGettersSettersAndToString() {
        FurnitureSet set = new FurnitureSet();
        Date date = Validator.parseDate("2024-03-15");
        set.setId(7);
        set.setType("Кухня");
        set.setModel("Прованс");
        set.setMaterial("МДФ");
        set.setPiecesCount(6);
        set.setPrice(52000.0);
        set.setReleaseDate(date);

        assertTrue(set instanceof Item);
        assertEquals(7, set.getId());
        assertEquals("Кухня", set.getType());
        assertEquals("Прованс", set.getModel());
        assertEquals("МДФ", set.getMaterial());
        assertEquals(6, set.getPiecesCount());
        assertEquals(52000.0, set.getPrice(), 0.001);
        assertEquals(date, set.getReleaseDate());
        assertEquals(
                "FurnitureSet{id=7, type=Кухня, model=Прованс, material=МДФ, piecesCount=6, price=52000.00, releaseDate=2024-03-15}",
                set.toString());
    }

    @Test
    void listStorageCrud() {
        ListStorage storage = new ListStorage();
        assertTrue(storage instanceof Storage);

        storage.add(sample(1, "Милан"));
        storage.add(sample(2, "Верона"));
        assertTrue(storage.contains(1));
        assertEquals("Милан", storage.get(1).getModel());
        assertEquals(2, storage.getAll().size());

        storage.update(sample(1, "Рим"));
        assertEquals("Рим", storage.get(1).getModel());

        assertTrue(storage.remove(1));
        assertFalse(storage.remove(99));
        assertNull(storage.get(1));
        assertEquals(1, storage.getAll().size());

        storage.clear();
        assertTrue(storage.getAll().isEmpty());
    }

    @Test
    void mapStorageCrudAndTreeOrder() {
        MapStorage storage = new MapStorage();
        assertTrue(storage instanceof Storage);

        storage.add(sample(10, "Берлин"));
        storage.add(sample(2, "Верона"));
        storage.add(sample(5, "Милан"));

        List<Integer> keys = new ArrayList<>(storage.getMap().keySet());
        assertEquals(List.of(2, 5, 10), keys);

        storage.update(sample(5, "Неаполь"));
        assertEquals("Неаполь", storage.get(5).getModel());

        assertTrue(storage.remove(2));
        assertFalse(storage.remove(999));
        assertFalse(storage.contains(2));

        storage.clear();
        assertTrue(storage.getAll().isEmpty());
    }
}