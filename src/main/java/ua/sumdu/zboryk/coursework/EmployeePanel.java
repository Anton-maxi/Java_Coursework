package ua.sumdu.zboryk.coursework;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Вкладка «Працівники»: таблиця і кнопки для додавання, редагування та видалення.
 */
public class EmployeePanel extends BorderPane {
    private final Stage stage;
    private final EmployeeDao employeeDao;
    private final DepartmentDao departmentDao;
    /** Дія, яка виконується після зміни даних: оновлення всіх вкладок. */
    private final Runnable onChange;
    private final TableView<Employee> employeeTable = new TableView<>();

    /**
     * Створює вкладку з кнопками зверху і таблицею під ними.
     * @param stage         головне вікно
     * @param employeeDao   запити до працівників
     * @param departmentDao запити до відділів
     * @param onChange      дія після зміни даних
     */
    public EmployeePanel(Stage stage, EmployeeDao employeeDao, DepartmentDao departmentDao, Runnable onChange) {
        this.stage = stage;
        this.employeeDao = employeeDao;
        this.departmentDao = departmentDao;
        this.onChange = onChange;

        Button addButton = new Button("Додати");
        addButton.setOnAction(event -> addEmployee());
        Button editButton = new Button("Редагувати");
        editButton.setOnAction(event -> editEmployee());
        Button managerButton = new Button("Змінити керівника");
        managerButton.setOnAction(event -> changeManager());
        Button deleteButton = new Button("Видалити");
        deleteButton.setOnAction(event -> deleteEmployee());

        HBox buttons = new HBox(10, addButton, editButton, managerButton, deleteButton);
        buttons.setPadding(new Insets(10));

        createEmployeeColumns();
        setTop(buttons);
        setCenter(employeeTable);
    }

    /**
     * Показує працівників у таблиці.
     * @param employees працівники з бази
     */
    public void showEmployees(List<Employee> employees) {
        employeeTable.getItems().setAll(employees);
    }

    /**
     * Створює стовпці таблиці працівників.
     */
    private void createEmployeeColumns() {
        TableColumn<Employee, Integer> numberColumn = UiHelper.createColumn("№", "number", 70);
        TableColumn<Employee, String> nameColumn = UiHelper.createColumn("Ім'я", "name", 160);
        TableColumn<Employee, String> jobColumn = UiHelper.createColumn("Посада", "job", 120);
        TableColumn<Employee, String> managerColumn = UiHelper.createColumn("Керівник", "managerName", 160);
        TableColumn<Employee, LocalDate> dateColumn = UiHelper.createColumn("Прийнято", "hireDate", 110);
        TableColumn<Employee, BigDecimal> salaryColumn = UiHelper.createColumn("Зарплата", "salary", 100);
        TableColumn<Employee, BigDecimal> bonusColumn = UiHelper.createColumn("Премія", "bonus", 100);
        TableColumn<Employee, String> departmentColumn = UiHelper.createColumn("Відділ", "departmentName", 140);

        employeeTable.getColumns().add(numberColumn);
        employeeTable.getColumns().add(nameColumn);
        employeeTable.getColumns().add(jobColumn);
        employeeTable.getColumns().add(managerColumn);
        employeeTable.getColumns().add(dateColumn);
        employeeTable.getColumns().add(salaryColumn);
        employeeTable.getColumns().add(bonusColumn);
        employeeTable.getColumns().add(departmentColumn);
        employeeTable.setPlaceholder(new Label("Працівників немає"));
    }

    /**
     * Відкриває форму нового працівника і після збереження оновлює таблицю.
     */
    private void addEmployee() {
        try {
            int number = employeeDao.findNextNumber();
            EmployeeForm form = new EmployeeForm(stage, employeeDao, employeeDao.findAll(), departmentDao.findAll());
            if (form.showForAdd(number)) {
                onChange.run();
            }
        } catch (SQLException e) {
            UiHelper.showError(stage, DatabaseManager.getErrorText(e));
        }
    }

    /**
     * Відкриває форму з даними вибраного працівника і після збереження оновлює таблицю.
     */
    private void editEmployee() {
        Employee selected = employeeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiHelper.showError(stage, "Спочатку виберіть працівника в таблиці");
            return;
        }
        try {
            EmployeeForm form = new EmployeeForm(stage, employeeDao, employeeDao.findAll(), departmentDao.findAll());
            if (form.showForEdit(selected)) {
                onChange.run();
            }
        } catch (SQLException e) {
            UiHelper.showError(stage, DatabaseManager.getErrorText(e));
        }
    }

    /**
     * Відкриває форму зміни керівника вибраного працівника і після збереження оновлює дані.
     */
    private void changeManager() {
        Employee selected = employeeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiHelper.showError(stage, "Спочатку виберіть працівника в таблиці");
            return;
        }
        try {
            ManagerForm form = new ManagerForm(stage, employeeDao, selected, employeeDao.findAll());
            if (form.show()) {
                onChange.run();
            }
        } catch (SQLException e) {
            UiHelper.showError(stage, DatabaseManager.getErrorText(e));
        }
    }

    /**
     * Видаляє вибраного працівника після підтвердження. Керівника, у якого є підлеглі,
     * видалити не можна.
     */
    private void deleteEmployee() {
        Employee selected = employeeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiHelper.showError(stage, "Спочатку виберіть працівника в таблиці");
            return;
        }
        try {
            int subordinates = employeeDao.countSubordinates(selected.getNumber());
            if (subordinates > 0) {
                UiHelper.showError(stage, "Не можна видалити " + selected.getName() + ": кількість підлеглих " + subordinates
                        + ". Спочатку призначте їм іншого керівника");
                return;
            }
            if (!UiHelper.confirm(stage, "Видалити працівника " + selected.getName() + "?")) {
                return;
            }
            if (!employeeDao.delete(selected.getNumber())) {
                UiHelper.showError(stage, "Працівника вже немає в базі");
            }
            onChange.run();
        } catch (SQLException e) {
            UiHelper.showError(stage, DatabaseManager.getErrorText(e));
        }
    }
}
