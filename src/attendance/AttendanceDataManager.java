package attendance;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * "Клас 2": містить журнал (колекцію записів відомості) і статичні методи додавання даних,
 * запису у файл, читання з файлу та виведення на консоль.
 */
public final class AttendanceDataManager {
    public static final char DELIMITER = ';';
    private static AttendanceJournal journal;

    private AttendanceDataManager() { }

    /** Створює порожній журнал для дисципліни. */
    public static void init(Course course) { journal = new AttendanceJournal(course); }

    public static AttendanceJournal getJournal() {
        if (journal == null) throw new IllegalStateException("Журнал не створено");
        return journal;
    }

    /** Додавання: реєструє пропуск, за потреби створюючи студента й записуючи його на дисципліну. */
    public static AttendanceRecord add(String studentName, LocalDate date, int lessonNumber, int hours) {
        Course course = getJournal().getCourse();
        Student s = findStudent(course, studentName);
        boolean created = false;
        if (s == null) {
            s = new Student(studentName);
            course.enroll(s);
            created = true;
        }
        try {
            return journal.registerAbsence(s, date, lessonNumber, hours);
        } catch (RuntimeException e) {
            if (created) course.unenroll(s);   // не лишаємо студента, якщо запис відхилено
            throw e;
        }
    }

    /** Підтвердження причини для запису з номером (рядок таблиці, з 1). */
    public static void confirmExcuse(int row, String reason, int hours) {
        getJournal().confirmExcuse(recordAt(row).getId(), reason, hours);
    }

    public static void removeRecord(int row) {
        getJournal().removeRecord(recordAt(row).getId());
    }

    private static AttendanceRecord recordAt(int row) {
        List<AttendanceRecord> list = getJournal().getRecords();
        if (row < 1 || row > list.size())
            throw new IllegalArgumentException("Немає запису з номером " + row + " (є 1.." + list.size() + ")");
        return list.get(row - 1);
    }

    private static Student findStudent(Course course, String name) {
        String n = name == null ? "" : name.trim();
        for (Student s : course.getStudents()) if (s.getFullName().equalsIgnoreCase(n)) return s;
        return null;
    }
}
