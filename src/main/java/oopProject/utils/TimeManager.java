package oopProject.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public final class TimeManager {

    private static final DateTimeFormatter DATETIME_FMT =
        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DateTimeFormatter DATE_FMT =
        DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private static final class Holder {
        private static final TimeManager INSTANCE = new TimeManager();
    }

    private TimeManager() {}

    public static TimeManager getInstance() { return Holder.INSTANCE; }

    
    public String getCurrentSemester() {
        LocalDate now   = LocalDate.now();
        int       month = now.getMonthValue();
        int       year  = now.getYear();
        if (month <= 5)       return "Spring-" + year;
        else if (month <= 8)  return "Summer-" + year;
        else                  return "Fall-"   + year;
    }

    /** Formats a datetime as {@code "dd.MM.yyyy HH:mm"}. */
    public String format(LocalDateTime dt) {
        return dt != null ? dt.format(DATETIME_FMT) : "—";
    }

    /** Formats a date as {@code "dd.MM.yyyy"}. */
    public String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FMT) : "—";
    }

    /** Returns current datetime as formatted string. */
    public String now() {
        return LocalDateTime.now().format(DATETIME_FMT);
    }
}
