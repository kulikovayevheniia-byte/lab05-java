package attendance;

import java.time.LocalDate;
import java.util.*;
import java.util.function.ToIntFunction;

/** Журнал дисципліни: володіє записами (композиція), охороняє інваріанти I2-I6. */
public class AttendanceJournal {
    private final Course course;
    private final List<AttendanceRecord> records = new ArrayList<>();

    public AttendanceJournal(Course course) {
        if (course == null) throw new IllegalArgumentException("Дисципліна обов'язкова");
        this.course = course;
    }

    public Course getCourse() { return course; }
    public List<AttendanceRecord> getRecords() { return Collections.unmodifiableList(records); }

    /** Реєстрація пропуску. */
    public AttendanceRecord registerAbsence(Student student, LocalDate date, int lessonNumber, int hoursMissed) {
        if (!course.isEnrolled(student))                                  // I6
            throw new IllegalArgumentException("Студент " + student + " не записаний на " + course.getCode());
        for (AttendanceRecord r : records)
            if (r.isSameSession(student, date, lessonNumber))             // I3
                throw new IllegalStateException("Пропуск " + student + " на " + date
                        + " (пара " + lessonNumber + ") уже зареєстровано");
        AttendanceRecord record = new AttendanceRecord(student, course, date, lessonNumber, hoursMissed); // I2, I4
        records.add(record);
        return record;
    }

    /** Підтвердження поважної причини для запису з вказаним id. */
    public void confirmExcuse(UUID recordId, String reason, int hours) {
        find(recordId).excuse(reason, hours);
    }

    public void removeRecord(UUID recordId) {
        records.remove(find(recordId));
    }

    public int totalMissedHours(Student s) { return sumHours(s, AttendanceRecord::getHoursMissed); }
    public int totalExcusedHours(Student s) { return sumHours(s, AttendanceRecord::getExcusedHours); }
    public int unexcusedHours(Student s) { return totalMissedHours(s) - totalExcusedHours(s); }

    private int sumHours(Student s, ToIntFunction<AttendanceRecord> projection) {
        int sum = 0;
        for (AttendanceRecord r : records) if (r.getStudent() == s) sum += projection.applyAsInt(r);
        return sum;
    }

    private AttendanceRecord find(UUID id) {
        for (AttendanceRecord r : records) if (r.getId().equals(id)) return r;
        throw new NoSuchElementException("Запис " + id + " не знайдено");
    }
}
