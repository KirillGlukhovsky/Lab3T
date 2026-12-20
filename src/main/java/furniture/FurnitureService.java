package furniture;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class FurnitureService {
    public static final String TXT_FILE = "data.txt";

    private final DataFileConnection connection;
    private final String txtFile;
    private final ListStorage list = new ListStorage();
    private final MapStorage map = new MapStorage();

    public FurnitureService() {
        this.connection = DataFileConnection.getInstance();
        this.txtFile = null;
    }

    public FurnitureService(String txtFile) {
        this.connection = null;
        this.txtFile = txtFile;
    }

    public ListStorage getList() {
        return list;
    }

    public MapStorage getMap() {
        return map;
    }

    public void loadFromTxt() throws IOException {
        List<FurnitureSet> loaded = connection != null ? connection.readAll() : TxtFileReader.read(txtFile);
        fill(loaded);
    }

    public void saveToTxt() throws IOException {
        if (connection != null) {
            connection.writeAll(list.getAll());
        } else {
            TxtFileWriter.write(txtFile, list.getAll());
        }
    }

    public void replaceAll(List<FurnitureSet> items) throws IOException {
        fill(items);
        saveToTxt();
    }

    public void add(FurnitureSet set) throws IOException {
        if (map.contains(set.getId())) {
            throw new IllegalArgumentException("объект с id " + set.getId() + " уже существует");
        }
        list.add(set);
        map.add(set);
        saveToTxt();
    }

    public void update(FurnitureSet set) throws IOException {
        if (!map.contains(set.getId())) {
            throw new IllegalArgumentException("объект с id " + set.getId() + " не найден");
        }
        list.update(set);
        map.update(set);
        saveToTxt();
    }

    public boolean delete(int id) throws IOException {
        boolean removed = map.remove(id);
        list.remove(id);
        if (removed) {
            saveToTxt();
        }
        return removed;
    }

    public List<FurnitureSet> sorted(int field) {
        List<FurnitureSet> result = new ArrayList<>(list.getAll());
        Comparator<FurnitureSet> comparator;
        switch (field) {
            case 1:
                comparator = (a, b) -> a.getType().compareToIgnoreCase(b.getType());
                break;
            case 2:
                comparator = (a, b) -> a.getModel().compareToIgnoreCase(b.getModel());
                break;
            case 3:
                comparator = (a, b) -> Double.compare(a.getPrice(), b.getPrice());
                break;
            case 4:
                comparator = (a, b) -> a.getReleaseDate().compareTo(b.getReleaseDate());
                break;
            case 5:
                comparator = (a, b) -> Integer.compare(a.getId(), b.getId());
                break;
            default:
                throw new IllegalArgumentException("нет такого поля сортировки: " + field);
        }
        Collections.sort(result, comparator);
        return result;
    }

    private void fill(List<FurnitureSet> items) {
        list.clear();
        map.clear();
        for (FurnitureSet s : items) {
            if (map.contains(s.getId())) {
                ErrorLog.write("Повторяющийся id " + s.getId() + ", объект пропущен: " + s);
                continue;
            }
            list.add(s);
            map.add(s);
        }
    }
}