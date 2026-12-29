package ua.sumdu.zboryk.coursework;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;

/**
 * Форма для додавання і редагування відділу. Працює так само, як {@link EmployeeForm}.
 */
public class DepartmentForm {
    private final DepartmentDao departmentDao;
    private final Stage window = new Stage();
    /** {@code true}, якщо редагується наявний відділ, {@code false}, якщо додається новий. */
    private boolean editing;
    /** {@code true}, якщо дані збережено в базу. */
    private boolean saved;

    private final TextField numberField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField cityField = new TextField();
    private final Label errorLabel = new Label();

    /**
     * Створює форму.
     * @param owner         головне вікно, над яким відкривається форма
     * @param departmentDao об'єкт для запису відділу в базу
     */
    public DepartmentForm(Stage owner, DepartmentDao departmentDao) {
        this.departmentDao = departmentDao;
        window.initOwner(owner);
        window.initModality(Modality.WINDOW_MODAL);
        createLayout();
    }

    /**
     * Відкриває порожню форму для нового відділу.
     * @return {@code true}, якщо відділ додано
     */
    public boolean showForAdd() {
        editing = false;
        window.setTitle("Новий відділ");
        window.showAndWait();
        return saved;
    }

    /**
     * Відкриває форму з даними наявного відділу. Номер змінити не можна.
     * @param department відділ, який редагують
     * @return {@code true}, якщо зміни збережено
     */
    public boolean showForEdit(Department department) {
        editing = true;
        numberField.setText(String.valueOf(department.getNumber()));
        numberField.setDisable(true);
        nameField.setText(department.getName());
        cityField.setText(department.getCity());
        window.setTitle("Редагування відділу");
        window.showAndWait();
        return saved;
    }

    /**
     * Розміщує поля і кнопки у вікні.
     */
    private void createLayout() {
        Button saveButton = new Button("Зберегти");
        saveButton.setDefaultButton(true);
        saveButton.setOnAction(event -> save());
        Button cancelButton = new Button("Скасувати");
        cancelButton.setCancelButton(true);
        cancelButton.setOnAction(event -> window.close());

        nameField.setPrefWidth(240);
        errorLabel.setTextFill(Color.FIREBRICK);
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(320);

        GridPane form = new GridPane();
        form.setPadding(new Insets(20));
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Номер:"), numberField);
        form.addRow(1, new Label("Назва:"), nameField);
        form.addRow(2, new Label("Місто:"), cityField);
        form.add(new HBox(10, saveButton, cancelButton), 1, 3);
        form.add(errorLabel, 0, 4, 2, 1);

        window.setScene(new Scene(form, 360, 240));
        window.setResizable(false);
    }

    /**
     * Перевіряє введені дані й записує відділ у базу.
     * Вікно закривається тільки після успішного збереження.
     */
    private void save() {
        errorLabel.setText("");
        try {
            Department department = readDepartment();
            department.validate();
            if (editing) {
                if (!departmentDao.update(department)) {
                    errorLabel.setText("Відділу вже немає в базі");
                    return;
                }
            } else {
                departmentDao.insert(department);
            }
            saved = true;
            window.close();
        } catch (InvalidDataException e) {
            errorLabel.setText(e.getMessage());
        } catch (SQLException e) {
            errorLabel.setText(DatabaseManager.getErrorText(e));
        }
    }

    /**
     * Збирає відділ з полів форми. Порожнє місто записується як {@code null}.
     * @return відділ із введеними даними
     * @throws InvalidDataException якщо номер не є цілим числом
     */
    private Department readDepartment() throws InvalidDataException {
        int number;
        try {
            number = Integer.parseInt(numberField.getText().trim());
        } catch (NumberFormatException e) {
            throw new InvalidDataException("Номер має бути цілим числом");
        }
        String city = null;
        if (cityField.getText() != null && !cityField.getText().isBlank()) {
            city = cityField.getText().trim();
        }
        return new Department(number, nameField.getText().trim(), city);
    }
}
