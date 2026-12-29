package ua.sumdu.zboryk.coursework;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Головне вікно програми, яке відкривається після успішного входу.
 * Збирає вкладки разом і оновлює їхні дані.
 */
public class MainWindow {
    private final Stage stage;
    private final DatabaseManager db;
    private final String databaseName;
    private final EmployeeDao employeeDao;
    private final DepartmentDao departmentDao;
    private final JsonFileManager jsonFileManager = new JsonFileManager();
    private final DataImporter dataImporter;

    private final EmployeePanel employeePanel;
    private final DepartmentPanel departmentPanel;
    private final SalaryPanel salaryPanel;
    private final StatisticsPanel statisticsPanel;
    private final Label countLabel = new Label();

    /**
     * Створює головне вікно.
     * @param stage        вікно програми
     * @param db           об'єкт для роботи з базою даних
     * @param databaseName назва бази, до якої підключилися
     */
    public MainWindow(Stage stage, DatabaseManager db, String databaseName) {
        this.stage = stage;
        this.db = db;
        this.databaseName = databaseName;
        this.employeeDao = new EmployeeDao(db);
        this.departmentDao = new DepartmentDao(db);
        this.dataImporter = new DataImporter(db, employeeDao, departmentDao);
        this.employeePanel = new EmployeePanel(stage, employeeDao, departmentDao, () -> loadData());
        this.departmentPanel = new DepartmentPanel(stage, departmentDao, () -> loadData());
        this.salaryPanel = new SalaryPanel(employeeDao, () -> loadData());
        this.statisticsPanel = new StatisticsPanel(departmentDao);
    }

    /**
     * Розміщує елементи у вікні, показує його і завантажує дані з бази.
     */
    public void show() {
        Label statusLabel = new Label("Підключено до " + databaseName + " як " + db.getUser());
        Button refreshButton = new Button("Оновити");
        refreshButton.setOnAction(event -> loadData());
        Button exportButton = new Button("Експорт JSON");
        exportButton.setOnAction(event -> chooseExportFile());
        Button importButton = new Button("Імпорт JSON");
        importButton.setOnAction(event -> chooseImportFile());
        Button logoutButton = new Button("Вийти");
        logoutButton.setOnAction(event -> new LoginWindow(stage).show());

        HBox topPanel = new HBox(15, statusLabel, refreshButton, exportButton, importButton, logoutButton);
        topPanel.setPadding(new Insets(10));
        topPanel.setAlignment(Pos.CENTER_LEFT);

        TabPane tabs = new TabPane();
        tabs.getTabs().add(new Tab("Працівники", employeePanel));
        tabs.getTabs().add(new Tab("Відділи", departmentPanel));
        tabs.getTabs().add(new Tab("Вище середньої", salaryPanel));
        tabs.getTabs().add(new Tab("Статистика", statisticsPanel));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        HBox bottomPanel = new HBox(countLabel);
        bottomPanel.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(topPanel);
        root.setCenter(tabs);
        root.setBottom(bottomPanel);

        stage.setTitle("Облік працівників");
        stage.setScene(new Scene(root, 1000, 600));
        stage.centerOnScreen();
        loadData();
    }

    /**
     * Створює вікно вибору файлу, яке показує тільки JSON-файли.
     * @param title заголовок вікна
     * @return вікно вибору
     */
    private static FileChooser createFileChooser(String title) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON", "*.json"));
        return chooser;
    }

    /**
     * Питає, куди зберегти файл, і запускає експорт.
     */
    private void chooseExportFile() {
        FileChooser chooser = createFileChooser("Експорт у JSON");
        chooser.setInitialFileName("company.json");
        File file = chooser.showSaveDialog(stage);
        if (file != null) {
            exportData(file);
        }
    }

    /**
     * Питає, який файл відкрити, і запускає імпорт.
     */
    private void chooseImportFile() {
        File file = createFileChooser("Імпорт з JSON").showOpenDialog(stage);
        if (file != null) {
            importData(file);
        }
    }

    /**
     * Записує всі відділи і всіх працівників у файл.
     * @param file файл
     */
    private void exportData(File file) {
        try {
            CompanyData data = new CompanyData(departmentDao.findAll(), employeeDao.findAll());
            jsonFileManager.write(file, data);
            UiHelper.showInfo(stage, "Збережено у " + file.getName() + ". Відділів: " + data.getDepartments().size()
                    + ", працівників: " + data.getEmployees().size());
        } catch (SQLException e) {
            UiHelper.showError(stage, DatabaseManager.getErrorText(e));
        } catch (IOException e) {
            UiHelper.showError(stage, "Не вдалося записати файл: " + e.getMessage());
        }
    }

    /**
     * Читає файл, питає підтвердження і записує дані в базу.
     * @param file файл
     */
    private void importData(File file) {
        try {
            CompanyData data = jsonFileManager.read(file);
            boolean confirmed = UiHelper.confirm(stage, "У файлі відділів: " + data.getDepartments().size()
                    + ", працівників: " + data.getEmployees().size()
                    + ". Записи з такими самими номерами буде оновлено, нові додано. Продовжити?");
            if (!confirmed) {
                return;
            }
            dataImporter.importData(data);
            loadData();
            UiHelper.showInfo(stage, "Дані з файлу " + file.getName() + " записано в базу");
        } catch (InvalidDataException e) {
            UiHelper.showError(stage, e.getMessage());
        } catch (SQLException e) {
            UiHelper.showError(stage, "Імпорт скасовано, базу не змінено. " + DatabaseManager.getErrorText(e));
        } catch (IOException e) {
            UiHelper.showError(stage, "Не вдалося прочитати файл: " + e.getMessage());
        }
    }

    /**
     * Завантажує дані з бази та оновлює всі вкладки.
     */
    private void loadData() {
        try {
            List<Employee> employees = employeeDao.findAll();
            List<Department> departments = departmentDao.findAll();
            employeePanel.showEmployees(employees);
            departmentPanel.showDepartments(departments);
            salaryPanel.loadData();
            statisticsPanel.loadData();
            countLabel.setText("Працівників: " + employees.size() + ", відділів: " + departments.size());
        } catch (SQLException e) {
            UiHelper.showError(stage, DatabaseManager.getErrorText(e));
        }
    }
}
