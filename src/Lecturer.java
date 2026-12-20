import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Lecturer extends ResearchAssociate {
    final List<Course> courses = new ArrayList<>();

    public Lecturer(int ssNo, String name, String email, String field, List<Institute> institutes, Course first) {
        super(ssNo, name, email, field, institutes);
        teach(first);
    }

    public void teach(Course course) {
        if (courses.stream().anyMatch(item -> item.id == course.id))
            throw new IllegalArgumentException("Этот курс уже назначен");
        courses.add(Objects.requireNonNull(course));
    }

    public double weeklyHours() {
        return courses.stream().mapToDouble(item -> item.weeklyDuration).sum();
    }
}
