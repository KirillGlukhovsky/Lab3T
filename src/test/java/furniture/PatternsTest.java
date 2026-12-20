package furniture;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.nio.file.Path;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class PatternsTest {

    @Test
    void singletonReturnsSameInstanceAndHasPrivateConstructor() {
        DataFileConnection first = DataFileConnection.getInstance();
        DataFileConnection second = DataFileConnection.getInstance();

        assertNotNull(first);
        assertSame(first, second);

        Constructor<?>[] constructors = DataFileConnection.class.getDeclaredConstructors();
        assertEquals(1, constructors.length);
        assertTrue(Modifier.isPrivate(constructors[0].getModifiers()));
    }

    @Test
    void singletonReadsAndWritesDataFile(@TempDir Path tempDir) throws Exception {
        DataFileConnection conn = DataFileConnection.getInstance();
        String previousPath = conn.getFilePath();
        assertEquals(FurnitureService.TXT_FILE, previousPath);

        try {
            Path tempFile = tempDir.resolve("singleton_data.txt");
            conn.setFilePath(tempFile.toString());

            FurnitureSetBuilder builder = new StandardFurnitureSetBuilder();
            FurnitureSet set = new FurnitureDirector()
                    .constructLivingRoom(builder, 10, Validator.parseDate("2024-08-01"));

            conn.writeAll(List.of(set));
            List<FurnitureSet> loaded = conn.readAll();

            assertEquals(1, loaded.size());
            assertEquals(10, loaded.get(0).getId());
            assertEquals("Милан", loaded.get(0).getModel());
        } finally {
            conn.setFilePath(previousPath);
        }
    }

    @Test
    void singletonRejectsEmptyFilePath() {
        DataFileConnection conn = DataFileConnection.getInstance();
        assertThrows(IllegalArgumentException.class, () -> conn.setFilePath("   "));
        assertThrows(IllegalArgumentException.class, () -> conn.setFilePath(null));
    }

    @Test
    void standardBuilderAssemblesValidFurnitureSetAndResets() {
        FurnitureSetBuilder builder = new StandardFurnitureSetBuilder();
        Date date = Validator.parseDate("2024-05-12");

        builder.setId(1);
        builder.setType("Кабинет");
        builder.setModel("Берлин");
        builder.setMaterial("Ясень");
        builder.setPiecesCount(3);
        builder.setPrice(27000.0);
        builder.setReleaseDate(date);
        FurnitureSet first = builder.getResult();

        assertEquals(1, first.getId());
        assertEquals("Кабинет", first.getType());
        assertEquals("Берлин", first.getModel());
        assertEquals(3, first.getPiecesCount());

        assertThrows(IllegalArgumentException.class, builder::getResult);
    }

    @Test
    void directorConstructsStandardPresets() {
        FurnitureDirector director = new FurnitureDirector();
        FurnitureSetBuilder builder = new StandardFurnitureSetBuilder();
        Date date = Validator.parseDate("2024-09-10");

        FurnitureSet living = director.constructLivingRoom(builder, 1, date);
        FurnitureSet bedroom = director.constructBedroom(builder, 2, date);
        FurnitureSet kitchen = director.constructKitchen(builder, 3, date);

        assertEquals("Гостиная", living.getType());
        assertEquals(45000.0, living.getPrice(), 0.001);
        assertEquals("Спальня", bedroom.getType());
        assertEquals("Верона", bedroom.getModel());
        assertEquals("Кухня", kitchen.getType());
        assertEquals(6, kitchen.getPiecesCount());
    }

    @Test
    void directorWithPremiumBuilderUpgradesProduct() {
        FurnitureDirector director = new FurnitureDirector();
        FurnitureSetBuilder premium = new PremiumFurnitureSetBuilder();
        Date date = Validator.parseDate("2024-09-10");

        FurnitureSet living = director.constructLivingRoom(premium, 5, date);

        assertEquals(5, living.getId());
        assertEquals("Дуб (Премиум)", living.getMaterial());
        assertEquals(6, living.getPiecesCount());
        assertEquals(54000.0, living.getPrice(), 0.001);
    }
}