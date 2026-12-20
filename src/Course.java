public class Course {
    public final int id;
    public final String name;
    public final double weeklyDuration;

    public Course(int id, String name, double weeklyDuration) {
        if (id <= 0 || name.isBlank() || !Double.isFinite(weeklyDuration) || weeklyDuration <= 0)
            throw new IllegalArgumentException("Проверьте номер, название и длительность курса");
        this.id = id;
        this.name = name;
        this.weeklyDuration = weeklyDuration;
    }
}
