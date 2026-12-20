package furniture;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        FurnitureService service = new FurnitureService();
        if (args.length > 0 && "--console".equals(args[0])) {
            new Menu(service).run();
            return;
        }
        SwingUtilities.invokeLater(() -> {
            FurnitureFrame frame = new FurnitureFrame(service);
            frame.launch();
        });
    }
}