package furniture;

public class Main {
    public static void main(String[] args) {
        FurnitureService service = new FurnitureService();
        Menu menu = new Menu(service);
        menu.run();
    }
}
