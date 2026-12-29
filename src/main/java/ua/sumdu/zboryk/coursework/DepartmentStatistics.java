package ua.sumdu.zboryk.coursework;

import java.math.BigDecimal;

/**
 * Показники одного відділу: кількість працівників і дані про зарплату.
 */
public class DepartmentStatistics {
    private final String name;
    private final String city;
    private final int employeeCount;
    private final BigDecimal averageSalary;
    private final BigDecimal minSalary;
    private final BigDecimal maxSalary;
    private final BigDecimal totalSalary;

    /**
     * Створює показники відділу.
     * @param name          назва відділу
     * @param city          місто або {@code null}
     * @param employeeCount кількість працівників
     * @param averageSalary середня зарплата
     * @param minSalary     найменша зарплата
     * @param maxSalary     найбільша зарплата
     * @param totalSalary   сума зарплат
     */
    public DepartmentStatistics(String name, String city, int employeeCount, BigDecimal averageSalary,
                                BigDecimal minSalary, BigDecimal maxSalary, BigDecimal totalSalary) {
        this.name = name;
        this.city = city;
        this.employeeCount = employeeCount;
        this.averageSalary = averageSalary;
        this.minSalary = minSalary;
        this.maxSalary = maxSalary;
        this.totalSalary = totalSalary;
    }

    /**
     * Повертає назву відділу.
     * @return назва
     */
    public String getName() {
        return name;
    }

    /**
     * Повертає місто відділу.
     * @return місто або {@code null}
     */
    public String getCity() {
        return city;
    }

    /**
     * Повертає кількість працівників.
     * @return кількість
     */
    public int getEmployeeCount() {
        return employeeCount;
    }

    /**
     * Повертає середню зарплату.
     * @return середня зарплата
     */
    public BigDecimal getAverageSalary() {
        return averageSalary;
    }

    /**
     * Повертає найменшу зарплату.
     * @return найменша зарплата
     */
    public BigDecimal getMinSalary() {
        return minSalary;
    }

    /**
     * Повертає найбільшу зарплату.
     * @return найбільша зарплата
     */
    public BigDecimal getMaxSalary() {
        return maxSalary;
    }

    /**
     * Повертає суму зарплат відділу.
     * @return сума зарплат
     */
    public BigDecimal getTotalSalary() {
        return totalSalary;
    }
}
