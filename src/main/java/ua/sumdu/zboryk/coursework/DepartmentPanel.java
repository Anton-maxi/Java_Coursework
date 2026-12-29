package ua.sumdu.zboryk.coursework;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

/**
 * Вкладка «Відділи»: таблиця і кнопки для додавання, редагування та видалення.
 */
public class DepartmentPanel extends BorderPane {
    private final Stage stage;
    private final DepartmentDao departmentDao;
    /** Дія, яка виконується після зміни даних: оновлення всіх вкладок. */
    private final Runnable onChange;
    private final TableView<Department> departmentTable = new TableView<>();

    /**
     * Створює вкладку з кнопками зверху і таблицею під ними.
     * @param stage         головне вікно
     * @param departmentDao запити до відділів
     * @param onChange      дія після зміни даних
     */
    public DepartmentPanel(Stage stage, DepartmentDao departmentDao, Runnable onChange) {
        this.stage = stage;
        this.departmentDao = departmentDao;
        this.onChange = onChange;

        Button addButton = new Button("Додати");
        addButton.setOnAction(event -> addDepartment());
        Button editButton = new Button("Редагувати");
        editButton.setOnAction(event -> editDepartment());
        Button deleteButton = new Button("Видалити");
        deleteButton.setOnAction(event -> deleteDepartment());

        HBox buttons = new HBox(10, addButton, editButton, deleteButton);
        buttons.setPadding(new Insets(10));

        createDepartmentColumns();
        setTop(buttons);
        setCenter(departmentTable);
    }

    /**
     * Показує відділи в таблиці.
     * @param departments відділи з бази
     */
    public void showDepartments(List<Department> departments) {
        departmentTable.getItems().setAll(departments);
    }

    /**
     * Створює стовпці таблиці відділів.
     */
    private void createDepartmentColumns() {
        TableColumn<Department, Integer> numberColumn = UiHelper.createColumn("№", "number", 70);
        TableColumn<Department, String> nameColumn = UiHelper.createColumn("Назва", "name", 200);
        TableColumn<Department, String> cityColumn = UiHelper.createColumn("Місто", "city", 200);

        departmentTable.getColumns().add(numberColumn);
        departmentTable.getColumns().add(nameColumn);
        departmentTable.getColumns().add(cityColumn);
        departmentTable.setPlaceholder(new Label("Відділів немає"));
    }

    /**
     * Відкриває форму нового відділу і після збереження оновлює дані.
     */
    private void addDepartment() {
        DepartmentForm form = new DepartmentForm(stage, departmentDao);
        if (form.showForAdd()) {
            onChange.run();
        }
    }

    /**
     * Відкриває форму з даними вибраного відділу і після збереження оновлює дані.
     */
    private void editDepartment() {
        Department selected = departmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiHelper.showError(stage, "Спочатку виберіть відділ у таблиці");
            return;
        }
        DepartmentForm form = new DepartmentForm(stage, departmentDao);
        if (form.showForEdit(selected)) {
            onChange.run();
        }
    }

    /**
     * Видаляє вибраний відділ після підтвердження. Відділ, у якому є працівники,
     * видалити не можна.
     */
    private void deleteDepartment() {
        Department selected = departmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiHelper.showError(stage, "Спочатку виберіть відділ у таблиці");
            return;
        }
        try {
            int employees = departmentDao.countEmployees(selected.getNumber());
            if (employees > 0) {
                UiHelper.showError(stage, "Не можна видалити відділ " + selected.getName() + ": кількість працівників "
                        + employees + ". Спочатку переведіть їх в інший відділ");
                return;
            }
            if (!UiHelper.confirm(stage, "Видалити відділ " + selected.getName() + "?")) {
                return;
            }
            if (!departmentDao.delete(selected.getNumber())) {
                UiHelper.showError(stage, "Відділу вже немає в базі");
            }
            onChange.run();
        } catch (SQLException e) {
            UiHelper.showError(stage, DatabaseManager.getErrorText(e));
        }
    }
}
