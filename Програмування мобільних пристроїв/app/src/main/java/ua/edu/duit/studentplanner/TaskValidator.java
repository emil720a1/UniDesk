package ua.edu.duit.studentplanner;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Locale;

public final class TaskValidator {
    private TaskValidator() { }

    public static String validate(String title, String subject, String dueDate, String description) {
        String cleanTitle = title == null ? "" : title.trim();
        String cleanSubject = subject == null ? "" : subject.trim();
        String cleanDate = dueDate == null ? "" : dueDate.trim();
        String cleanDescription = description == null ? "" : description.trim();

        if (cleanTitle.length() < 3 || cleanTitle.length() > 80) return "title";
        if (cleanSubject.length() < 2 || cleanSubject.length() > 60) return "subject";
        if (cleanDescription.length() > 500) return "description";
        if (!cleanDate.isEmpty() && !isValidDate(cleanDate)) return "date";
        return null;
    }

    private static boolean isValidDate(String value) {
        if (!value.matches("\\d{2}\\.\\d{2}\\.\\d{4}")) return false;
        SimpleDateFormat format = new SimpleDateFormat("dd.MM.yyyy", Locale.ROOT);
        format.setLenient(false);
        ParsePosition position = new ParsePosition(0);
        return format.parse(value, position) != null && position.getIndex() == value.length();
    }
}
