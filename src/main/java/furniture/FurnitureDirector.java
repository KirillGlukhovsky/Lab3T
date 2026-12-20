package furniture;

import java.util.Date;

public class FurnitureDirector {
    public FurnitureSet constructLivingRoom(FurnitureSetBuilder builder, int id, Date releaseDate) {
        builder.reset();
        builder.setId(id);
        builder.setType("Гостиная");
        builder.setModel("Милан");
        builder.setMaterial("Дуб");
        builder.setPiecesCount(5);
        builder.setPrice(45000.0);
        builder.setReleaseDate(releaseDate);
        return builder.getResult();
    }

    public FurnitureSet constructBedroom(FurnitureSetBuilder builder, int id, Date releaseDate) {
        builder.reset();
        builder.setId(id);
        builder.setType("Спальня");
        builder.setModel("Верона");
        builder.setMaterial("Бук");
        builder.setPiecesCount(4);
        builder.setPrice(38500.0);
        builder.setReleaseDate(releaseDate);
        return builder.getResult();
    }

    public FurnitureSet constructKitchen(FurnitureSetBuilder builder, int id, Date releaseDate) {
        builder.reset();
        builder.setId(id);
        builder.setType("Кухня");
        builder.setModel("Прованс");
        builder.setMaterial("МДФ");
        builder.setPiecesCount(6);
        builder.setPrice(52000.0);
        builder.setReleaseDate(releaseDate);
        return builder.getResult();
    }
}