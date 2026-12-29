package ua.sumdu.zboryk.coursework;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;

/**
 * Записує дані компанії у JSON-файл і читає їх з нього. З базою даних не працює.
 */
public class JsonFileManager {
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .serializeNulls()
            .setPrettyPrinting()
            .create();

    /**
     * Записує дані у файл.
     * @param file файл
     * @param data відділи і працівники
     * @throws IOException якщо файл не вдалося записати
     */
    public void write(File file, CompanyData data) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            gson.toJson(data, writer);
        }
    }

    /**
     * Читає дані з файлу.
     * @param file файл
     * @return відділи і працівники
     * @throws IOException          якщо файл не вдалося прочитати
     * @throws InvalidDataException якщо у файлі не той формат
     */
    public CompanyData read(File file) throws IOException, InvalidDataException {
        CompanyData data;
        try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            data = gson.fromJson(reader, CompanyData.class);
        } catch (JsonParseException e) {
            throw new InvalidDataException("Файл пошкоджено або це не JSON: " + e.getMessage());
        }
        if (data == null || data.getDepartments() == null || data.getEmployees() == null) {
            throw new InvalidDataException("У файлі мають бути списки departments і employees");
        }
        return data;
    }
}
