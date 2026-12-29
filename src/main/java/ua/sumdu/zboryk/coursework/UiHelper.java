package ua.sumdu.zboryk.coursework;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * Спільні методи для всіх вкладок: стовпці таблиць, повідомлення і підтвердження.
 */
public class UiHelper {
    /**
     * Створює один стовпець таблиці.
     * @param title    заголовок стовпця
     * @param property назва поля: для {@code "name"} таблиця викличе {@code getName()}
     * @param width    ширина
     * @param <S>      клас, об'єкти якого показує таблиця
     * @param <T>      тип значення в стовпці
     * @return готовий стовпець
     */
    public static <S, T> TableColumn<S, T> createColumn(String title, String property, double width) {
        TableColumn<S, T> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setPrefWidth(width);
        return column;
    }

    /**
     * Питає підтвердження дії.
     * @param owner    вікно, над яким показується запитання
     * @param question текст запитання
     * @return {@code true}, якщо користувач натиснув OK
     */
    public static boolean confirm(Stage owner, String question) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, question);
        alert.initOwner(owner);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.setTitle("Підтвердження");
        alert.setHeaderText("Підтвердження");
        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && answer.get() == ButtonType.OK;
    }

    /**
     * Показує вікно зі звичайним повідомленням.
     * @param owner   вікно, над яким показується повідомлення
     * @param message текст
     */
    public static void showInfo(Stage owner, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.initOwner(owner);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.setTitle("Готово");
        alert.setHeaderText("Готово");
        alert.showAndWait();
    }

    /**
     * Показує вікно з повідомленням про помилку.
     * @param owner   вікно, над яким показується повідомлення
     * @param message текст помилки
     */
    public static void showError(Stage owner, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.initOwner(owner);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.setTitle("Помилка");
        alert.setHeaderText("Помилка");
        alert.showAndWait();
    }
}
