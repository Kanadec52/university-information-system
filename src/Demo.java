import java.time.LocalDate;
import java.util.List;

public class Demo {
    public static University create() {
        University u = new University();
        Institute systems = new Institute("Информационные системы", "Университетская пл., 1");
        Institute math = new Institute("Прикладная математика", "ул. Научная, 4");
        Course design = new Course(101, "Проектирование ИС", 4);
        Course bases = new Course(102, "Базы данных", 3);
        Course analysis = new Course(203, "Анализ данных", 2);
        u.addCourse(design);
        u.addCourse(bases);
        u.addCourse(analysis);

        Lecturer anna = new Lecturer(1001, "Анна Белова", "belova@example.org",
                "Моделирование процессов", List.of(systems), design);
        Lecturer oleg = new Lecturer(1002, "Олег Мельников", "melnikov@example.org",
                "Статистическое обучение", List.of(math, systems), analysis);
        ResearchAssociate vera = new ResearchAssociate(1003, "Вера Орлова", "orlova@example.org",
                "Вычислительная геометрия", List.of(math));
        Lecturer lev = new Lecturer(1004, "Лев Соколов", "sokolov@example.org",
                "Хранение данных", List.of(systems), bases);
        u.register(anna);
        u.register(oleg);
        u.register(vera);
        u.register(lev);
        u.addFaculty(new Faculty("Компьютерные науки", anna, List.of(systems)));
        u.addFaculty(new Faculty("Математика", oleg, List.of(math)));

        Project campus = new Project("Цифровой кампус", LocalDate.of(2026, 2, 1), LocalDate.of(2026, 12, 31));
        Project atlas = new Project("Атлас данных", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 5, 31));
        u.addProject(campus);
        u.addProject(atlas);
        u.recordHours(anna, campus, 32);
        u.recordHours(oleg, atlas, 24);
        u.recordHours(vera, atlas, 56);
        u.recordHours(lev, campus, 40);
        return u;
    }
}
