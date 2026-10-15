package furniture;

import java.util.Collection;

public abstract class Storage {
    public abstract void add(FurnitureSet set);

    public abstract void update(FurnitureSet set);

    public abstract boolean remove(int id);

    public abstract FurnitureSet get(int id);

    public abstract Collection<FurnitureSet> getAll();

    public abstract void clear();

    public boolean contains(int id) {
        return get(id) != null;
    }
}
