package ua.sumdu.zboryk.coursework;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Вкладка «Статистика»: відділ із найбільшою середньою зарплатою
 * і таблиця показників усіх відділів для порівняння.
 */
public class StatisticsPanel extends BorderPane {
    private final DepartmentDao departmentDao;
    private final Label bestLabel = new Label();
    private final TableView<DepartmentStatistics> statisticsTable = new TableView<>();

    /**
     * Створює вкладку з результатом зверху і таблицею під ним.
     * @param departmentDao запити до відділів
     */
    public StatisticsPanel(DepartmentDao departmentDao) {
        this.departmentDao = departmentDao;
        bestLabel.setFont(Font.font(null, FontWeight.BOLD, 14));
        bestLabel.setPadding(new Insets(15, 10, 15, 10));
        createColumns();
        setTop(bestLabel);
        setCenter(statisticsTable);
    }

    /**
     * Завантажує показники відділів з бази.
     * @throws SQLException якщо запит не вдалося виконати
     */
    public void loadData() throws SQLException {
        List<DepartmentStatistics> statistics = departmentDao.findStatistics();
        statisticsTable.getItems().setAll(statistics);
        bestLabel.setText(getBestText(statistics));
    }

    /**
     * Визначає відділ із найбільшою середньою зарплатою. Список уже впорядкований за
     * середньою зарплатою, тому найкращий відділ перший. Якщо кілька відділів мають
     * однакову найбільшу середню, показуються всі.
     * @param statistics показники відділів, спочатку найбільша середня зарплата
     * @return текст для користувача
     */
    private static String getBestText(List<DepartmentStatistics> statistics) {
        if (statistics.isEmpty()) {
            return "У відділах немає працівників";
        }
        BigDecimal best = statistics.get(0).getAverageSalary();
        String names = "";
        for (DepartmentStatistics department : statistics) {
            if (department.getAverageSalary().compareTo(best) == 0) {
                if (!names.isEmpty()) {
                    names += ", ";
                }
                names += department.getName();
            }
        }
        return "Найбільша середня зарплата: " + names + " (" + best + ")";
    }

    /**
     * Створює стовпці таблиці.
     */
    private void createColumns() {
        TableColumn<DepartmentStatistics, String> nameColumn = UiHelper.createColumn("Відділ", "name", 150);
        TableColumn<DepartmentStatistics, String> cityColumn = UiHelper.createColumn("Місто", "city", 140);
        TableColumn<DepartmentStatistics, Integer> countColumn = UiHelper.createColumn("Працівників", "employeeCount", 110);
        TableColumn<DepartmentStatistics, BigDecimal> averageColumn = UiHelper.createColumn("Середня зарплата", "averageSalary", 150);
        TableColumn<DepartmentStatistics, BigDecimal> minColumn = UiHelper.createColumn("Найменша", "minSalary", 110);
        TableColumn<DepartmentStatistics, BigDecimal> maxColumn = UiHelper.createColumn("Найбільша", "maxSalary", 110);
        TableColumn<DepartmentStatistics, BigDecimal> totalColumn = UiHelper.createColumn("Сума зарплат", "totalSalary", 130);

        statisticsTable.getColumns().add(nameColumn);
        statisticsTable.getColumns().add(cityColumn);
        statisticsTable.getColumns().add(countColumn);
        statisticsTable.getColumns().add(averageColumn);
        statisticsTable.getColumns().add(minColumn);
        statisticsTable.getColumns().add(maxColumn);
        statisticsTable.getColumns().add(totalColumn);
        statisticsTable.setPlaceholder(new Label("Даних немає"));
    }
}
