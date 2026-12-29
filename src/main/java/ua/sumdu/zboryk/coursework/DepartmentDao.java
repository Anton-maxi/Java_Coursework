package ua.sumdu.zboryk.coursework;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Запити до таблиці відділів {@code dept}.
 */
public class DepartmentDao {
    /** Запит на отримання всіх відділів. */
    private static final String SELECT_ALL_SQL = "SELECT deptno, dname, loc FROM dept ORDER BY deptno";

    /** Запит на додавання відділу. */
    private static final String INSERT_SQL = "INSERT INTO dept (deptno, dname, loc) VALUES (?, ?, ?)";
    /** Запит на зміну назви і міста відділу. */
    private static final String UPDATE_SQL = "UPDATE dept SET dname = ?, loc = ? WHERE deptno = ?";
    /** Запит на видалення відділу. */
    private static final String DELETE_SQL = "DELETE FROM dept WHERE deptno = ?";
    /** Запит кількості працівників відділу. */
    private static final String COUNT_EMPLOYEES_SQL = "SELECT count(*) FROM emp WHERE deptno = ?";
    /** Запит показників відділів, у яких є працівники. Спочатку найбільша середня зарплата. */
    private static final String SELECT_STATISTICS_SQL = "SELECT d.dname, d.loc, count(*) AS employee_count, "
            + "round(avg(e.sal), 2) AS avg_sal, min(e.sal) AS min_sal, max(e.sal) AS max_sal, sum(e.sal) AS sum_sal "
            + "FROM dept d "
            + "JOIN emp e ON e.deptno = d.deptno "
            + "WHERE e.sal IS NOT NULL "
            + "GROUP BY d.deptno, d.dname, d.loc "
            + "ORDER BY avg(e.sal) DESC";

    private final DatabaseManager db;

    /**
     * Створює об'єкт для роботи з відділами.
     * @param db підключення до бази даних
     */
    public DepartmentDao(DatabaseManager db) {
        this.db = db;
    }

    /**
     * Повертає всі відділи з бази.
     * @return список відділів, впорядкований за номером
     * @throws SQLException якщо запит не вдалося виконати
     */
    public List<Department> findAll() throws SQLException {
        List<Department> departments = new ArrayList<>();
        try (Connection c = db.openConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                departments.add(new Department(rs.getInt("deptno"), rs.getString("dname"), rs.getString("loc")));
            }
        }
        return departments;
    }

    /**
     * Додає відділ у базу.
     * @param department новий відділ
     * @throws SQLException якщо запит не вдалося виконати, наприклад номер або назва вже зайняті
     */
    public void insert(Department department) throws SQLException {
        try (Connection c = db.openConnection();
             PreparedStatement ps = c.prepareStatement(INSERT_SQL)) {
            ps.setInt(1, department.getNumber());
            ps.setString(2, department.getName());
            ps.setString(3, department.getCity());
            ps.executeUpdate();
        }
    }

    /**
     * Змінює назву і місто відділу. Відділ шукається за номером.
     * @param department відділ з новими даними
     * @return {@code true}, якщо відділ знайдено і змінено
     * @throws SQLException якщо запит не вдалося виконати
     */
    public boolean update(Department department) throws SQLException {
        try (Connection c = db.openConnection();
             PreparedStatement ps = c.prepareStatement(UPDATE_SQL)) {
            ps.setString(1, department.getName());
            ps.setString(2, department.getCity());
            ps.setInt(3, department.getNumber());
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Видаляє відділ.
     * @param number номер відділу
     * @return {@code true}, якщо відділ знайдено і видалено
     * @throws SQLException якщо запит не вдалося виконати, наприклад у відділі є працівники
     */
    public boolean delete(int number) throws SQLException {
        try (Connection c = db.openConnection();
             PreparedStatement ps = c.prepareStatement(DELETE_SQL)) {
            ps.setInt(1, number);
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Рахує працівників відділу.
     * @param number номер відділу
     * @return кількість працівників
     * @throws SQLException якщо запит не вдалося виконати
     */
    public int countEmployees(int number) throws SQLException {
        try (Connection c = db.openConnection();
             PreparedStatement ps = c.prepareStatement(COUNT_EMPLOYEES_SQL)) {
            ps.setInt(1, number);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /**
     * Рахує показники кожного відділу, у якому є працівники.
     * @return список показників, спочатку відділ із найбільшою середньою зарплатою
     * @throws SQLException якщо запит не вдалося виконати
     */
    public List<DepartmentStatistics> findStatistics() throws SQLException {
        List<DepartmentStatistics> statistics = new ArrayList<>();
        try (Connection c = db.openConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_STATISTICS_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                statistics.add(new DepartmentStatistics(
                        rs.getString("dname"),
                        rs.getString("loc"),
                        rs.getInt("employee_count"),
                        rs.getBigDecimal("avg_sal"),
                        rs.getBigDecimal("min_sal"),
                        rs.getBigDecimal("max_sal"),
                        rs.getBigDecimal("sum_sal")));
            }
        }
        return statistics;
    }
}
