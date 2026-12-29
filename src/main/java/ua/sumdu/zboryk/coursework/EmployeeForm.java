package ua.sumdu.zboryk.coursework;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.converter.LocalDateStringConverter;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

/**
 * Форма для додавання і редагування працівника.
 * Якщо дані неправильні, вікно не закривається і показує причину.
 */
public class EmployeeForm {
    /** Формат, у якому дата показується у формі. */
    private static final DateTimeFormatter SHOW_FORMAT = DateTimeFormatter.ofPattern("dd.MM.uuuu");
    /** Формат, у якому дату можна ввести. STRICT відхиляє неіснуючі дати, наприклад 31.02.2026. */
    private static final DateTimeFormatter READ_FORMAT = DateTimeFormatter.ofPattern("d.M.uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private final EmployeeDao employeeDao;
    private final Stage window = new Stage();
    /** {@code true}, якщо редагується наявний працівник, {@code false}, якщо додається новий. */
    private boolean editing;
    /** {@code true}, якщо дані збережено в базу. */
    private boolean saved;

    private final TextField numberField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField jobField = new TextField();
    private final ComboBox<Employee> managerBox = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker();
    private final TextField salaryField = new TextField();
    private final TextField bonusField = new TextField();
    private final ComboBox<Department> departmentBox = new ComboBox<>();
    private final Label errorLabel = new Label();

    /**
     * Створює форму і заповнює випадаючі списки.
     * @param owner       головне вікно, над яким відкривається форма
     * @param employeeDao об'єкт для запису працівника в базу
     * @param employees   працівники, з яких можна вибрати керівника
     * @param departments відділи, з яких можна вибрати
     */
    public EmployeeForm(Stage owner, EmployeeDao employeeDao, List<Employee> employees, List<Department> departments) {
        this.employeeDao = employeeDao;
        // Перший пункт null означає «немає»
        managerBox.getItems().add(null);
        managerBox.getItems().addAll(employees);
        managerBox.setPromptText("Немає");
        departmentBox.getItems().add(null);
        departmentBox.getItems().addAll(departments);
        departmentBox.setPromptText("Немає");
        window.initOwner(owner);
        window.initModality(Modality.WINDOW_MODAL);
        createLayout();
    }

    /**
     * Відкриває порожню форму для нового працівника.
     * @param number номер, який підставляється за замовчуванням
     * @return {@code true}, якщо працівника додано
     */
    public boolean showForAdd(int number) {
        editing = false;
        numberField.setText(String.valueOf(number));
        datePicker.setValue(LocalDate.now());
        window.setTitle("Новий працівник");
        window.showAndWait();
        return saved;
    }

    /**
     * Відкриває форму з даними наявного працівника. Номер і керівника тут змінити не можна.
     * @param employee працівник, якого редагують
     * @return {@code true}, якщо зміни збережено
     */
    public boolean showForEdit(Employee employee) {
        editing = true;
        numberField.setText(String.valueOf(employee.getNumber()));
        numberField.setDisable(true);
        nameField.setText(employee.getName());
        jobField.setText(employee.getJob());
        datePicker.setValue(employee.getHireDate());
        if (employee.getSalary() != null) {
            salaryField.setText(employee.getSalary().toPlainString());
        }
        if (employee.getBonus() != null) {
            bonusField.setText(employee.getBonus().toPlainString());
        }
        for (Employee manager : managerBox.getItems()) {
            if (manager != null && employee.getManagerNumber() != null
                    && manager.getNumber() == employee.getManagerNumber()) {
                managerBox.setValue(manager);
            }
        }
        managerBox.setDisable(true);
        for (Department department : departmentBox.getItems()) {
            if (department != null && employee.getDepartmentNumber() != null
                    && department.getNumber() == employee.getDepartmentNumber()) {
                departmentBox.setValue(department);
            }
        }
        window.setTitle("Редагування працівника");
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

        managerBox.setPrefWidth(240);
        datePicker.setPrefWidth(240);
        // Якщо ввести неіснуючу дату, DatePicker мовчки повертає попередню. Тут поле натомість стає порожнім
        datePicker.setConverter(new LocalDateStringConverter(SHOW_FORMAT, READ_FORMAT) {
            @Override
            public LocalDate fromString(String text) {
                try {
                    return super.fromString(text);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });
        departmentBox.setPrefWidth(240);
        errorLabel.setTextFill(Color.FIREBRICK);
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(360);

        GridPane form = new GridPane();
        form.setPadding(new Insets(20));
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Номер:"), numberField);
        form.addRow(1, new Label("Ім'я:"), nameField);
        form.addRow(2, new Label("Посада:"), jobField);
        form.addRow(3, new Label("Керівник:"), managerBox);
        form.addRow(4, new Label("Прийнято:"), datePicker);
        form.addRow(5, new Label("Зарплата:"), salaryField);
        form.addRow(6, new Label("Премія:"), bonusField);
        form.addRow(7, new Label("Відділ:"), departmentBox);
        form.add(new HBox(10, saveButton, cancelButton), 1, 8);
        form.add(errorLabel, 0, 9, 2, 1);

        window.setScene(new Scene(form, 400, 440));
        window.setResizable(false);
    }

    /**
     * Перевіряє введені дані й записує працівника в базу.
     * Вікно закривається тільки після успішного збереження.
     */
    private void save() {
        errorLabel.setText("");
        try {
            Employee employee = readEmployee();
            employee.validate();
            if (editing) {
                if (!employeeDao.update(employee)) {
                    errorLabel.setText("Працівника вже немає в базі");
                    return;
                }
            } else {
                employeeDao.insert(employee);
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
     * Збирає працівника з полів форми.
     * @return працівник із введеними даними
     * @throws InvalidDataException якщо в числовому полі введено не число або дата неправильна
     */
    private Employee readEmployee() throws InvalidDataException {
        int number;
        try {
            number = Integer.parseInt(numberField.getText().trim());
        } catch (NumberFormatException e) {
            throw new InvalidDataException("Номер має бути цілим числом");
        }
        Integer managerNumber = null;
        if (managerBox.getValue() != null) {
            managerNumber = managerBox.getValue().getNumber();
        }
        Integer departmentNumber = null;
        if (departmentBox.getValue() != null) {
            departmentNumber = departmentBox.getValue().getNumber();
        }
        return new Employee(number, nameField.getText().trim(), jobField.getText().trim(), managerNumber,
                readDate(), readMoney(salaryField, "Зарплата"), readMoney(bonusField, "Премія"),
                departmentNumber);
    }

    /**
     * Читає дату з поля. Береться саме текст, бо дату можна не тільки вибрати
     * в календарі, а й надрукувати.
     * @return дата
     * @throws InvalidDataException якщо поле порожнє або такої дати немає
     */
    private LocalDate readDate() throws InvalidDataException {
        try {
            return LocalDate.parse(datePicker.getEditor().getText().trim(), READ_FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidDataException("Введіть справжню дату у форматі 26.12.2026");
        }
    }

    /**
     * Читає суму з поля. Дозволяє і крапку, і кому.
     * @param field поле форми
     * @param title назва поля для повідомлення
     * @return сума або {@code null}, якщо поле порожнє
     * @throws InvalidDataException якщо введено не число
     */
    private static BigDecimal readMoney(TextField field, String title) throws InvalidDataException {
        String text = field.getText().trim().replace(',', '.');
        if (text.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            throw new InvalidDataException(title + " має бути числом, наприклад 1500 або 1500.50");
        }
    }
}
