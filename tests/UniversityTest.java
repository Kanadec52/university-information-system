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
            app.root.setSize(app.root.getPreferredSize());
            layout(app.root);
            BufferedImage image = new BufferedImage(app.root.getWidth(), app.root.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            app.root.printAll(g);
            g.dispose();
            try {
                ImageIO.write(image, "png", new File("images/run.png"));
            } catch (java.io.IOException e) {
                throw new AssertionError(e);
            }
        }
        app.staff.setSelectedIndex(2);
        check(!app.assign.isEnabled() && app.hours.getText().equals("56"), "Researcher without courses");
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
        System.out.println("Passed: " + passed);
    }
}
