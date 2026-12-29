package ua.sumdu.zboryk.coursework;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Вкладка «Вище середньої»: працівники, які отримують більше за середню зарплату
 * у своєму відділі, з вибором порядку сортування.
 */
public class SalaryPanel extends BorderPane {
    private static final String DESCENDING = "Спочатку найбільші";
    private static final String ASCENDING = "Спочатку найменші";

    private final EmployeeDao employeeDao;
    private final TableView<Employee> salaryTable = new TableView<>();
    private final ComboBox<String> orderBox = new ComboBox<>();
    private final Label countLabel = new Label();

    /**
     * Створює вкладку зі списком сортування зверху і таблицею під ним.
     * @param employeeDao запити до працівників
     * @param onOrder     дія після вибору іншого порядку сортування
     */
    public SalaryPanel(EmployeeDao employeeDao, Runnable onOrder) {
        this.employeeDao = employeeDao;
        orderBox.getItems().addAll(DESCENDING, ASCENDING);
        orderBox.setValue(DESCENDING);
        orderBox.setOnAction(event -> onOrder.run());

        HBox topPanel = new HBox(10, new Label("Сортування за зарплатою:"), orderBox, countLabel);
        topPanel.setPadding(new Insets(10));
        topPanel.setAlignment(Pos.CENTER_LEFT);

        createColumns();
        setTop(topPanel);
        setCenter(salaryTable);
    }

    /**
     * Завантажує список з бази у вибраному порядку.
     * @throws SQLException якщо запит не вдалося виконати
     */
    public void loadData() throws SQLException {
        boolean descending = DESCENDING.equals(orderBox.getValue());
        List<Employee> employees = employeeDao.findAboveAverage(descending);
        salaryTable.getItems().setAll(employees);
        countLabel.setText("Знайдено: " + employees.size());
    }

    /**
     * Створює стовпці таблиці.
     */
    private void createColumns() {
        TableColumn<Employee, Integer> numberColumn = UiHelper.createColumn("№", "number", 70);
        TableColumn<Employee, String> nameColumn = UiHelper.createColumn("Ім'я", "name", 160);
        TableColumn<Employee, String> jobColumn = UiHelper.createColumn("Посада", "job", 120);
        TableColumn<Employee, String> departmentColumn = UiHelper.createColumn("Відділ", "departmentName", 140);
        TableColumn<Employee, BigDecimal> salaryColumn = UiHelper.createColumn("Зарплата", "salary", 110);
        TableColumn<Employee, BigDecimal> averageColumn = UiHelper.createColumn("Середня у відділі", "departmentAverage", 150);

        salaryTable.getColumns().add(numberColumn);
        salaryTable.getColumns().add(nameColumn);
        salaryTable.getColumns().add(jobColumn);
        salaryTable.getColumns().add(departmentColumn);
        salaryTable.getColumns().add(salaryColumn);
        salaryTable.getColumns().add(averageColumn);
        salaryTable.setPlaceholder(new Label("Таких працівників немає"));
    }
}
