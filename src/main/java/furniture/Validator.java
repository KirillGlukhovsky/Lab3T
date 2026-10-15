package furniture;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Date;

public class Validator {
    public static final String DATE_PATTERN = "yyyy-MM-dd";

    public static FurnitureSet parseFields(String[] p) {
        if (p.length != 7) {
            throw new IllegalArgumentException("ожидается 7 полей, найдено " + p.length);
        }
        return new FurnitureSet(
                positiveInt(p[0], "id"),
                text(p[1], "тип"),
                text(p[2], "модель"),
                text(p[3], "материал"),
                positiveInt(p[4], "количество предметов"),
                parsePrice(p[5]),
                parseDate(p[6]));
    }

    public static FurnitureSet check(FurnitureSet s) {
        if (s == null) {
            throw new IllegalArgumentException("пустой объект");
        }
        return parseFields(new String[]{
                String.valueOf(s.getId()),
                str(s.getType()),
                str(s.getModel()),
                str(s.getMaterial()),
                String.valueOf(s.getPiecesCount()),
                String.valueOf(s.getPrice()),
                s.getReleaseDate() == null ? "" : formatDate(s.getReleaseDate())
        });
    }

    public static int positiveInt(String s, String name) {
        try {
            int value = Integer.parseInt(s.trim());
            if (value <= 0) {
                throw new IllegalArgumentException(name + " должно быть больше 0");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " должно быть целым числом");
        }
    }

    public static double parsePrice(String s) {
        try {
            double value = Double.parseDouble(s.trim().replace(',', '.'));
            if (!(value > 0) || Double.isInfinite(value)) {
                throw new IllegalArgumentException("цена должна быть больше 0");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("цена должна быть числом");
        }
    }

    public static String text(String s, String name) {
        if (s == null || s.trim().isEmpty()) {
            throw new IllegalArgumentException("пустое поле: " + name);
        }
        if (s.contains(";")) {
            throw new IllegalArgumentException("поле '" + name + "' содержит символ ';'");
        }
        return s.trim();
    }

    public static Date parseDate(String text) {
        try {
            LocalDate date = LocalDate.parse(text.trim());
            return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("неверная дата '" + text + "', нужен формат гггг-мм-дд");
        }
    }

    public static String formatDate(Date date) {
        return date == null ? "" : new SimpleDateFormat(DATE_PATTERN).format(date);
    }

    private static String str(String s) {
        return s == null ? "" : s;
    }
}
