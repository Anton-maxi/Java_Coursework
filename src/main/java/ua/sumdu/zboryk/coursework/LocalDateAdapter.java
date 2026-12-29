package ua.sumdu.zboryk.coursework;

import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Пояснює Gson, як записувати і читати дату: текстом у форматі {@code 2026-12-26}.
 * Сама бібліотека не вміє працювати з {@link LocalDate}.
 */
public class LocalDateAdapter extends TypeAdapter<LocalDate> {
    /**
     * Записує дату у файл.
     * @param out  куди записувати
     * @param date дата або {@code null}
     * @throws IOException якщо записати не вдалося
     */
    @Override
    public void write(JsonWriter out, LocalDate date) throws IOException {
        if (date == null) {
            out.nullValue();
        } else {
            out.value(date.toString());
        }
    }

    /**
     * Читає дату з файлу.
     * @param in звідки читати
     * @return дата або {@code null}
     * @throws IOException якщо прочитати не вдалося
     */
    @Override
    public LocalDate read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }
        String text = in.nextString();
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            throw new JsonParseException("Неправильна дата " + text);
        }
    }
}
