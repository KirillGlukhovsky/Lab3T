package furniture;

import java.util.ArrayList;
import java.util.List;

public class ListStorage extends Storage {
    private final List<FurnitureSet> items = new ArrayList<>();

    @Override
    public void add(FurnitureSet set) {
        items.add(set);
    }

    @Override
    public void update(FurnitureSet set) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == set.getId()) {
                items.set(i, set);
                return;
            }
        }
    }

    @Override
    public boolean remove(int id) {
        return items.removeIf(s -> s.getId() == id);
    }

    @Override
    public FurnitureSet get(int id) {
        for (FurnitureSet s : items) {
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    @Override
    public List<FurnitureSet> getAll() {
        return new ArrayList<>(items);
    }

    @Override
    public void clear() {
        items.clear();
    }
}
