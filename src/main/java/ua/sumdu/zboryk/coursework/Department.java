package ua.sumdu.zboryk.coursework;

/**
 * Відділ: один рядок таблиці {@code dept}.
 */
public class Department {
    /** Найбільша довжина назви, яку вміщує таблиця. */
    private static final int MAX_NAME_LENGTH = 14;
    /** Найбільша довжина міста, яку вміщує таблиця. */
    private static final int MAX_CITY_LENGTH = 13;

    private int number;
    private String name;
    private String city;

    /**
     * Створює відділ.
     * @param number номер відділу
     * @param name   назва
     * @param city   місто, може бути {@code null}
     */
    public Department(int number, String name, String city) {
        this.number = number;
        this.name = name;
        this.city = city;
    }

    /** Порожній конструктор потрібен бібліотеці Gson. */
    Department() {
    }

    /**
     * Повертає номер відділу.
     * @return номер
     */
    public int getNumber() {
        return number;
    }

    /**
     * Повертає назву відділу.
     * @return назва
     */
    public String getName() {
        return name;
    }

    /**
     * Повертає місто відділу.
     * @return місто або {@code null}
     */
    public String getCity() {
        return city;
    }

    /**
     * Повертає короткий опис для випадаючих списків.
     * @return номер та назва
     */
    @Override
    public String toString() {
        return number + " " + name;
    }

    /**
     * Перевіряє, що дані відділу коректні і вміщуються в таблицю {@code dept}.
     * @throws InvalidDataException якщо якесь значення неправильне
     */
    public void validate() throws InvalidDataException {
        if (number < 1 || number > 999) {
            throw new InvalidDataException("Номер має бути від 1 до 999");
        }
        if (name == null || name.isBlank() || name.length() > MAX_NAME_LENGTH) {
            throw new InvalidDataException("Назва має містити від 1 до " + MAX_NAME_LENGTH + " символів");
        }
        if (city != null && city.length() > MAX_CITY_LENGTH) {
            throw new InvalidDataException("Місто має містити не більше " + MAX_CITY_LENGTH + " символів");
        }
    }
}
