package attendance;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/** Студент: ідентичність (id), ім'я, перелік курсів лише для читання (інваріант I1). */
public class Student {
    private final UUID id = UUID.randomUUID();
    private final String fullName;
    private final Set<Course> courses = new LinkedHashSet<>();

    public Student(String fullName) {
        this.fullName = Validation.requireText(fullName, "Ім'я студента");
    }

    public UUID getId() { return id; }
    public String getFullName() { return fullName; }
    public Set<Course> getCourses() { return Collections.unmodifiableSet(courses); }

    // package-private: зв'язок змінює лише Course
    void linkCourse(Course c) { courses.add(c); }
    void unlinkCourse(Course c) { courses.remove(c); }

    @Override
    public String toString() { return fullName; }
}
