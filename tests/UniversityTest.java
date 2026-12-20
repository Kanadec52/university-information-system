import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

public class UniversityTest {
    private static int passed;

    private static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("OK  " + name);
        passed++;
    }

    private static void rejects(Runnable command, String name) {
        try {
            command.run();
        } catch (IllegalArgumentException expected) {
            check(true, name);
            return;
        }
        throw new AssertionError(name);
    }

    private static void layout(Container node) {
        node.doLayout();
        for (Component child : node.getComponents())
            if (child instanceof Container) layout((Container) child);
    }

    private static void interfaceTest(boolean screenshot) {
        University u = Demo.create();
        UniversityApp app = new UniversityApp(u);
        Lecturer anna = (Lecturer) u.staff.get(0);
        app.course.setSelectedIndex(1);
        app.assign.doClick();
        check(anna.weeklyHours() == 7, "Course assignment");
        app.assign.doClick();
        check(anna.courses.size() == 2 && app.status.getText().contains("уже"), "Duplicate course feedback");
        app.project.setSelectedIndex(1);
        app.hours.setText("abc");
        app.save.doClick();
        check(anna.totalHours() == 32 && app.status.getText().contains("целое"), "Invalid input");
        app.hours.setText("16");
        app.save.doClick();
        check(anna.totalHours() == 48 && app.status.getText().contains("Записано"), "Project hours in UI");
        if (screenshot) {
            capture(app, "run");
        }
        app.staff.setSelectedIndex(2);
        check(!app.assign.isEnabled() && app.hours.getText().equals("56"), "Researcher without courses");
    }

    private static void capture(UniversityApp app, String name) {
        app.root.setSize(app.root.getPreferredSize());
        layout(app.root);
        BufferedImage image = new BufferedImage(app.root.getWidth(), app.root.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        app.root.printAll(g);
        g.dispose();
        try {
            ImageIO.write(image, "png", new File("images/" + name + ".png"));
        } catch (java.io.IOException e) {
            throw new AssertionError(e);
        }
    }

    private static void fill(Workspace desk, Object... fields) {
        for (int i = 0; i < fields.length; i++) {
            Component input = desk.form.getComponent(2 * i + 1);
            if (input instanceof javax.swing.JTextField field) field.setText(fields[i].toString());
            else ((javax.swing.JComboBox<?>) input).setSelectedIndex((Integer) fields[i]);
        }
    }

    private static void forms(boolean screenshot) {
        University u = Demo.create();
        UniversityApp app = new UniversityApp(u);
        app.tabs.setSelectedIndex(1);
        fill(app.office, 1, "1011", "Ирина Ветрова", "vetrova@example.org", "Робототехника", 0, 1);
        if (screenshot) capture(app, "staff");
        app.office.submit.doClick();
        check(u.numberOfEmployees() == 5 && u.staff.get(4) instanceof Lecturer, "Lecturer registration");
        Lecturer teacher = (Lecturer) u.staff.get(4);
        check(teacher.weeklyHours() == 3, "Initial course");
        check(app.root.getComponent(0) != app.tabs, "Refresh after registration");

        app = new UniversityApp(u);
        app.office.actions.setSelectedIndex(1);
        fill(app.office, "Инженерия", 2, "Робототехника", "Корпус 3");
        app.office.submit.doClick();
        check(u.faculties.size() == 3 && u.faculties.get(2).dean == teacher, "Faculty and first institute");

        app = new UniversityApp(u);
        app.office.actions.setSelectedIndex(2);
        fill(app.office, 2, "Электроника", "Корпус 2");
        app.office.submit.doClick();
        check(u.faculties.get(2).institutes.size() == 2, "New institute");

        app = new UniversityApp(u);
        app.office.actions.setSelectedIndex(3);
        fill(app.office, 2, 0);
        app.office.submit.doClick();
        check(u.faculties.get(2).dean == u.staff.get(2), "Change dean");
        app = new UniversityApp(u);
        app.office.actions.setSelectedIndex(4);
        fill(app.office, 4, 0);
        app.office.submit.doClick();
        check(teacher.institutes.size() == 1 && app.office.notice.getText().contains("уже"), "Duplicate affiliation");
        fill(app.office, 4, 3);
        app.office.submit.doClick();
        check(teacher.institutes.contains(u.institutes().get(3)), "Additional institute");

        app = new UniversityApp(u);
        fill(app.academic, "Навигация", "2027-03-01", "2026-03-01");
        app.academic.submit.doClick();
        check(u.projects.size() == 2 && !app.academic.notice.getText().isBlank(), "Reversed dates in UI");
        fill(app.academic, "Навигация", "2027-03-01", "2027-08-31");
        app.academic.submit.doClick();
        check(u.projects.size() == 3, "New project");
        app = new UniversityApp(u);
        app.academic.actions.setSelectedIndex(1);
        fill(app.academic, "410", "Схемотехника", "1,5");
        app.academic.submit.doClick();
        check(u.courses.size() == 4 && u.courses.get(3).weeklyDuration == 1.5, "Course with fractional hours");
        app = new UniversityApp(u);
        app.staff.setSelectedIndex(4);
        app.course.setSelectedIndex(3);
        app.assign.doClick();
        app.project.setSelectedIndex(2);
        app.hours.setText("25");
        app.save.doClick();
        check(teacher.weeklyHours() == 4.5 && teacher.totalHours() == 25, "Workload for new lecturer");
    }

    public static void main(String[] args) throws Exception {
        University u = Demo.create();
        Lecturer dean = (Lecturer) u.staff.get(0);
        ResearchAssociate researcher = (ResearchAssociate) u.staff.get(2);
        Project p = u.projects.get(0);
        check(u.numberOfEmployees() == 4 && u.faculties.get(0).dean == dean, "Staff and dean");
        check(((ResearchAssociate) u.staff.get(1)).institutes.size() == 2, "Two institutes");
        rejects(() -> u.register(dean), "Unique employee code");
        rejects(() -> u.addCourse(new Course(101, "Другой курс", 2)), "Unique course ID");
        rejects(() -> new ResearchAssociate(5, "Нина", "n@example.org", "Числа", List.of()), "Institute required");
        rejects(() -> new Project("А", LocalDate.MAX, LocalDate.MIN), "Project dates");
        rejects(() -> u.addFaculty(new Faculty("Физика", dean, List.of(new Institute("Оптика", "А")))), "One dean per faculty");
        rejects(() -> u.assignCourse(researcher, u.courses.get(0)), "Lecturers only");
        u.recordHours(dean, p, 12);
        check(dean.totalHours() == 12 && dean.work.size() == 1, "Replace existing hours");
        rejects(() -> u.recordHours(dean, p, 0), "Non-positive hours");
        check(dean.totalHours() == 12, "Unchanged after rejection");
        SwingUtilities.invokeAndWait(() -> interfaceTest(List.of(args).contains("--screenshot")));
        SwingUtilities.invokeAndWait(() -> forms(List.of(args).contains("--screenshot")));
        System.out.println("Passed: " + passed);
    }
}
