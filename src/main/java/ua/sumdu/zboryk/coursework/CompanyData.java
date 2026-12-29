package ua.sumdu.zboryk.coursework;

import java.util.List;

/**
 * Вміст JSON-файлу: усі відділи і всі працівники.
 */
public class CompanyData {
    private List<Department> departments;
    private List<Employee> employees;

    /**
     * Створює набір даних.
     * @param departments відділи
     * @param employees   працівники
     */
    public CompanyData(List<Department> departments, List<Employee> employees) {
        this.departments = departments;
        this.employees = employees;
    }

    /** Порожній конструктор потрібен бібліотеці Gson. */
    CompanyData() {
    }

    /**
     * Повертає відділи.
     * @return список відділів або {@code null}, якщо у файлі його немає
     */
    public List<Department> getDepartments() {
        return departments;
    }

    /**
     * Повертає працівників.
     * @return список працівників або {@code null}, якщо у файлі його немає
     */
    public List<Employee> getEmployees() {
        return employees;
    }
}
