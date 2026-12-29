package ua.sumdu.zboryk.coursework;

/**
 * Виняток, який означає, що користувач увів некоректні дані.
 * Повідомлення винятку показується користувачеві.
 */
public class InvalidDataException extends Exception {
    /**
     * Створює виняток із поясненням.
     * @param message що саме введено неправильно
     */
    public InvalidDataException(String message) {
        super(message);
    }
}
