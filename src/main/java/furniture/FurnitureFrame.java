package furniture;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

public class FurnitureFrame extends JFrame {
    private static final String XML_FILE = "data.xml";
    private static final String JSON_FILE = "data.json";
    private static final String ENCRYPTED_FILE = "data.enc";
    private static final String DECRYPTED_FILE = "data_decrypted.txt";
    private static final String ZIP_FILE = "archive.zip";
    private static final String UNZIP_DIR = "unzipped";
    private static final String PASSWORD_FILE = "password.md5";

    private final FurnitureService service;
    private final FurnitureDirector director = new FurnitureDirector();
    private final FurnitureTableModel tableModel = new FurnitureTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField(16);
    private final JComboBox<String> sortBox = new JComboBox<>(new String[]{
            "1 - Тип", "2 - Модель", "3 - Цена", "4 - Дата выпуска", "5 - ID"
    });
    private final DefaultListModel<String> logListModel = new DefaultListModel<>();
    private final JList<String> logList = new JList<>(logListModel);

    private JButton parallelSaveBtn;
    private JButton parallelLoadBtn;

    public FurnitureFrame(FurnitureService service) {
        this.service = service;
        initUi();
    }

    public void launch() {
        try {
            if (!login()) {
                JOptionPane.showMessageDialog(null, "Доступ запрещён", "Ошибка входа", JOptionPane.ERROR_MESSAGE);
                dispose();
                return;
            }
            service.loadFromTxt();
            refreshTable();
            addLog("Загружено из " + FurnitureService.TXT_FILE + ": " + service.getList().getAll().size() + " записей");
            setVisible(true);
        } catch (Exception e) {
            ErrorLog.write("Ошибка при запуске GUI: " + e.getMessage());
            JOptionPane.showMessageDialog(null, e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            dispose();
        }
    }

    private void initUi() {
        setTitle("Фабрика мебельных гарнитуров");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        topPanel.add(new JLabel("Поиск:"));
        topPanel.add(searchField);
        JButton searchBtn = new JButton("Найти");
        JButton resetBtn = new JButton("Показать все");
        topPanel.add(searchBtn);
        topPanel.add(resetBtn);
        topPanel.add(new JLabel("Сортировка:"));
        topPanel.add(sortBox);
        JButton sortBtn = new JButton("Сортировать");
        topPanel.add(sortBtn);
        add(topPanel, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Мебельные гарнитуры"));
        add(tableScroll, BorderLayout.CENTER);

        JPanel actionsPanel = new JPanel(new GridLayout(0, 1, 6, 6));
        actionsPanel.setBorder(BorderFactory.createTitledBorder("Операции"));

        JButton addBtn = new JButton("Добавить");
        JButton editBtn = new JButton("Редактировать");
        JButton deleteBtn = new JButton("Удалить");
        JButton builderBtn = new JButton("Собрать (Builder)");
        JButton loadTxtBtn = new JButton("Загрузить TXT");
        JButton saveTxtBtn = new JButton("Сохранить TXT");
        parallelSaveBtn = new JButton("Параллельно в XML+JSON");
        parallelLoadBtn = new JButton("Параллельно из XML/JSON");
        JButton encryptBtn = new JButton("Зашифровать (AES)");
        JButton decryptBtn = new JButton("Расшифровать (AES)");
        JButton zipBtn = new JButton("Создать ZIP");
        JButton unzipBtn = new JButton("Распаковать ZIP");

        actionsPanel.add(addBtn);
        actionsPanel.add(editBtn);
        actionsPanel.add(deleteBtn);
        actionsPanel.add(builderBtn);
        actionsPanel.add(loadTxtBtn);
        actionsPanel.add(saveTxtBtn);
        actionsPanel.add(parallelSaveBtn);
        actionsPanel.add(parallelLoadBtn);
        actionsPanel.add(encryptBtn);
        actionsPanel.add(decryptBtn);
        actionsPanel.add(zipBtn);
        actionsPanel.add(unzipBtn);
        add(actionsPanel, BorderLayout.EAST);

        JScrollPane logScroll = new JScrollPane(logList);
        logScroll.setBorder(BorderFactory.createTitledBorder("Журнал операций"));
        logScroll.setPreferredSize(new java.awt.Dimension(100, 140));
        add(logScroll, BorderLayout.SOUTH);

        searchBtn.addActionListener(e -> filterTable());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });
        sortBtn.addActionListener(e -> sortTable());
        addBtn.addActionListener(e -> addSet());
        editBtn.addActionListener(e -> editSet());
        deleteBtn.addActionListener(e -> deleteSet());
        builderBtn.addActionListener(e -> buildPresetSet());
        loadTxtBtn.addActionListener(e -> loadTxt());
        saveTxtBtn.addActionListener(e -> saveTxt());
        parallelSaveBtn.addActionListener(e -> saveParallel());
        parallelLoadBtn.addActionListener(e -> loadParallel());
        encryptBtn.addActionListener(e -> encryptData());
        decryptBtn.addActionListener(e -> decryptData());
        zipBtn.addActionListener(e -> packZip());
        unzipBtn.addActionListener(e -> unpackZip());
    }

