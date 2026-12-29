package ua.sumdu.zboryk.coursework;

import java.util.List;

/**
 * Перевірка підпорядкування працівників: не дає утворити замкнене коло керівників.
 */
public class HierarchyChecker {
    /**
     * Перевіряє, чи підпорядковується вибраний керівник цьому працівнику, напряму або через
     * інших. Для цього йде від вибраного керівника вгору: до його керівника, потім до
     * наступного, доки керівники не закінчаться. Кількість кроків обмежена кількістю працівників.
     * @param number        номер працівника
     * @param managerNumber номер вибраного керівника або {@code null}
     * @param employees     усі працівники
     * @return {@code true}, якщо вийшло б замкнене коло
     */
    public static boolean isSubordinate(int number, Integer managerNumber, List<Employee> employees) {
        Integer current = managerNumber;
        for (int i = 0; i < employees.size() && current != null; i++) {
            if (current == number) {
                return true;
            }
            current = findManagerNumber(current, employees);
        }
        return false;
    }

    /**
     * Знаходить номер керівника працівника у списку.
     * @param number    номер працівника
     * @param employees усі працівники
     * @return номер його керівника або {@code null}
     */
    private static Integer findManagerNumber(int number, List<Employee> employees) {
        for (Employee item : employees) {
            if (item.getNumber() == number) {
                return item.getManagerNumber();
            }
        }
        return null;
    }
}
