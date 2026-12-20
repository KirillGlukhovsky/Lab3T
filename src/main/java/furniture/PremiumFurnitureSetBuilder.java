package furniture;

import java.util.Date;

public class PremiumFurnitureSetBuilder extends FurnitureSetBuilder {
    private FurnitureSet product;

    public PremiumFurnitureSetBuilder() {
        reset();
    }

    @Override
    public void reset() {
        this.product = new FurnitureSet();
    }

    @Override
    public void setId(int id) {
        product.setId(id);
    }

    @Override
    public void setType(String type) {
        product.setType(type);
    }

    @Override
    public void setModel(String model) {
        product.setModel(model);
    }

    @Override
    public void setMaterial(String material) {
        if (material == null || material.trim().isEmpty()) {
            product.setMaterial(material);
        } else {
            product.setMaterial(material.trim() + " (Премиум)");
        }
    }

    @Override
    public void setPiecesCount(int piecesCount) {
        product.setPiecesCount(piecesCount + 1);
    }

    @Override
    public void setPrice(double price) {
        product.setPrice(Math.round(price * 1.2 * 100.0) / 100.0);
    }

    @Override
    public void setReleaseDate(Date releaseDate) {
        product.setReleaseDate(releaseDate);
    }

    @Override
    public FurnitureSet getResult() {
        FurnitureSet ready = Validator.check(product);
        reset();
        return ready;
    }
}