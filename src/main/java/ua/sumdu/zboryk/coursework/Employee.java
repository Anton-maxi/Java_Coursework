package ua.sumdu.zboryk.coursework;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Працівник: один рядок таблиці {@code emp}. Додатково зберігає ім'я керівника
 * та назву відділу, щоб показувати їх у таблиці замість самих номерів.
 * Поля, які в базі можуть бути порожніми, мають значення {@code null}.
 * Поля з позначкою {@code transient} потрібні лише для показу і в JSON-файл не записуються.
 */
public class Employee {
    /** Найбільша довжина імені, яку вміщує таблиця. */
    private static final int MAX_NAME_LENGTH = 20;
    /** Найбільша довжина посади, яку вміщує таблиця. */
    private static final int MAX_JOB_LENGTH = 9;
    /** Найбільша сума, яку вміщують стовпці зарплати і премії. */
    private static final BigDecimal MAX_MONEY = new BigDecimal("99999.99");

    private int number;
    private String name;
    private String job;
    private Integer managerNumber;
    private transient String managerName;
    private LocalDate hireDate;
    private BigDecimal salary;
    private BigDecimal bonus;
    private Integer departmentNumber;
    private transient String departmentName;
    private transient BigDecimal departmentAverage;

    /**
     * Створює працівника з даними таблиці {@code emp}.
     * @param number           номер працівника
     * @param name             ім'я
     * @param job              посада
     * @param managerNumber    номер керівника або {@code null}
     * @param hireDate         дата прийняття на роботу
     * @param salary           зарплата
     * @param bonus            премія або {@code null}
     * @param departmentNumber номер відділу або {@code null}
     */
    public Employee(int number, String name, String job, Integer managerNumber, LocalDate hireDate,
                    BigDecimal salary, BigDecimal bonus, Integer departmentNumber) {
        this.number = number;
        this.name = name;
        this.job = job;
        this.managerNumber = managerNumber;
        this.hireDate = hireDate;
        this.salary = salary;
        this.bonus = bonus;
        this.departmentNumber = departmentNumber;
    }

    /** Порожній конструктор потрібен бібліотеці Gson. */
    Employee() {
    }

    /**
     * Повертає номер працівника.
     * @return номер
     */
    public int getNumber() {
        return number;
    }

    /**
     * Повертає ім'я працівника.
     * @return ім'я
     */
    public String getName() {
        return name;
    }

    /**
     * Повертає посаду.
     * @return посада
     */
    public String getJob() {
        return job;
    }

    /**
     * Повертає номер керівника.
     * @return номер або {@code null}, якщо керівника немає
     */
    public Integer getManagerNumber() {
        return managerNumber;
    }

    /**
     * Повертає ім'я керівника.
     * @return ім'я або {@code null}, якщо керівника немає
     */
    public String getManagerName() {
        return managerName;
    }

    /**
     * Повертає дату прийняття на роботу.
     * @return дата
     */
    public LocalDate getHireDate() {
        return hireDate;
    }

    /**
     * Повертає зарплату.
     * @return зарплата
     */
    public BigDecimal getSalary() {
        return salary;
    }

    /**
     * Повертає премію.
     * @return премія або {@code null}
     */
    public BigDecimal getBonus() {
        return bonus;
    }

    /**
     * Повертає номер відділу.
     * @return номер або {@code null}, якщо відділу немає
     */
    public Integer getDepartmentNumber() {
        return departmentNumber;
    }

    /**
     * Повертає назву відділу.
     * @return назва або {@code null}, якщо відділу немає
     */
    public String getDepartmentName() {
        return departmentName;
    }

    /**
     * Змінює ім'я керівника, яке показується в таблиці.
     * @param managerName ім'я або {@code null}
     */
    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }

    /**
     * Змінює назву відділу, яка показується в таблиці.
     * @param departmentName назва або {@code null}
     */
    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    /**
     * Повертає середню зарплату у відділі працівника.
     * @return середня зарплата або {@code null}, якщо її не рахували
     */
    public BigDecimal getDepartmentAverage() {
        return departmentAverage;
    }

    /**
     * Зберігає середню зарплату у відділі працівника.
     * @param departmentAverage середня зарплата
     */
    public void setDepartmentAverage(BigDecimal departmentAverage) {
        this.departmentAverage = departmentAverage;
    }

    /**
     * Перевіряє, що дані працівника коректні і вміщуються в таблицю {@code emp}.
     * @throws InvalidDataException якщо якесь значення неправильне
     */
    public void validate() throws InvalidDataException {
        if (number < 1 || number > 9999) {
            throw new InvalidDataException("Номер має бути від 1 до 9999");
        }
        if (name == null || name.isBlank() || name.length() > MAX_NAME_LENGTH) {
            throw new InvalidDataException("Ім'я має містити від 1 до " + MAX_NAME_LENGTH + " символів");
        }
        if (job == null || job.isBlank() || job.length() > MAX_JOB_LENGTH) {
            throw new InvalidDataException("Посада має містити від 1 до " + MAX_JOB_LENGTH + " символів");
        }
        if (hireDate == null) {
            throw new InvalidDataException("Виберіть дату прийняття на роботу");
        }
        if (hireDate.isAfter(LocalDate.now())) {
            throw new InvalidDataException("Дата прийняття не може бути в майбутньому");
        }
        if (salary == null || salary.signum() <= 0) {
            throw new InvalidDataException("Зарплата має бути більшою за 0");
        }
        checkMoney(salary, "Зарплата");
        if (bonus != null) {
            if (bonus.signum() < 0) {
                throw new InvalidDataException("Премія не може бути від'ємною");
            }
            checkMoney(bonus, "Премія");
        }
        if (departmentNumber != null && departmentNumber > 99) {
            throw new InvalidDataException("У таблиці працівників номер відділу має не більше 2 цифр, тому відділ "
                    + departmentNumber + " вибрати не можна");
        }
    }

    /**
     * Перевіряє, що сума не завелика і має не більше двох знаків після коми.
     * @param value сума
     * @param title назва поля для повідомлення
     * @throws InvalidDataException якщо сума не підходить
     */
    private static void checkMoney(BigDecimal value, String title) throws InvalidDataException {
        if (value.compareTo(MAX_MONEY) > 0) {
            throw new InvalidDataException(title + " не може бути більшою за " + MAX_MONEY);
        }
        if (value.stripTrailingZeros().scale() > 2) {
            throw new InvalidDataException(title + " може мати не більше 2 цифр після коми");
        }
    }

    /**
     * Повертає короткий опис для випадаючих списків.
     * @return номер та ім'я
     */
    @Override
    public String toString() {
        return number + " " + name;
    }
}
