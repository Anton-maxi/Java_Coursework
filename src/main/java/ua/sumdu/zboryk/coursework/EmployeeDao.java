package ua.sumdu.zboryk.coursework;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Запити до таблиці працівників {@code emp}.
 */
public class EmployeeDao {
    /**
     * Запит на отримання всіх працівників разом з ім'ям керівника і назвою відділу.
     * Використано LEFT JOIN, щоб не загубити працівників без керівника або без відділу.
     */
    private static final String SELECT_ALL_SQL = "SELECT e.empno, e.ename, e.job, e.mgr, e.hiredate, e.sal, e.comm, e.deptno, "
            + "m.ename AS manager_name, d.dname "
            + "FROM emp e "
            + "LEFT JOIN emp m ON e.mgr = m.empno "
            + "LEFT JOIN dept d ON e.deptno = d.deptno "
            + "ORDER BY e.empno";

    /**
     * Запит на отримання працівників із зарплатою, вищою за середню у своєму відділі.
     * Підзапит {@code a} рахує середню зарплату кожного відділу.
     */
    private static final String SELECT_ABOVE_AVERAGE_SQL = "SELECT e.empno, e.ename, e.job, e.mgr, e.hiredate, e.sal, e.comm, e.deptno, "
            + "m.ename AS manager_name, d.dname, round(a.avg_sal, 2) AS avg_sal "
            + "FROM emp e "
            + "JOIN (SELECT deptno, avg(sal) AS avg_sal FROM emp GROUP BY deptno) a ON e.deptno = a.deptno "
            + "JOIN dept d ON e.deptno = d.deptno "
            + "LEFT JOIN emp m ON e.mgr = m.empno "
            + "WHERE e.sal > a.avg_sal "
            + "ORDER BY e.sal";
    /** Запит на додавання працівника. */
    private static final String INSERT_SQL = "INSERT INTO emp (empno, ename, job, mgr, hiredate, sal, comm, deptno) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    /** Запит на зміну даних працівника. Керівник тут не змінюється. */
    private static final String UPDATE_SQL = "UPDATE emp SET ename = ?, job = ?, hiredate = ?, sal = ?, comm = ?, deptno = ? "
            + "WHERE empno = ?";
    /** Запит на зміну керівника. */
    private static final String UPDATE_MANAGER_SQL = "UPDATE emp SET mgr = ? WHERE empno = ?";
    /** Запит на видалення працівника. */
    private static final String DELETE_SQL = "DELETE FROM emp WHERE empno = ?";
    /** Запит кількості підлеглих. */
    private static final String COUNT_SUBORDINATES_SQL = "SELECT count(*) FROM emp WHERE mgr = ?";
    /** Запит наступного вільного номера. */
    private static final String NEXT_NUMBER_SQL = "SELECT COALESCE(max(empno), 0) + 1 FROM emp";

    private final DatabaseManager db;

    /**
     * Створює об'єкт для роботи з працівниками.
     * @param db підключення до бази даних
     */
    public EmployeeDao(DatabaseManager db) {
        this.db = db;
    }

