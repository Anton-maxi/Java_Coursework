package ua.sumdu.zboryk.coursework;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Записує в базу дані з JSON-файлу. Записи з наявними номерами оновлюються, нові додаються,
 * решта записів бази не змінюється. Усе виконується однією транзакцією: або записується
 * все, або нічого.
 */
public class DataImporter {
    /** Додає відділ, а якщо такий номер уже є, оновлює його. */
    private static final String SAVE_DEPARTMENT_SQL = "INSERT INTO dept (deptno, dname, loc) VALUES (?, ?, ?) "
            + "ON CONFLICT (deptno) DO UPDATE SET dname = EXCLUDED.dname, loc = EXCLUDED.loc";
    /** Додає працівника, а якщо такий номер уже є, оновлює його. Керівник записується окремо. */
    private static final String SAVE_EMPLOYEE_SQL = "INSERT INTO emp (empno, ename, job, hiredate, sal, comm, deptno) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?) "
            + "ON CONFLICT (empno) DO UPDATE SET ename = EXCLUDED.ename, job = EXCLUDED.job, "
            + "hiredate = EXCLUDED.hiredate, sal = EXCLUDED.sal, comm = EXCLUDED.comm, deptno = EXCLUDED.deptno";
    /** Записує керівника працівника. */
    private static final String SAVE_MANAGER_SQL = "UPDATE emp SET mgr = ? WHERE empno = ?";

    private final DatabaseManager db;
    private final EmployeeDao employeeDao;
    private final DepartmentDao departmentDao;

    /**
     * Створює об'єкт для імпорту.
     * @param db            підключення до бази даних
     * @param employeeDao   запити до працівників
     * @param departmentDao запити до відділів
     */
    public DataImporter(DatabaseManager db, EmployeeDao employeeDao, DepartmentDao departmentDao) {
        this.db = db;
        this.employeeDao = employeeDao;
        this.departmentDao = departmentDao;
    }

