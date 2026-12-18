package ru.urfu.sales;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class CsvReader {
    private static final DateTimeFormatter SLASH_DATE = DateTimeFormatter.ofPattern("M/d/yyyy");
    private static final DateTimeFormatter DOT_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public static List<Sale> read(Path filePath) throws IOException {
        List<Sale> sales = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 8) {
                    continue;
                }
                Sale sale = new Sale(
                        parts[0].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        parts[3].trim(),
                        parts[4].trim(),
                        parseDate(parts[5].trim()),
                        Integer.parseInt(parts[6].trim()),
                        Double.parseDouble(parts[7].trim())
                );
                sales.add(sale);
            }
        }
        return sales;
    }

    public static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text, SLASH_DATE);
        } catch (DateTimeParseException e) {
            return LocalDate.parse(text, DOT_DATE);
        }
    }
}