    /**
     * Повертає всіх працівників з бази.
     * @return список працівників, впорядкований за номером
     * @throws SQLException якщо запит не вдалося виконати
     */
    public List<Employee> findAll() throws SQLException {
        List<Employee> employees = new ArrayList<>();
        try (Connection c = db.openConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                employees.add(readEmployee(rs));
            }
        }
        return employees;
    }

    /**
     * Повертає працівників, які отримують більше за середню зарплату у своєму відділі.
     * @param descending {@code true}, щоб спочатку йшли найбільші зарплати
     * @return список, впорядкований за зарплатою
     * @throws SQLException якщо запит не вдалося виконати
     */
    public List<Employee> findAboveAverage(boolean descending) throws SQLException {
        String sql = SELECT_ABOVE_AVERAGE_SQL;
        if (descending) {
            sql += " DESC";
        }
        // Працівники з однаковою зарплатою йдуть за номером
        sql += ", e.empno";
        List<Employee> employees = new ArrayList<>();
        try (Connection c = db.openConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Employee employee = readEmployee(rs);
                employee.setDepartmentAverage(rs.getBigDecimal("avg_sal"));
                employees.add(employee);
            }
        }
        return employees;
    }

    /**
     * Створює працівника з поточного рядка результату запиту.
     * @param rs результат запиту, встановлений на потрібний рядок
     * @return працівник
     * @throws SQLException якщо значення не вдалося прочитати
     */
    private static Employee readEmployee(ResultSet rs) throws SQLException {
        Employee employee = new Employee(
                rs.getInt("empno"),
                rs.getString("ename"),
                rs.getString("job"),
                readInteger(rs, "mgr"),
                rs.getObject("hiredate", LocalDate.class),
                rs.getBigDecimal("sal"),
                rs.getBigDecimal("comm"),
                readInteger(rs, "deptno"));
        employee.setManagerName(rs.getString("manager_name"));
        employee.setDepartmentName(rs.getString("dname"));
        return employee;
    }

    /**
     * Читає ціле число, яке в базі може бути порожнім. Звичайний {@code getInt()}
     * для NULL повертає 0, тому додатково перевіряється {@code wasNull()}.
     * @param rs     результат запиту
     * @param column назва стовпця
     * @return число або {@code null}
     * @throws SQLException якщо значення не вдалося прочитати
     */
    private static Integer readInteger(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        if (rs.wasNull()) {
            return null;
        }
        return value;
    }

    /**
     * Додає працівника в базу.
     * @param employee новий працівник
     * @throws SQLException якщо запит не вдалося виконати, наприклад номер уже зайнятий
     */
    public void insert(Employee employee) throws SQLException {
        try (Connection c = db.openConnection();
             PreparedStatement ps = c.prepareStatement(INSERT_SQL)) {
            ps.setInt(1, employee.getNumber());
            ps.setString(2, employee.getName());
            ps.setString(3, employee.getJob());
            ps.setObject(4, employee.getManagerNumber(), Types.INTEGER);
            ps.setObject(5, employee.getHireDate());
            ps.setBigDecimal(6, employee.getSalary());
            ps.setBigDecimal(7, employee.getBonus());
            ps.setObject(8, employee.getDepartmentNumber(), Types.INTEGER);
            ps.executeUpdate();
        }
    }

    /**
     * Змінює дані працівника. Працівник шукається за номером.
     * @param employee працівник з новими даними
     * @return {@code true}, якщо працівника знайдено і змінено
     * @throws SQLException якщо запит не вдалося виконати
     */
    public boolean update(Employee employee) throws SQLException {
        try (Connection c = db.openConnection();
             PreparedStatement ps = c.prepareStatement(UPDATE_SQL)) {
            ps.setString(1, employee.getName());
            ps.setString(2, employee.getJob());
            ps.setObject(3, employee.getHireDate());
            ps.setBigDecimal(4, employee.getSalary());
            ps.setBigDecimal(5, employee.getBonus());
            ps.setObject(6, employee.getDepartmentNumber(), Types.INTEGER);
            ps.setInt(7, employee.getNumber());
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Видаляє працівника. Спочатку треба перевірити {@link #countSubordinates(int)}, бо
     * в базі стоїть ON DELETE CASCADE і разом із керівником зникли б усі його підлеглі.
     * @param number номер працівника
     * @return {@code true}, якщо працівника знайдено і видалено
     * @throws SQLException якщо запит не вдалося виконати
     */
    public boolean delete(int number) throws SQLException {
        try (Connection c = db.openConnection();
             PreparedStatement ps = c.prepareStatement(DELETE_SQL)) {
            ps.setInt(1, number);
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Рахує, скільки працівників мають цього працівника керівником.
     * @param number номер працівника
     * @return кількість підлеглих
     * @throws SQLException якщо запит не вдалося виконати
     */
    public int countSubordinates(int number) throws SQLException {
        try (Connection c = db.openConnection();
             PreparedStatement ps = c.prepareStatement(COUNT_SUBORDINATES_SQL)) {
            ps.setInt(1, number);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /**
     * Підбирає номер для нового працівника: найбільший наявний плюс 1.
     * @return вільний номер
     * @throws SQLException якщо запит не вдалося виконати
     */
    public int findNextNumber() throws SQLException {
        try (Connection c = db.openConnection();
             PreparedStatement ps = c.prepareStatement(NEXT_NUMBER_SQL);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /**
     * Змінює безпосереднього керівника працівника.
     * @param number        номер працівника
     * @param managerNumber номер нового керівника або {@code null}, якщо керівника не буде
     * @return {@code true}, якщо працівника знайдено і змінено
     * @throws SQLException якщо запит не вдалося виконати
     */
    public boolean updateManager(int number, Integer managerNumber) throws SQLException {
        try (Connection c = db.openConnection();
             PreparedStatement ps = c.prepareStatement(UPDATE_MANAGER_SQL)) {
            ps.setObject(1, managerNumber, Types.INTEGER);
            ps.setInt(2, number);
            return ps.executeUpdate() == 1;
        }
    }
}
