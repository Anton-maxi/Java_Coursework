package ua.sumdu.zboryk.coursework;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

/**
 * Форма для зміни безпосереднього керівника працівника.
 */
public class ManagerForm {
    private final EmployeeDao employeeDao;
    private final Employee employee;
    private final List<Employee> employees;
    private final Stage window = new Stage();
    private final ComboBox<Employee> managerBox = new ComboBox<>();
    private final Label errorLabel = new Label();
    /** {@code true}, якщо нового керівника збережено в базу. */
    private boolean saved;

    /**
     * Створює форму.
     * @param owner       головне вікно, над яким відкривається форма
     * @param employeeDao об'єкт для запису в базу
     * @param employee    працівник, якому змінюють керівника
     * @param employees   усі працівники
     */
    public ManagerForm(Stage owner, EmployeeDao employeeDao, Employee employee, List<Employee> employees) {
        this.employeeDao = employeeDao;
        this.employee = employee;
        this.employees = employees;
        window.initOwner(owner);
        window.initModality(Modality.WINDOW_MODAL);
        fillManagers();
        createLayout();
    }

    /**
     * Показує форму і чекає, поки її закриють.
     * @return {@code true}, якщо керівника змінено
     */
    public boolean show() {
        window.showAndWait();
        return saved;
    }

    /**
     * Заповнює список: «немає» і всі працівники, крім самого працівника.
     * Поточний керівник вибирається одразу.
     */
    private void fillManagers() {
        managerBox.setPromptText("Немає");
        managerBox.setPrefWidth(240);
        managerBox.getItems().add(null);
        for (Employee manager : employees) {
            if (manager.getNumber() != employee.getNumber()) {
                managerBox.getItems().add(manager);
            }
            if (employee.getManagerNumber() != null && manager.getNumber() == employee.getManagerNumber()) {
                managerBox.setValue(manager);
            }
        }
    }

    /**
     * Розміщує елементи у вікні.
     */
    private void createLayout() {
        Button saveButton = new Button("Зберегти");
        saveButton.setDefaultButton(true);
        saveButton.setOnAction(event -> save());
        Button cancelButton = new Button("Скасувати");
        cancelButton.setCancelButton(true);
        cancelButton.setOnAction(event -> window.close());

        errorLabel.setTextFill(Color.FIREBRICK);
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(360);

        GridPane form = new GridPane();
        form.setPadding(new Insets(20));
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Працівник:"), new Label(employee.toString()));
        form.addRow(1, new Label("Керівник:"), managerBox);
        form.add(new HBox(10, saveButton, cancelButton), 1, 2);
        form.add(errorLabel, 0, 3, 2, 1);

        window.setTitle("Зміна керівника");
        window.setScene(new Scene(form, 400, 210));
        window.setResizable(false);
    }

    /**
     * Перевіряє вибір і записує нового керівника в базу.
     */
    private void save() {
        errorLabel.setText("");
        Employee manager = managerBox.getValue();
        Integer managerNumber = null;
        if (manager != null) {
            managerNumber = manager.getNumber();
        }
        if (HierarchyChecker.isSubordinate(employee.getNumber(), managerNumber, employees)) {
            errorLabel.setText(manager.getName() + " сам підпорядковується працівнику " + employee.getName()
                    + ", тому не може бути його керівником");
            return;
        }
        try {
            if (!employeeDao.updateManager(employee.getNumber(), managerNumber)) {
                errorLabel.setText("Працівника вже немає в базі");
                return;
            }
            saved = true;
            window.close();
        } catch (SQLException e) {
            errorLabel.setText(DatabaseManager.getErrorText(e));
        }
    }
}
