import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class University {
    final List<Faculty> faculties = new ArrayList<>();
    final List<Employee> staff = new ArrayList<>();
    final List<Course> courses = new ArrayList<>();
    final List<Project> projects = new ArrayList<>();

    public int numberOfEmployees() {
        return staff.size();
    }

    public void register(Employee employee) {
        if (staff.stream().anyMatch(item -> item.ssNo == employee.ssNo))
            throw new IllegalArgumentException("Социальный код уже занят");
        staff.add(Objects.requireNonNull(employee));
    }

    public void addFaculty(Faculty faculty) {
        if (!staff.contains(faculty.dean)) throw new IllegalArgumentException("Декан должен работать в университете");
        for (Faculty current : faculties) {
            if (current.dean == faculty.dean) throw new IllegalArgumentException("Декан уже назначен");
            if (current.institutes.stream().anyMatch(faculty.institutes::contains))
                throw new IllegalArgumentException("Кафедра уже входит в другой факультет");
        }
        faculties.add(faculty);
    }

    public void addCourse(Course course) {
        if (courses.stream().anyMatch(item -> item.id == course.id))
            throw new IllegalArgumentException("Номер курса уже занят");
        courses.add(Objects.requireNonNull(course));
    }

    public void recordHours(ResearchAssociate person, Project project, int hours) {
        if (!staff.contains(person) || !projects.contains(project))
            throw new IllegalArgumentException("Неизвестный сотрудник или проект");
        person.setHours(project, hours);
    }

    public void assignCourse(ResearchAssociate person, Course course) {
        if (!staff.contains(person) || !courses.contains(course))
            throw new IllegalArgumentException("Неизвестный сотрудник или курс");
        if (!(person instanceof Lecturer))
            throw new IllegalArgumentException("Курс можно назначить только преподавателю");
        ((Lecturer) person).teach(course);
    }
}
