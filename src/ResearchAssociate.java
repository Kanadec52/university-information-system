import java.util.ArrayList;
import java.util.List;

public class ResearchAssociate extends Employee {
    public final String fieldOfStudy;
    final List<Institute> institutes;
    final List<Participation> work = new ArrayList<>();

    public ResearchAssociate(int ssNo, String name, String email, String field, List<Institute> institutes) {
        super(ssNo, name, email);
        if (field.isBlank() || institutes.isEmpty())
            throw new IllegalArgumentException("Укажите область исследований и хотя бы одну кафедру");
        this.fieldOfStudy = field;
        this.institutes = new ArrayList<>(List.copyOf(institutes));
    }

    public void setHours(Project project, int hours) {
        // Повторный ввод заменяет итог по проекту, сохраняя остальные назначения.
        Participation entry = new Participation(project, hours);
        work.removeIf(item -> item.project == project);
        work.add(entry);
    }

    public long totalHours() {
        return work.stream().mapToLong(item -> item.hours).sum();
    }
}
