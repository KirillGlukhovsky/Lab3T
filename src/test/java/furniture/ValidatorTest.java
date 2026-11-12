package furniture;

import java.util.Date;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {

    @Test
    void parseFieldsValid() {
        FurnitureSet set = Validator.parseFields(new String[]{
                "1", "Гостиная", "Милан", "Дуб", "5", "45000,50", "2024-03-15"
        });
        assertEquals(1, set.getId());
        assertEquals("Гостиная", set.getType());
        assertEquals("Милан", set.getModel());
        assertEquals("Дуб", set.getMaterial());
        assertEquals(5, set.getPiecesCount());
        assertEquals(45000.50, set.getPrice(), 0.001);
        assertEquals("2024-03-15", Validator.formatDate(set.getReleaseDate()));
    }

    @Test
    void parseFieldsWrongLengthThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> Validator.parseFields(new String[]{"1", "Гостиная", "Милан"}));
    }

    @Test
    void positiveIntValidation() {
        assertEquals(12, Validator.positiveInt(" 12 ", "id"));
        assertThrows(IllegalArgumentException.class, () -> Validator.positiveInt("0", "id"));
        assertThrows(IllegalArgumentException.class, () -> Validator.positiveInt("-5", "id"));
        assertThrows(IllegalArgumentException.class, () -> Validator.positiveInt("abc", "id"));
    }

    @Test
    void parsePriceValidation() {
        assertEquals(12500.75, Validator.parsePrice("12500,75"), 0.001);
        assertThrows(IllegalArgumentException.class, () -> Validator.parsePrice("0"));
        assertThrows(IllegalArgumentException.class, () -> Validator.parsePrice("-100"));
        assertThrows(IllegalArgumentException.class, () -> Validator.parsePrice("много"));
        assertThrows(IllegalArgumentException.class, () -> Validator.parsePrice("NaN"));
        assertThrows(IllegalArgumentException.class, () -> Validator.parsePrice("Infinity"));
    }

    @Test
    void textValidation() {
        assertEquals("Спальня", Validator.text("  Спальня ", "тип"));
        assertThrows(IllegalArgumentException.class, () -> Validator.text("   ", "тип"));
        assertThrows(IllegalArgumentException.class, () -> Validator.text(null, "тип"));
        assertThrows(IllegalArgumentException.class, () -> Validator.text("Дуб;Сосна", "материал"));
    }

    @Test
    void dateValidationAndFormatting() {
        Date date = Validator.parseDate("2024-02-29");
        assertEquals("2024-02-29", Validator.formatDate(date));
        assertEquals("", Validator.formatDate(null));

        assertThrows(IllegalArgumentException.class, () -> Validator.parseDate("2024-13-45"));
        assertThrows(IllegalArgumentException.class, () -> Validator.parseDate("2023-02-29"));
        assertThrows(IllegalArgumentException.class, () -> Validator.parseDate("15.03.2024"));
    }
}