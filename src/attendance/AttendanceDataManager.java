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

    private static String clean(String s) { return s == null ? "" : s.replace(DELIMITER, ','); }

    /** Запис журналу у текстовий файл (UTF-8): один запис на рядок. */
    public static void saveData(String fileName) throws IOException {
        AttendanceJournal j = getJournal();
        try (PrintWriter pw = new PrintWriter(new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8)))) {
            for (AttendanceRecord r : j.getRecords()) {
                pw.println(String.join(String.valueOf(DELIMITER),
                        clean(j.getCourse().getCode()), clean(j.getCourse().getTitle()),
                        clean(r.getStudent().getFullName()), r.getDate().toString(),
                        String.valueOf(r.getLessonNumber()), String.valueOf(r.getHoursMissed()),
                        String.valueOf(r.getExcusedHours()), clean(r.getExcuseReason())));
            }
            if (pw.checkError()) throw new IOException("Помилка запису у файл " + fileName);
        }
    }

    /**
     * Читання журналу з файлу. Поточний журнал замінюється. Некоректні рядки пропускаються
     * з повідомленням; інваріанти перевіряються тими самими методами моделі.
     * @return кількість завантажених записів
     */
    public static int readData(String fileName) throws IOException {
        Course course = null;
        AttendanceJournal loaded = null;
        int count = 0;
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(fileName), StandardCharsets.UTF_8))) {
            String line;
            int n = 0;
            while ((line = br.readLine()) != null) {
                n++;
                if (line.isBlank()) continue;
                Student created = null;   // студент, доданий цим рядком
                try {
                    String[] f = line.split(java.util.regex.Pattern.quote(String.valueOf(DELIMITER)), -1);
                    if (f.length != 8) throw new IllegalArgumentException("очікувалось 8 полів, отримано " + f.length);
                    if (course == null) {
                        course = new Course(f[0], f[1]);
                        loaded = new AttendanceJournal(course);
                    } else if (!course.getCode().equals(f[0].trim())) {
                        throw new IllegalArgumentException("інша дисципліна: " + f[0]);
                    }
                    Student s = findStudent(course, f[2]);
                    if (s == null) { s = new Student(f[2]); course.enroll(s); created = s; }
                    LocalDate date = LocalDate.parse(f[3].trim());
                    int lesson = Integer.parseInt(f[4].trim());
                    int hours = Integer.parseInt(f[5].trim());
                    int excused = Integer.parseInt(f[6].trim());
                    AttendanceRecord r = loaded.registerAbsence(s, date, lesson, hours);
                    if (excused > 0) {
                        try { loaded.confirmExcuse(r.getId(), f[7], excused); }
                        catch (RuntimeException e) { loaded.removeRecord(r.getId()); throw e; }
                    }
                    count++;
                } catch (IllegalArgumentException | IllegalStateException | DateTimeParseException e) {
                    if (created != null && course.isEnrolled(created)) course.unenroll(created);
                    System.out.println("Рядок " + n + " пропущено: " + e.getMessage());
                }
            }
        }
        if (loaded == null) {
            System.out.println("Файл не містить коректних записів, журнал не змінено.");
            return 0;
        }
        journal = loaded;
        return count;
    }

    private static String line(int... widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int w : widths) sb.append("-".repeat(w + 2)).append('+');
        return sb.toString();
    }

    private static String cut(String s, int n) {
        if (s == null) return "";
        return s.length() <= n ? s : s.substring(0, n - 1) + "…";
    }

    /** Виведення відомості таблицею з горизонтальними й вертикальними лініями. */
    public static void printData() {
        AttendanceJournal j = getJournal();
        System.out.println("Дисципліна: " + j.getCourse());
        if (j.getRecords().isEmpty()) { System.out.println("Журнал порожній."); return; }
        String sep = line(3, 22, 10, 4, 8, 8, 7, 24);
        String row = "| %-3s | %-22s | %-10s | %-4s | %8s | %8s | %7s | %-24s |%n";
        System.out.println(sep);
        System.out.printf(row, "№", "Студент", "Дата", "Пара", "Пропущ.", "Виправд.", "Невипр.", "Причина");
        System.out.println(sep);
        int i = 1;
        for (AttendanceRecord r : j.getRecords())
            System.out.printf(row, i++, cut(r.getStudent().getFullName(), 22), r.getDate(), r.getLessonNumber(),
                    r.getHoursMissed(), r.getExcusedHours(), r.getUnexcusedHours(), cut(r.getExcuseReason(), 24));
        System.out.println(sep);
    }

    /** Підсумок по студентах: пропущені, виправдані, без поважної причини. */
    public static void printSummary() {
        AttendanceJournal j = getJournal();
        if (j.getCourse().getStudents().isEmpty()) { System.out.println("Немає студентів."); return; }
        String sep = line(22, 8, 8, 7);
        String row = "| %-22s | %8s | %8s | %7s |%n";
        System.out.println("Дисципліна: " + j.getCourse());
        System.out.println(sep);
        System.out.printf(row, "Студент", "Пропущ.", "Виправд.", "Невипр.");
        System.out.println(sep);
        int all = 0, exc = 0;
        for (Student s : j.getCourse().getStudents()) {
            int t = j.totalMissedHours(s), x = j.totalExcusedHours(s);
            all += t; exc += x;
            System.out.printf(row, cut(s.getFullName(), 22), t, x, j.unexcusedHours(s));
        }
        System.out.println(sep);
        System.out.printf(row, "РАЗОМ", all, exc, all - exc);
        System.out.println(sep);
    }
}
