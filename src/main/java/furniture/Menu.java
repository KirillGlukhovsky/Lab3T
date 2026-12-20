package furniture;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;

public class Menu {
    private static final String XML_FILE = "data.xml";
    private static final String JSON_FILE = "data.json";
    private static final String ENCRYPTED_FILE = "data.enc";
    private static final String DECRYPTED_FILE = "data_decrypted.txt";
    private static final String ZIP_FILE = "archive.zip";
    private static final String UNZIP_DIR = "unzipped";
    private static final String PASSWORD_FILE = "password.md5";

    private final Scanner scanner = new Scanner(System.in);
    private final FurnitureService service;
    private final FurnitureDirector director = new FurnitureDirector();

    public Menu(FurnitureService service) {
        this.service = service;
    }

    public void run() {
        try {
            if (!login()) {
                System.out.println("Доступ запрещён");
                return;
            }
            service.loadFromTxt();
        } catch (Exception e) {
            ErrorLog.write("Ошибка при запуске: " + e.getMessage());
            return;
        }
        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();
            if (choice.equals("0")) {
                return;
            }
            try {
                execute(choice);
            } catch (Exception e) {
                ErrorLog.write("Ошибка: " + e.getMessage());
            }
        }
    }

    private boolean login() throws Exception {
        Path file = Paths.get(PASSWORD_FILE);
        if (!Files.exists(file)) {
            System.out.print("Пароль ещё не задан. Придумайте пароль: ");
            String password = scanner.nextLine();
            Files.write(file, Crypto.md5Hex(password).getBytes(StandardCharsets.UTF_8));
            return true;
        }
        String saved = new String(Files.readAllBytes(file), StandardCharsets.UTF_8).trim();
        for (int i = 0; i < 3; i++) {
            System.out.print("Введите пароль: ");
            if (Crypto.md5Hex(scanner.nextLine()).equals(saved)) {
                return true;
            }
            System.out.println("Неверный пароль");
        }
        return false;
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1  - показать List");
        System.out.println("2  - показать Map");
        System.out.println("3  - добавить гарнитур");
        System.out.println("4  - редактировать гарнитур");
        System.out.println("5  - удалить гарнитур");
        System.out.println("6  - сортировка");
        System.out.println("7  - загрузить из TXT");
        System.out.println("8  - сохранить в TXT");
        System.out.println("9  - загрузить из XML");
        System.out.println("10 - сохранить в XML");
        System.out.println("11 - загрузить из JSON");
        System.out.println("12 - сохранить в JSON");
        System.out.println("13 - зашифровать " + FurnitureService.TXT_FILE + " (AES)");
        System.out.println("14 - расшифровать " + ENCRYPTED_FILE + " (AES)");
        System.out.println("15 - архивировать файлы в ZIP");
        System.out.println("16 - распаковать ZIP");
        System.out.println("17 - собрать типовой гарнитур (Builder + Director)");
        System.out.println("0  - выход");
        System.out.print("Выбор: ");
    }

    private void execute(String choice) throws Exception {
        switch (choice) {
            case "1":
                print(service.getList().getAll());
                break;
            case "2":
                printMap(service.getMap().getMap());
                break;
            case "3":
                addSet();
                break;
            case "4":
                editSet();
                break;
            case "5":
                deleteSet();
                break;
            case "6":
                sortSets();
                break;
            case "7":
                service.loadFromTxt();
                System.out.println("Загружено из " + FurnitureService.TXT_FILE);
                break;
            case "8":
                service.saveToTxt();
                System.out.println("Сохранено в " + FurnitureService.TXT_FILE);
                break;
            case "9":
                service.replaceAll(XmlFile.read(XML_FILE));
                System.out.println("Загружено из " + XML_FILE);
                break;
            case "10":
                XmlFile.write(XML_FILE, service.getList().getAll());
                System.out.println("Сохранено в " + XML_FILE);
                break;
            case "11":
                service.replaceAll(JsonFile.read(JSON_FILE));
                System.out.println("Загружено из " + JSON_FILE);
                break;
            case "12":
                JsonFile.write(JSON_FILE, service.getList().getAll());
                System.out.println("Сохранено в " + JSON_FILE);
                break;
            case "13":
                Crypto.encrypt(FurnitureService.TXT_FILE, ENCRYPTED_FILE, readKey());
                System.out.println("Создан файл " + ENCRYPTED_FILE);
                break;
            case "14":
                Crypto.decrypt(ENCRYPTED_FILE, DECRYPTED_FILE, readKey());
                System.out.println("Создан файл " + DECRYPTED_FILE);
                break;
            case "15":
                ZipArchive.pack(ZIP_FILE, FurnitureService.TXT_FILE, XML_FILE, JSON_FILE, ENCRYPTED_FILE);
                System.out.println("Создан архив " + ZIP_FILE);
                break;
            case "16":
                ZipArchive.unpack(ZIP_FILE, UNZIP_DIR);
                System.out.println("Файлы распакованы в папку " + UNZIP_DIR);
                break;
            case "17":
                buildPresetSet();
                break;
            default:
                System.out.println("Нет такого пункта");
        }
    }

    private void print(Collection<FurnitureSet> items) {
        if (items.isEmpty()) {
            System.out.println("Данных нет");
            return;
        }
        Iterator<FurnitureSet> it = items.iterator();
        while (it.hasNext()) {
            System.out.println(it.next());
        }
    }

    private void printMap(Map<Integer, FurnitureSet> items) {
        if (items.isEmpty()) {
            System.out.println("Данных нет");
            return;
        }
        Iterator<Map.Entry<Integer, FurnitureSet>> it = items.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, FurnitureSet> entry = it.next();
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
    }

    private void addSet() throws IOException {
        int id = read("id: ", s -> Validator.positiveInt(s, "id"));
        if (service.getMap().contains(id)) {
            System.out.println("Гарнитур с таким id уже существует");
            return;
        }
        service.add(readSet(id));
        System.out.println("Гарнитур добавлен");
    }

    private void editSet() throws IOException {
        int id = read("id редактируемого гарнитура: ", s -> Validator.positiveInt(s, "id"));
        if (!service.getMap().contains(id)) {
            System.out.println("Гарнитур с таким id не найден");
            return;
        }
        service.update(readSet(id));
        System.out.println("Гарнитур изменён");
    }

    private void deleteSet() throws IOException {
        int id = read("id удаляемого гарнитура: ", s -> Validator.positiveInt(s, "id"));
        if (service.delete(id)) {
            System.out.println("Гарнитур удалён");
        } else {
            System.out.println("Гарнитур с таким id не найден");
        }
    }

    private void sortSets() {
        int field = read("Сортировать по (1 - тип, 2 - модель, 3 - цена, 4 - дата выпуска, 5 - id): ",
                s -> Validator.positiveInt(s, "номер поля"));
        print(service.sorted(field));
    }

    private void buildPresetSet() throws IOException {
        int id = read("id: ", s -> Validator.positiveInt(s, "id"));
        if (service.getMap().contains(id)) {
            System.out.println("Гарнитур с таким id уже существует");
            return;
        }
        int template = read("Модель фабрики (1 - Гостиная, 2 - Спальня, 3 - Кухня): ",
                s -> Validator.positiveInt(s, "модель"));
        int tier = read("Исполнение (1 - Стандарт, 2 - Премиум): ",
                s -> Validator.positiveInt(s, "исполнение"));
        FurnitureSetBuilder builder;
        if (tier == 1) {
            builder = new StandardFurnitureSetBuilder();
        } else if (tier == 2) {
            builder = new PremiumFurnitureSetBuilder();
        } else {
            System.out.println("Нет такого исполнения");
            return;
        }
        Date releaseDate = new Date();
        FurnitureSet built;
        switch (template) {
            case 1:
                built = director.constructLivingRoom(builder, id, releaseDate);
                break;
            case 2:
                built = director.constructBedroom(builder, id, releaseDate);
                break;
            case 3:
                built = director.constructKitchen(builder, id, releaseDate);
                break;
            default:
                System.out.println("Нет такой модели");
                return;
        }
        service.add(built);
        System.out.println("Гарнитур собран и добавлен: " + built);
    }

    private FurnitureSet readSet(int id) {
        FurnitureSetBuilder builder = new StandardFurnitureSetBuilder();
        builder.reset();
        builder.setId(id);
        builder.setType(read("Тип (гостиная, спальня...): ", s -> Validator.text(s, "тип")));
        builder.setModel(read("Модель: ", s -> Validator.text(s, "модель")));
        builder.setMaterial(read("Материал: ", s -> Validator.text(s, "материал")));
        builder.setPiecesCount(read("Количество предметов в гарнитуре: ", s -> Validator.positiveInt(s, "количество предметов")));
        builder.setPrice(read("Цена: ", Validator::parsePrice));
        builder.setReleaseDate(read("Дата выпуска (гггг-мм-дд): ", Validator::parseDate));
        return builder.getResult();
    }

    private String readKey() {
        System.out.print("Ключ шифрования: ");
        return scanner.nextLine();
    }

    private <T> T read(String prompt, Function<String, T> parser) {
        while (true) {
            System.out.print(prompt);
            try {
                return parser.apply(scanner.nextLine());
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage() + ". Повторите ввод.");
            }
        }
    }
}