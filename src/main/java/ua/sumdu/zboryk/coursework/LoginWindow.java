package ua.sumdu.zboryk.coursework;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.sql.SQLException;

/**
 * Вікно входу: користувач вводить адресу бази, логін і пароль.
 * Якщо підключитися вдалося, відкривається головне вікно.
 */
public class LoginWindow {
    /** Адреса бази, яка підставляється в поле за замовчуванням. */
    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/coursework";

    private final Stage stage;
    private final TextField urlField = new TextField(DEFAULT_URL);
    private final TextField userField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Label errorLabel = new Label();

    /**
     * Створює вікно входу.
     * @param stage вікно програми, у якому показується форма
     */
    public LoginWindow(Stage stage) {
        this.stage = stage;
    }

    /**
     * Розміщує поля та кнопку у вікні й показує його.
     */
    public void show() {
        Button loginButton = new Button("Увійти");
        loginButton.setDefaultButton(true);
        loginButton.setOnAction(event -> login());

        errorLabel.setTextFill(Color.FIREBRICK);
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(420);
        urlField.setPrefWidth(320);

        GridPane form = new GridPane();
        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(20));
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("База даних:"), 0, 0);
        form.add(urlField, 1, 0);
        form.add(new Label("Логін:"), 0, 1);
        form.add(userField, 1, 1);
        form.add(new Label("Пароль:"), 0, 2);
        form.add(passwordField, 1, 2);
        form.add(loginButton, 1, 3);
        form.add(errorLabel, 0, 4, 2, 1);

        stage.setTitle("Вхід до бази даних");
        stage.setScene(new Scene(form, 480, 270));
        stage.show();
        userField.requestFocus();
    }

    /**
     * Перевіряє введені дані та пробує підключитися до бази.
     * У разі помилки показує повідомлення у вікні, програма продовжує працювати.
     */
    private void login() {
        String url = urlField.getText().trim();
        String user = userField.getText().trim();
        String password = passwordField.getText();
        errorLabel.setText("");

        if (url.isEmpty() || user.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Заповніть усі поля");
            return;
        }

        try {
            DatabaseManager db = new DatabaseManager(url, user, password);
            String databaseName = db.checkConnection();
            MainWindow mainWindow = new MainWindow(stage, db, databaseName);
            mainWindow.show();
        } catch (SQLException e) {
            passwordField.clear();
            errorLabel.setText(getErrorText(e));
        }
    }

    /**
     * Перетворює помилку підключення на зрозуміле повідомлення за кодом SQLState.
     * @param e помилка, яку повернув драйвер
     * @return текст для користувача
     */
    private static String getErrorText(SQLException e) {
        String state = e.getSQLState();
        if (state == null) {
            return "Не вдалося підключитися: " + e.getMessage();
        }
        switch (state) {
            case "28P01":
            case "28000":
                return "Неправильний логін або пароль";
            case "3D000":
                return "Такої бази даних не існує";
            case "08001":
                return "Сервер недоступний. Перевірте адресу і чи запущено PostgreSQL";
            default:
                return "Не вдалося підключитися: " + e.getMessage();
        }
    }
}
