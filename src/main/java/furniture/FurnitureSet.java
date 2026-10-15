package furniture;

import java.util.Date;
import java.util.Locale;

public class FurnitureSet extends Item {
    private String type;
    private String model;
    private String material;
    private int piecesCount;
    private double price;
    private Date releaseDate;

    public FurnitureSet() {
    }

    public FurnitureSet(int id, String type, String model, String material, int piecesCount, double price, Date releaseDate) {
        this.id = id;
        this.type = type;
        this.model = model;
        this.material = material;
        this.piecesCount = piecesCount;
        this.price = price;
        this.releaseDate = releaseDate;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public int getPiecesCount() {
        return piecesCount;
    }

    public void setPiecesCount(int piecesCount) {
        this.piecesCount = piecesCount;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public Date getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(Date releaseDate) {
        this.releaseDate = releaseDate;
    }

    @Override
    public String toString() {
        return String.format(Locale.US,
                "FurnitureSet{id=%d, type=%s, model=%s, material=%s, piecesCount=%d, price=%.2f, releaseDate=%s}",
                id, type, model, material, piecesCount, price, Validator.formatDate(releaseDate));
    }
}
