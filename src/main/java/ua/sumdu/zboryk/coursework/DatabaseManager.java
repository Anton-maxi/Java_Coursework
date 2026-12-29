package ua.sumdu.zboryk.coursework;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Клас для підключення до бази даних PostgreSQL через JDBC.
 * Зберігає адресу бази, логін і пароль, які користувач увів у вікні входу.
 */
public class DatabaseManager {
    /** Скільки секунд чекати на відповідь сервера під час підключення. */
    private static final int LOGIN_TIMEOUT = 5;

    /** Адреса бази даних у форматі JDBC. */
    private final String url;
    /** Ім'я користувача бази даних. */
    private final String user;
    /** Пароль користувача бази даних. */
    private final String password;

    /**
     * Створює об'єкт із параметрами підключення. Саме підключення тут ще не відкривається.
     * @param url      адреса бази даних
     * @param user     ім'я користувача
     * @param password пароль
     */
    public DatabaseManager(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
        DriverManager.setLoginTimeout(LOGIN_TIMEOUT);
    }

    /**
     * Відкриває нове з'єднання з базою.
     * @return відкрите з'єднання, яке потрібно закрити після використання
     * @throws SQLException якщо база недоступна або дані входу неправильні
     */
    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Перевіряє, що до бази можна підключитися: відкриває і одразу закриває з'єднання.
     * @return назва бази даних
     * @throws SQLException якщо підключитися не вдалося
     */
    public String checkConnection() throws SQLException {
        try (Connection c = openConnection()) {
            return c.getCatalog();
        }
    }

    /**
     * Повертає ім'я користувача бази даних.
     * @return ім'я користувача
     */
    public String getUser() {
        return user;
    }

    /**
     * Перетворює помилку виконання запиту на зрозуміле повідомлення за кодом SQLState.
     * @param e помилка бази даних
     * @return текст для користувача
     */
    public static String getErrorText(SQLException e) {
        String state = e.getSQLState();
        if (state == null) {
            return "Помилка бази даних: " + e.getMessage();
        }
        switch (state) {
            case "23505":
                return "Запис із таким номером або назвою вже існує";
            case "23503":
                return "Пов'язаного запису не існує або на цей запис посилаються інші";
            case "08001":
            case "08006":
                return "Втрачено зв'язок із сервером бази даних";
            default:
                return "Помилка бази даних: " + e.getMessage();
        }
    }
}
