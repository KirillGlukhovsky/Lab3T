package furniture;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class ParallelAndGuiTest {

    private List<FurnitureSet> sampleItems() {
        return List.of(
                new FurnitureSet(1, "Гостиная", "Милан", "Дуб", 5, 45000.0, Validator.parseDate("2024-03-15")),
                new FurnitureSet(2, "Спальня", "Верона", "Бук", 4, 38500.5, Validator.parseDate("2023-11-02"))
        );
    }

    @Test
    void parallelWriteCreatesValidXmlAndJson(@TempDir Path tempDir) throws Exception {
        Path xml = tempDir.resolve("parallel.xml");
        Path json = tempDir.resolve("parallel.json");

        ParallelFileWorker.writeXmlAndJson(xml.toString(), json.toString(), sampleItems());

        List<FurnitureSet> fromXml = XmlFile.read(xml.toString());
        List<FurnitureSet> fromJson = JsonFile.read(json.toString());
        assertEquals(2, fromXml.size());
        assertEquals(2, fromJson.size());
        assertEquals("Милан", fromXml.get(0).getModel());
        assertEquals("Верона", fromJson.get(1).getModel());
    }

    @Test
    void parallelReadLoadsBothXmlAndJson(@TempDir Path tempDir) throws Exception {
        Path xml = tempDir.resolve("data.xml");
        Path json = tempDir.resolve("data.json");

        XmlFile.write(xml.toString(), List.of(sampleItems().get(0)));
        JsonFile.write(json.toString(), sampleItems());

        ParallelFileWorker.ReadResult result = ParallelFileWorker.readXmlAndJson(xml.toString(), json.toString());

        assertEquals(1, result.getXmlItems().size());
        assertEquals(2, result.getJsonItems().size());
        assertEquals("xml-reader-thread", result.getXmlThreadName());
        assertEquals("json-reader-thread", result.getJsonThreadName());
    }

    @Test
    void parallelWriteEmptyListWorks(@TempDir Path tempDir) throws Exception {
        Path xml = tempDir.resolve("empty.xml");
        Path json = tempDir.resolve("empty.json");

        ParallelFileWorker.writeXmlAndJson(xml.toString(), json.toString(), List.of());

        assertTrue(XmlFile.read(xml.toString()).isEmpty());
        assertTrue(JsonFile.read(json.toString()).isEmpty());
    }

    @Test
    void parallelReadMissingFileThrows(@TempDir Path tempDir) {
        Path missingXml = tempDir.resolve("missing.xml");
        Path missingJson = tempDir.resolve("missing.json");

        assertThrows(Exception.class,
                () -> ParallelFileWorker.readXmlAndJson(missingXml.toString(), missingJson.toString()));
    }

    @Test
    void tableModelDisplaysAndUpdatesItems() {
        FurnitureTableModel model = new FurnitureTableModel();
        assertEquals(0, model.getRowCount());
        assertEquals(7, model.getColumnCount());
        assertEquals("ID", model.getColumnName(0));
        assertFalse(model.isCellEditable(0, 0));
        assertNull(model.getItemAt(-1));

        model.setItems(sampleItems());
        assertEquals(2, model.getRowCount());
        assertEquals(1, model.getValueAt(0, 0));
        assertEquals("Гостиная", model.getValueAt(0, 1));
        assertEquals("45000.00", model.getValueAt(0, 5));
        assertEquals("2024-03-15", model.getValueAt(0, 6));
        assertEquals("Верона", model.getItemAt(1).getModel());
    }
}