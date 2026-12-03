package ua.edu.duit.studentplanner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class TaskValidatorTest {
    @Test
    public void acceptsTaskWithoutOptionalFields() {
        assertNull(TaskValidator.validate("Лабораторна робота", "Java", "", ""));
    }

    @Test
    public void trimsFieldsBeforeCheckingTheirLengths() {
        assertNull(TaskValidator.validate("  Звіт  ", "  Бази даних ", "", "  "));
    }

    @Test
    public void rejectsShortTitleAndSubject() {
        assertEquals("title", TaskValidator.validate("А", "Java", "", ""));
        assertEquals("subject", TaskValidator.validate("Звіт", "J", "", ""));
    }

    @Test
    public void rejectsImpossibleAndMalformedDates() {
        assertEquals("date", TaskValidator.validate("Звіт", "Java", "31.02.2026", ""));
        assertEquals("date", TaskValidator.validate("Звіт", "Java", "1.2.2026abc", ""));
        assertEquals("date", TaskValidator.validate("Звіт", "Java", "1.02.2026", ""));
    }

    @Test
    public void rejectsDescriptionLongerThanFiveHundredCharacters() {
        assertEquals("description",
                TaskValidator.validate("Звіт", "Java", "", "x".repeat(501)));
    }
}
