import java.util.Objects;

public class Participation {
    public final Project project;
    public final int hours;

    public Participation(Project project, int hours) {
        if (hours <= 0) throw new IllegalArgumentException("Количество часов должно быть положительным");
        this.project = Objects.requireNonNull(project);
        this.hours = hours;
    }
}
