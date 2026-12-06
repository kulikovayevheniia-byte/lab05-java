package attendance;

import java.time.LocalDate;
import java.util.UUID;

/**
 * "Клас 1": один запис відомості - пропуск заняття.
 * Створюється лише журналом (конструктор package-private) - композиція (I2).
 */
public class AttendanceRecord {
    public static final int MIN_HOURS = 1, MAX_HOURS = 4;
    public static final int MIN_LESSON = 1, MAX_LESSON = 6;

    private final UUID id = UUID.randomUUID();
    private final Student student;
    private final Course course;
    private final LocalDate date;
    private final int lessonNumber;
    private final int hoursMissed;
    private int excusedHours;
    private String excuseReason;

    AttendanceRecord(Student student, Course course, LocalDate date, int lessonNumber, int hoursMissed) {
        if (student == null || course == null || date == null)
            throw new IllegalArgumentException("Студент, дисципліна й дата обов'язкові");
        if (lessonNumber < MIN_LESSON || lessonNumber > MAX_LESSON)   // I4
            throw new IllegalArgumentException("Номер пари має бути від " + MIN_LESSON + " до " + MAX_LESSON);
        if (hoursMissed < MIN_HOURS || hoursMissed > MAX_HOURS)       // I4
            throw new IllegalArgumentException("Кількість пропущених годин має бути від "
                    + MIN_HOURS + " до " + MAX_HOURS);
        this.student = student;
        this.course = course;
        this.date = date;
        this.lessonNumber = lessonNumber;
        this.hoursMissed = hoursMissed;
    }

    /** Підтвердження поважної причини. Інваріант I5: 1 <= hours <= hoursMissed, причина обов'язкова. */
    public void excuse(String reason, int hours) {
        String trimmed = Validation.requireText(reason, "Причина");
        if (hours < 1 || hours > hoursMissed)
            throw new IllegalArgumentException("Виправдати можна від 1 до " + hoursMissed
                    + " год., передано " + hours);
        this.excusedHours = hours;
        this.excuseReason = trimmed;
    }

    boolean isSameSession(Student s, LocalDate d, int lesson) {
        return student == s && date.equals(d) && lessonNumber == lesson;   // I3
    }

    public UUID getId() { return id; }
    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
    public LocalDate getDate() { return date; }
    public int getLessonNumber() { return lessonNumber; }
    public int getHoursMissed() { return hoursMissed; }
    public int getExcusedHours() { return excusedHours; }
    public String getExcuseReason() { return excuseReason; }
    public int getUnexcusedHours() { return hoursMissed - excusedHours; }
}
