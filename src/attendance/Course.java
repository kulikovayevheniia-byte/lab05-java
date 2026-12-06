package attendance;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/** Дисципліна: єдина точка запису й відрахування студентів (інваріант I1). */
public class Course {
    private final String code;
    private final String title;
    private final Set<Student> students = new LinkedHashSet<>();

    public Course(String code, String title) {
        this.code = Validation.requireText(code, "Код дисципліни");
        this.title = Validation.requireText(title, "Назва дисципліни");
    }

    public String getCode() { return code; }
    public String getTitle() { return title; }
    public Set<Student> getStudents() { return Collections.unmodifiableSet(students); }
    public boolean isEnrolled(Student s) { return students.contains(s); }

    public void enroll(Student student) {
        if (students.contains(student))
            throw new IllegalStateException("Студент " + student + " уже записаний на " + code);
        students.add(student);
        student.linkCourse(this);   // package-private: лише Course керує зв'язком
    }

    public void unenroll(Student student) {
        if (!students.contains(student))
            throw new IllegalStateException("Студент " + student + " не записаний на " + code);
        students.remove(student);
        student.unlinkCourse(this);
    }

    @Override
    public String toString() { return code + " " + title; }
}