    /**
     * Перевіряє дані з файлу і записує їх у базу однією транзакцією.
     * @param data відділи і працівники з файлу
     * @throws InvalidDataException якщо у файлі є неправильні дані
     * @throws SQLException         якщо запис не вдався, база при цьому лишається без змін
     */
    public void importData(CompanyData data) throws InvalidDataException, SQLException {
        checkDepartments(data.getDepartments());
        checkEmployees(data);

        try (Connection c = db.openConnection()) {
            c.setAutoCommit(false);
            try {
                saveDepartments(c, data.getDepartments());
                saveEmployees(c, data.getEmployees());
                saveManagers(c, data.getEmployees());
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /**
     * Перевіряє відділи з файлу: правильні значення і номери без повторів.
     * @param departments відділи з файлу
     * @throws InvalidDataException якщо знайдено помилку
     */
    private static void checkDepartments(List<Department> departments) throws InvalidDataException {
        List<Integer> numbers = new ArrayList<>();
        for (Department department : departments) {
            if (department == null) {
                throw new InvalidDataException("У списку відділів є порожній запис");
            }
            try {
                department.validate();
            } catch (InvalidDataException e) {
                throw new InvalidDataException("Відділ " + department + ": " + e.getMessage());
            }
            if (numbers.contains(department.getNumber())) {
                throw new InvalidDataException("Номер відділу " + department.getNumber() + " повторюється у файлі");
            }
            numbers.add(department.getNumber());
        }
    }

    /**
     * Перевіряє працівників з файлу: правильні значення, номери без повторів, а також чи існують
     * їхні відділи й керівники (у файлі або в базі) і чи не утворюють керівники замкнене коло.
     * @param data відділи і працівники з файлу
     * @throws InvalidDataException якщо знайдено помилку
     * @throws SQLException         якщо не вдалося прочитати дані з бази
     */
    private void checkEmployees(CompanyData data) throws InvalidDataException, SQLException {
        List<Integer> departmentNumbers = new ArrayList<>();
        for (Department department : data.getDepartments()) {
            departmentNumbers.add(department.getNumber());
        }
        for (Department department : departmentDao.findAll()) {
            departmentNumbers.add(department.getNumber());
        }

        List<Integer> employeeNumbers = new ArrayList<>();
        for (Employee employee : data.getEmployees()) {
            if (employee == null) {
                throw new InvalidDataException("У списку працівників є порожній запис");
            }
            try {
                employee.validate();
            } catch (InvalidDataException e) {
                throw new InvalidDataException("Працівник " + employee + ": " + e.getMessage());
            }
            if (employeeNumbers.contains(employee.getNumber())) {
                throw new InvalidDataException("Номер працівника " + employee.getNumber() + " повторюється у файлі");
            }
            if (employee.getDepartmentNumber() != null && !departmentNumbers.contains(employee.getDepartmentNumber())) {
                throw new InvalidDataException("Працівник " + employee + ": відділу " + employee.getDepartmentNumber() + " не існує");
            }
            employeeNumbers.add(employee.getNumber());
        }

        // Так виглядатимуть працівники після імпорту: усі з файлу і решта з бази
        List<Employee> allEmployees = new ArrayList<>(data.getEmployees());
        for (Employee employee : employeeDao.findAll()) {
            if (!employeeNumbers.contains(employee.getNumber())) {
                allEmployees.add(employee);
                employeeNumbers.add(employee.getNumber());
            }
        }
        for (Employee employee : data.getEmployees()) {
            Integer managerNumber = employee.getManagerNumber();
            if (managerNumber != null && !employeeNumbers.contains(managerNumber)) {
                throw new InvalidDataException("Працівник " + employee + ": керівника " + managerNumber + " не існує");
            }
            if (HierarchyChecker.isSubordinate(employee.getNumber(), managerNumber, allEmployees)) {
                throw new InvalidDataException("Працівник " + employee + ": керівники утворюють замкнене коло");
            }
        }
    }

    /**
     * Записує відділи.
     * @param c           з'єднання, у якому відкрито транзакцію
     * @param departments відділи з файлу
     * @throws SQLException якщо запит не вдалося виконати
     */
    private static void saveDepartments(Connection c, List<Department> departments) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SAVE_DEPARTMENT_SQL)) {
            for (Department department : departments) {
                ps.setInt(1, department.getNumber());
                ps.setString(2, department.getName());
                ps.setString(3, department.getCity());
                ps.executeUpdate();
            }
        }
    }

    /**
     * Записує працівників без керівників, бо керівник може стояти у файлі нижче за підлеглого.
     * @param c         з'єднання, у якому відкрито транзакцію
     * @param employees працівники з файлу
     * @throws SQLException якщо запит не вдалося виконати
     */
    private static void saveEmployees(Connection c, List<Employee> employees) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SAVE_EMPLOYEE_SQL)) {
            for (Employee employee : employees) {
                ps.setInt(1, employee.getNumber());
                ps.setString(2, employee.getName());
                ps.setString(3, employee.getJob());
                ps.setObject(4, employee.getHireDate());
                ps.setBigDecimal(5, employee.getSalary());
                ps.setBigDecimal(6, employee.getBonus());
                ps.setObject(7, employee.getDepartmentNumber(), Types.INTEGER);
                ps.executeUpdate();
            }
        }
    }

    /**
     * Записує керівників, коли всі працівники вже є в базі.
     * @param c         з'єднання, у якому відкрито транзакцію
     * @param employees працівники з файлу
     * @throws SQLException якщо запит не вдалося виконати
     */
    private static void saveManagers(Connection c, List<Employee> employees) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SAVE_MANAGER_SQL)) {
            for (Employee employee : employees) {
                ps.setObject(1, employee.getManagerNumber(), Types.INTEGER);
                ps.setInt(2, employee.getNumber());
                ps.executeUpdate();
            }
        }
    }
}
