package furniture;

import java.util.Date;

public abstract class FurnitureSetBuilder {
    public abstract void reset();

    public abstract void setId(int id);

    public abstract void setType(String type);

    public abstract void setModel(String model);

    public abstract void setMaterial(String material);

    public abstract void setPiecesCount(int piecesCount);

    public abstract void setPrice(double price);

    public abstract void setReleaseDate(Date releaseDate);

    public abstract FurnitureSet getResult();
}