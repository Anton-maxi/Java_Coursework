package ua.sumdu.zboryk.coursework;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Головний клас JavaFX-застосунку: після запуску показує вікно входу.
 */
public class MainApp extends Application {
    /**
     * Викликається JavaFX після запуску програми.
     * @param stage головне вікно, яке створює JavaFX
     */
    @Override
    public void start(Stage stage) {
        LoginWindow loginWindow = new LoginWindow(stage);
        loginWindow.show();
    }
}