    private boolean login() throws Exception {
        Path file = Paths.get(PASSWORD_FILE);
        if (!Files.exists(file)) {
            JPasswordField field = new JPasswordField();
            int res = JOptionPane.showConfirmDialog(null, field,
                    "Пароль ещё не задан. Придумайте пароль:",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (res != JOptionPane.OK_OPTION) {
                return false;
            }
            String password = new String(field.getPassword());
            Files.write(file, Crypto.md5Hex(password).getBytes(StandardCharsets.UTF_8));
            return true;
        }
        String saved = new String(Files.readAllBytes(file), StandardCharsets.UTF_8).trim();
        for (int i = 0; i < 3; i++) {
            JPasswordField field = new JPasswordField();
            int res = JOptionPane.showConfirmDialog(null, field,
                    "Введите пароль (попытка " + (i + 1) + " из 3):",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (res != JOptionPane.OK_OPTION) {
                return false;
            }
            if (Crypto.md5Hex(new String(field.getPassword())).equals(saved)) {
                return true;
            }
            JOptionPane.showMessageDialog(null, "Неверный пароль", "Ошибка", JOptionPane.WARNING_MESSAGE);
        }
        return false;
    }

    private void refreshTable() {
        tableModel.setItems(service.getList().getAll());
    }

    private void filterTable() {
        String q = searchField.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            refreshTable();
            return;
        }
        List<FurnitureSet> filtered = new ArrayList<>();
        for (FurnitureSet s : service.getList().getAll()) {
            if (s.getType().toLowerCase().contains(q)
                    || s.getModel().toLowerCase().contains(q)
                    || s.getMaterial().toLowerCase().contains(q)) {
                filtered.add(s);
            }
        }
        tableModel.setItems(filtered);
        addLog("Поиск '" + q + "': найдено " + filtered.size());
    }

    private void sortTable() {
        int field = sortBox.getSelectedIndex() + 1;
        tableModel.setItems(service.sorted(field));
        addLog("Выполнена сортировка: " + sortBox.getSelectedItem());
    }

    private void addSet() {
        FurnitureSet created = showSetDialog(null);
        if (created == null) {
            return;
        }
        try {
            service.add(created);
            refreshTable();
            addLog("Добавлен гарнитур: " + created);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void editSet() {
        FurnitureSet selected = tableModel.getItemAt(table.getSelectedRow());
        if (selected == null) {
            showError("Выберите строку в таблице для редактирования");
            return;
        }
        FurnitureSet updated = showSetDialog(selected);
        if (updated == null) {
            return;
        }
        try {
            service.update(updated);
            refreshTable();
            addLog("Обновлён гарнитур id=" + updated.getId());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void deleteSet() {
        FurnitureSet selected = tableModel.getItemAt(table.getSelectedRow());
        if (selected == null) {
            showError("Выберите строку в таблице для удаления");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Удалить гарнитур id=" + selected.getId() + " (" + selected.getModel() + ")?",
                "Подтверждение", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (service.delete(selected.getId())) {
                refreshTable();
                addLog("Удалён гарнитур id=" + selected.getId());
            }
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void buildPresetSet() {
        JTextField idField = new JTextField();
        JComboBox<String> templateBox = new JComboBox<>(new String[]{
                "1 - Гостиная (Милан)", "2 - Спальня (Верона)", "3 - Кухня (Прованс)"
        });
        JComboBox<String> tierBox = new JComboBox<>(new String[]{
                "1 - Стандарт", "2 - Премиум"
        });

        JPanel panel = new JPanel(new GridLayout(3, 2, 6, 6));
        panel.add(new JLabel("ID:"));
        panel.add(idField);
        panel.add(new JLabel("Модель фабрики:"));
        panel.add(templateBox);
        panel.add(new JLabel("Исполнение:"));
        panel.add(tierBox);

        while (true) {
            int res = JOptionPane.showConfirmDialog(this, panel,
                    "Сборка на фабрике (Builder + Director)",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                int id = Validator.positiveInt(idField.getText(), "id");
                if (service.getMap().contains(id)) {
                    throw new IllegalArgumentException("гарнитур с id " + id + " уже существует");
                }
                FurnitureSetBuilder builder = tierBox.getSelectedIndex() == 0
                        ? new StandardFurnitureSetBuilder()
                        : new PremiumFurnitureSetBuilder();
                Date now = new Date();
                FurnitureSet built;
                switch (templateBox.getSelectedIndex()) {
                    case 0:
                        built = director.constructLivingRoom(builder, id, now);
                        break;
                    case 1:
                        built = director.constructBedroom(builder, id, now);
                        break;
                    default:
                        built = director.constructKitchen(builder, id, now);
                        break;
                }
                service.add(built);
                refreshTable();
                addLog("Собран через Builder+Director: " + built);
                return;
            } catch (Exception e) {
                showError(e.getMessage());
            }
        }
    }

    private FurnitureSet showSetDialog(FurnitureSet existing) {
        JTextField idField = new JTextField();
        JTextField typeField = new JTextField();
        JTextField modelField = new JTextField();
        JTextField materialField = new JTextField();
        JTextField piecesField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField dateField = new JTextField();

        if (existing != null) {
            idField.setText(String.valueOf(existing.getId()));
            idField.setEditable(false);
            typeField.setText(existing.getType());
            modelField.setText(existing.getModel());
            materialField.setText(existing.getMaterial());
            piecesField.setText(String.valueOf(existing.getPiecesCount()));
            priceField.setText(String.valueOf(existing.getPrice()));
            dateField.setText(Validator.formatDate(existing.getReleaseDate()));
        } else {
            dateField.setText(Validator.formatDate(new Date()));
        }

        JPanel panel = new JPanel(new GridLayout(7, 2, 6, 6));
        panel.add(new JLabel("ID:"));
        panel.add(idField);
        panel.add(new JLabel("Тип:"));
        panel.add(typeField);
        panel.add(new JLabel("Модель:"));
        panel.add(modelField);
        panel.add(new JLabel("Материал:"));
        panel.add(materialField);
        panel.add(new JLabel("Количество предметов:"));
        panel.add(piecesField);
        panel.add(new JLabel("Цена:"));
        panel.add(priceField);
        panel.add(new JLabel("Дата выпуска (гггг-мм-дд):"));
        panel.add(dateField);

        String title = existing == null ? "Добавить гарнитур" : "Редактировать гарнитур";
        while (true) {
            int res = JOptionPane.showConfirmDialog(this, panel, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                int id = Validator.positiveInt(idField.getText(), "id");
                if (existing == null && service.getMap().contains(id)) {
                    throw new IllegalArgumentException("объект с id " + id + " уже существует");
                }
                FurnitureSetBuilder builder = new StandardFurnitureSetBuilder();
                builder.reset();
                builder.setId(id);
                builder.setType(Validator.text(typeField.getText(), "тип"));
                builder.setModel(Validator.text(modelField.getText(), "модель"));
                builder.setMaterial(Validator.text(materialField.getText(), "материал"));
                builder.setPiecesCount(Validator.positiveInt(piecesField.getText(), "количество предметов"));
                builder.setPrice(Validator.parsePrice(priceField.getText()));
                builder.setReleaseDate(Validator.parseDate(dateField.getText()));
                return builder.getResult();
            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }
        }
    }

    private void loadTxt() {
        try {
            service.loadFromTxt();
            refreshTable();
            addLog("Данные загружены из " + FurnitureService.TXT_FILE);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void saveTxt() {
        try {
            service.saveToTxt();
            addLog("Данные сохранены в " + FurnitureService.TXT_FILE);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void saveParallel() {
        List<FurnitureSet> snapshot = new ArrayList<>(service.getList().getAll());
        parallelSaveBtn.setEnabled(false);
        parallelLoadBtn.setEnabled(false);
        addLog("Запуск параллельной записи в XML и JSON (Thread)...");

        new Thread(() -> {
            try {
                ParallelFileWorker.writeXmlAndJson(XML_FILE, JSON_FILE, snapshot);
                SwingUtilities.invokeLater(() -> {
                    parallelSaveBtn.setEnabled(true);
                    parallelLoadBtn.setEnabled(true);
                    addLog("Параллельная запись завершена: " + XML_FILE + " и " + JSON_FILE);
                    JOptionPane.showMessageDialog(this,
                            "Данные параллельно сохранены в " + XML_FILE + " и " + JSON_FILE);
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    parallelSaveBtn.setEnabled(true);
                    parallelLoadBtn.setEnabled(true);
                    showError("Ошибка параллельной записи: " + e.getMessage());
                });
            }
        }, "gui-parallel-save").start();
    }

    private void loadParallel() {
        parallelSaveBtn.setEnabled(false);
        parallelLoadBtn.setEnabled(false);
        addLog("Запуск параллельного чтения XML и JSON (Thread)...");

        new Thread(() -> {
            try {
                ParallelFileWorker.ReadResult result = ParallelFileWorker.readXmlAndJson(XML_FILE, JSON_FILE);
                SwingUtilities.invokeLater(() -> {
                    parallelSaveBtn.setEnabled(true);
                    parallelLoadBtn.setEnabled(true);
                    addLog("Прочитано потоками (" + result.getXmlThreadName() + ", "
                            + result.getJsonThreadName() + "): XML=" + result.getXmlItems().size()
                            + ", JSON=" + result.getJsonItems().size());
                    Object[] options = {"Из XML", "Из JSON", "Отмена"};
                    int choice = JOptionPane.showOptionDialog(this,
                            "Параллельно прочитано:\n"
                                    + XML_FILE + ": " + result.getXmlItems().size() + " записей\n"
                                    + JSON_FILE + ": " + result.getJsonItems().size() + " записей\n\n"
                                    + "Какой набор загрузить в таблицу?",
                            "Параллельное чтение",
                            JOptionPane.YES_NO_CANCEL_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null, options, options[0]);
                    try {
                        if (choice == 0) {
                            service.replaceAll(result.getXmlItems());
                            refreshTable();
                            addLog("Таблица обновлена из XML");
                        } else if (choice == 1) {
                            service.replaceAll(result.getJsonItems());
                            refreshTable();
                            addLog("Таблица обновлена из JSON");
                        }
                    } catch (Exception ex) {
                        showError(ex.getMessage());
                    }
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    parallelSaveBtn.setEnabled(true);
                    parallelLoadBtn.setEnabled(true);
                    showError("Ошибка параллельного чтения: " + e.getMessage());
                });
            }
        }, "gui-parallel-load").start();
    }

    private void encryptData() {
        String key = JOptionPane.showInputDialog(this, "Введите ключ шифрования (AES):");
        if (key == null) {
            return;
        }
        try {
            Crypto.encrypt(FurnitureService.TXT_FILE, ENCRYPTED_FILE, key);
            addLog("Файл зашифрован: " + ENCRYPTED_FILE);
            JOptionPane.showMessageDialog(this, "Создан файл " + ENCRYPTED_FILE);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void decryptData() {
        String key = JOptionPane.showInputDialog(this, "Введите ключ для расшифровки (AES):");
        if (key == null) {
            return;
        }
        try {
            Crypto.decrypt(ENCRYPTED_FILE, DECRYPTED_FILE, key);
            addLog("Файл расшифрован: " + DECRYPTED_FILE);
            JOptionPane.showMessageDialog(this, "Создан файл " + DECRYPTED_FILE);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void packZip() {
        try {
            ZipArchive.pack(ZIP_FILE, FurnitureService.TXT_FILE, XML_FILE, JSON_FILE, ENCRYPTED_FILE);
            addLog("Создан архив: " + ZIP_FILE);
            JOptionPane.showMessageDialog(this, "Создан архив " + ZIP_FILE);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void unpackZip() {
        try {
            ZipArchive.unpack(ZIP_FILE, UNZIP_DIR);
            addLog("Архив распакован в папку: " + UNZIP_DIR);
            JOptionPane.showMessageDialog(this, "Файлы распакованы в папку " + UNZIP_DIR);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void addLog(String message) {
        logListModel.addElement("[" + LocalTime.now().withNano(0) + "] " + message);
        int last = logListModel.size() - 1;
        if (last >= 0) {
            logList.ensureIndexIsVisible(last);
        }
    }

    private void showError(String message) {
        ErrorLog.write("GUI ошибка: " + message);
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}