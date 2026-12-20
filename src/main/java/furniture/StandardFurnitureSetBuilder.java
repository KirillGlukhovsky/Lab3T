package furniture;

import java.util.Date;

public class StandardFurnitureSetBuilder extends FurnitureSetBuilder {
    private FurnitureSet product;

    public StandardFurnitureSetBuilder() {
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
        product.setMaterial(material);
    }

    @Override
    public void setPiecesCount(int piecesCount) {
        product.setPiecesCount(piecesCount);
    }

    @Override
    public void setPrice(double price) {
        product.setPrice(price);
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