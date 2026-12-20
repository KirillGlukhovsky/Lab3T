package furniture;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class ParallelFileWorker {

    public static class ReadResult {
        private final List<FurnitureSet> xmlItems;
        private final List<FurnitureSet> jsonItems;
        private final String xmlThreadName;
        private final String jsonThreadName;

        public ReadResult(List<FurnitureSet> xmlItems, List<FurnitureSet> jsonItems,
                          String xmlThreadName, String jsonThreadName) {
            this.xmlItems = xmlItems;
            this.jsonItems = jsonItems;
            this.xmlThreadName = xmlThreadName;
            this.jsonThreadName = jsonThreadName;
        }

        public List<FurnitureSet> getXmlItems() {
            return xmlItems;
        }

        public List<FurnitureSet> getJsonItems() {
            return jsonItems;
        }

        public String getXmlThreadName() {
            return xmlThreadName;
        }

        public String getJsonThreadName() {
            return jsonThreadName;
        }
    }

    public static void writeXmlAndJson(String xmlPath, String jsonPath, Collection<FurnitureSet> items) throws Exception {
        List<FurnitureSet> snapshot = new ArrayList<>(items);
        AtomicReference<Exception> xmlError = new AtomicReference<>();
        AtomicReference<Exception> jsonError = new AtomicReference<>();

        Thread xmlThread = new Thread(() -> {
            try {
                XmlFile.write(xmlPath, snapshot);
            } catch (Exception e) {
                xmlError.set(e);
            }
        }, "xml-writer-thread");

        Thread jsonThread = new Thread(() -> {
            try {
                JsonFile.write(jsonPath, snapshot);
            } catch (Exception e) {
                jsonError.set(e);
            }
        }, "json-writer-thread");

        xmlThread.start();
        jsonThread.start();
        xmlThread.join();
        jsonThread.join();

        if (xmlError.get() != null) {
            throw xmlError.get();
        }
        if (jsonError.get() != null) {
            throw jsonError.get();
        }
    }

    public static ReadResult readXmlAndJson(String xmlPath, String jsonPath) throws Exception {
        AtomicReference<List<FurnitureSet>> xmlItems = new AtomicReference<>(new ArrayList<>());
        AtomicReference<List<FurnitureSet>> jsonItems = new AtomicReference<>(new ArrayList<>());
        AtomicReference<Exception> xmlError = new AtomicReference<>();
        AtomicReference<Exception> jsonError = new AtomicReference<>();

        Thread xmlThread = new Thread(() -> {
            try {
                xmlItems.set(XmlFile.read(xmlPath));
            } catch (Exception e) {
                xmlError.set(e);
            }
        }, "xml-reader-thread");

        Thread jsonThread = new Thread(() -> {
            try {
                jsonItems.set(JsonFile.read(jsonPath));
            } catch (Exception e) {
                jsonError.set(e);
            }
        }, "json-reader-thread");

        xmlThread.start();
        jsonThread.start();
        xmlThread.join();
        jsonThread.join();

        if (xmlError.get() != null) {
            throw xmlError.get();
        }
        if (jsonError.get() != null) {
            throw jsonError.get();
        }
        return new ReadResult(xmlItems.get(), jsonItems.get(), xmlThread.getName(), jsonThread.getName());
    }
}