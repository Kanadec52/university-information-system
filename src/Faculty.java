import java.util.List;
import java.util.Objects;

public class Faculty {
    public final String name;
    public Employee dean;
    final List<Institute> institutes;

    public Faculty(String name, Employee dean, List<Institute> institutes) {
        if (name.isBlank() || institutes.isEmpty()) throw new IllegalArgumentException("Факультету нужна кафедра");
        this.name = name;
        this.dean = Objects.requireNonNull(dean);
        this.institutes = new java.util.ArrayList<>(List.copyOf(institutes));
    }
}
