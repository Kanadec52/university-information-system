import java.time.LocalDate;

public class Project {
    public final String name;
    public final LocalDate start;
    public final LocalDate end;

    public Project(String name, LocalDate start, LocalDate end) {
        if (name.isBlank() || end.isBefore(start)) throw new IllegalArgumentException("Проверьте название и даты проекта");
        this.name = name;
        this.start = start;
        this.end = end;
    }
}
