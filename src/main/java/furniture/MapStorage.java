package furniture;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.TreeMap;

public class MapStorage extends Storage {
    private final Map<Integer, FurnitureSet> items = new TreeMap<>();

    @Override
    public void add(FurnitureSet set) {
        items.put(set.getId(), set);
    }

    @Override
    public void update(FurnitureSet set) {
        items.put(set.getId(), set);
    }

    @Override
    public boolean remove(int id) {
        return items.remove(id) != null;
    }

    @Override
    public FurnitureSet get(int id) {
        return items.get(id);
    }

    @Override
    public Collection<FurnitureSet> getAll() {
        return new ArrayList<>(items.values());
    }

    @Override
    public void clear() {
        items.clear();
    }

    public Map<Integer, FurnitureSet> getMap() {
        return items;
    }
}
