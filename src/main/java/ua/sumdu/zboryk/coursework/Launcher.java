package ua.sumdu.zboryk.coursework;

import javafx.application.Application;

/**
 * Точка входу в програму. Запуск винесено в окремий клас, бо Java не дає запустити
 * напряму клас, що успадковує {@link Application}, якщо JavaFX підключено через Maven.
 */
public class Launcher {
    /**
     * Запускає JavaFX-застосунок {@link MainApp}.
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }
}
