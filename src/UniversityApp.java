import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class UniversityApp {
    private static final Color INK = new Color(23, 45, 70);
    private static final Color TEAL = new Color(0, 110, 102);
    private static final Color MUTED = new Color(73, 96, 116);
    private final University university;
    private final List<ResearchAssociate> people;
    final JPanel root = new JPanel(new BorderLayout());
    final JTabbedPane tabs = new JTabbedPane();
    Workspace office;
    Workspace academic;
    final JList<String> staff = new JList<>();
    final JComboBox<String> project = new JComboBox<>();
    final JComboBox<String> course = new JComboBox<>();
    final JTextField hours = new JTextField(5);
    final JButton save = button("Записать часы");
    final JButton assign = button("Назначить курс");
    final JLabel status = label(" ", 14, TEAL, false);
    private final JLabel profile = label("", 15, INK, false);
    private final JLabel projects = label("", 15, INK, false);
    private final JLabel courses = label("", 15, INK, false);

    public UniversityApp(University university) {
        this.university = university;
        people = university.staff.stream().filter(ResearchAssociate.class::isInstance)
                .map(ResearchAssociate.class::cast).toList();
        root.setPreferredSize(new Dimension(1130, 760));
        tabs.setFont(new Font("Dialog", Font.BOLD, 15));
        root.add(tabs);
        JPanel workload = new JPanel(new BorderLayout());
        JPanel header = panel(INK, 20, 28);
        header.add(label("Университетская информационная система", 24, Color.WHITE, true));
        header.add(label("Сотрудников: " + university.numberOfEmployees(), 16, Color.WHITE, false), BorderLayout.EAST);
        workload.add(header, BorderLayout.NORTH);
        workload.add(directory(), BorderLayout.WEST);
        workload.add(details());
        tabs.addTab("  Нагрузка  ", workload);
        office = new Workspace(university, () -> reload(1), true);
        academic = new Workspace(university, () -> reload(2), false);
        tabs.addTab("  Отдел кадров  ", office.page);
        tabs.addTab("  Проекты и курсы  ", academic.page);
        staff.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                status.setText(" ");
                refresh();
            }
        });
        project.addActionListener(event -> showHours());
        save.addActionListener(event -> recordHours());
        assign.addActionListener(event -> assignCourse());
        staff.setSelectedIndex(0);
    }

    private void reload(int tab) {
        Workspace previous = tab == 1 ? office : academic;
        int index = previous.actions.getSelectedIndex();
        UniversityApp next = new UniversityApp(university);
        next.staff.setSelectedIndex(staff.getSelectedIndex());
        next.tabs.setSelectedIndex(tab);
        Workspace updated = tab == 1 ? next.office : next.academic;
        updated.actions.setSelectedIndex(index);
        updated.notice.setForeground(TEAL);
        updated.notice.setText("Сохранено · " + previous.actions.getSelectedValue());
        Container host = tabs.getParent();
        host.remove(tabs);
        host.add(next.tabs);
        host.revalidate();
        host.repaint();
    }

    private JPanel directory() {
        Color pale = new Color(236, 242, 247);
        JPanel left = panel(pale, 24, 24);
        left.setPreferredSize(new Dimension(325, 0));
        left.add(label("Научный состав", 19, INK, true), BorderLayout.NORTH);
        staff.setListData(people.stream().map(p -> "  " + p.ssNo + "  " + p.name).toArray(String[]::new));
        staff.setFont(new Font("Dialog", Font.PLAIN, 16));
        staff.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        staff.setFixedCellHeight(42);
        staff.setBackground(pale);
        staff.setForeground(INK);
        staff.setSelectionBackground(TEAL);
        staff.setSelectionForeground(Color.WHITE);
        left.add(new JScrollPane(staff));
        JPanel structure = new JPanel(new GridLayout(0, 1, 0, 8));
        structure.setOpaque(false);
        for (Faculty f : university.faculties) {
            structure.add(label(f.name, 16, INK, true));
            structure.add(label("Декан · " + f.dean.name, 14, TEAL, false));
            for (Institute i : f.institutes) {
                structure.add(label(i.name, 14, INK, false));
                structure.add(label(i.address, 14, MUTED, false));
            }
            structure.add(new JLabel(" "));
        }
        JScrollPane departments = new JScrollPane(structure);
        departments.setPreferredSize(new Dimension(265, 300));
        departments.getViewport().setBackground(pale);
        departments.setBorder(null);
        left.add(departments, BorderLayout.SOUTH);
        return left;
    }

    private JPanel details() {
        JPanel right = panel(Color.WHITE, 20, 28);
        JScrollPane info = new JScrollPane(profile);
        info.setBorder(null);
        info.setPreferredSize(new Dimension(650, 114));
        info.getViewport().setBackground(Color.WHITE);
        right.add(info, BorderLayout.NORTH);
        university.projects.forEach(p -> project.addItem(p.name));
        university.courses.forEach(c -> course.addItem(c.id + "  " + c.name));
        JPanel blocks = new JPanel(new GridLayout(2, 1, 0, 16));
        blocks.setOpaque(false);
        blocks.add(section("Работа над проектами", projects, project, hours, label("ч", 15, MUTED, false), save));
        blocks.add(section("Учебные курсы", courses, course, assign));
        right.add(blocks);
        right.add(status, BorderLayout.SOUTH);
        return right;
    }

    private JPanel section(String title, JLabel summary, JComponent... inputs) {
        JPanel box = panel(Color.WHITE, 0, 0);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(209, 222, 231)),
                new EmptyBorder(15, 0, 0, 0)));
        box.add(label(title, 18, TEAL, true), BorderLayout.NORTH);
        JScrollPane scroller = new JScrollPane(summary);
        scroller.getViewport().setBackground(Color.WHITE);
        scroller.setBorder(null);
        box.add(scroller);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setOpaque(false);
        for (JComponent input : inputs) {
            input.setFont(new Font("Dialog", Font.PLAIN, 14));
            int width = input instanceof JComboBox ? 285 : input.getPreferredSize().width;
            input.setPreferredSize(new Dimension(width, 36));
            row.add(input);
        }
        box.add(row, BorderLayout.SOUTH);
        return box;
    }

    private ResearchAssociate selected() {
        return people.get(staff.getSelectedIndex());
    }

    private void showHours() {
        Project chosen = university.projects.get(project.getSelectedIndex());
        hours.setText(selected().work.stream().filter(p -> p.project == chosen)
                .map(p -> String.valueOf(p.hours)).findFirst().orElse(""));
    }

    void recordHours() {
        try {
            int value = Integer.parseInt(hours.getText().trim());
            Project chosen = university.projects.get(project.getSelectedIndex());
            university.recordHours(selected(), chosen, value);
            refresh();
            message("Записано: " + selected().name + " · " + chosen.name + " · " + value + " ч", TEAL);
        } catch (NumberFormatException e) {
            message("Введите целое число часов", Color.RED.darker());
        } catch (IllegalArgumentException e) {
            message(e.getMessage(), Color.RED.darker());
        }
    }

    void assignCourse() {
        try {
            Course chosen = university.courses.get(course.getSelectedIndex());
            university.assignCourse(selected(), chosen);
            refresh();
            message("Курс «" + chosen.name + "» назначен: " + selected().name, TEAL);
        } catch (IllegalArgumentException e) {
            message(e.getMessage(), Color.RED.darker());
        }
    }

    private void message(String text, Color color) {
        status.setForeground(color);
        status.setText(text);
    }

    private void refresh() {
        ResearchAssociate person = selected();
        String chairs = person.institutes.stream().map(i -> i.name).collect(Collectors.joining(", "));
        String role = person instanceof Lecturer ? "Преподаватель" : "Научный сотрудник";
        profile.setText("<html><span style='font-size:17pt'><b>" + person.name + "</b></span> &nbsp; " + role
                + "<br>Код " + person.ssNo + " &nbsp; · &nbsp; " + person.email
                + "<br>Кафедры: " + chairs + "<br>Исследования: " + person.fieldOfStudy + "</html>");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        StringBuilder rows = new StringBuilder("<html>");
        for (Participation item : person.work) {
            Project p = item.project;
            rows.append(p.name).append(" &nbsp; · &nbsp; ").append(p.start.format(fmt)).append(" — ")
                    .append(p.end.format(fmt)).append(" &nbsp; · &nbsp; ").append(item.hours).append(" ч<br>");
        }
        projects.setText(rows + "<b>Всего: " + person.totalHours() + " ч</b></html>");
        boolean teaching = person instanceof Lecturer;
        assign.setEnabled(teaching);
        course.setEnabled(teaching);
        if (teaching) {
            Lecturer lecturer = (Lecturer) person;
            String list = lecturer.courses.stream().map(c -> c.id + " &nbsp; " + c.name + " · "
                    + number(c.weeklyDuration) + " ч/нед.").collect(Collectors.joining("<br>"));
            courses.setText("<html>" + list + "<br><b>Всего: " + number(lecturer.weeklyHours()) + " ч/нед.</b></html>");
        } else {
            courses.setText("Сотрудник не ведёт учебные курсы");
        }
        showHours();
    }

    private static String number(double value) {
        return String.valueOf(value).replaceFirst("[.]0$", "").replace('.', ',');
    }

    private static JPanel panel(Color color, int y, int x) {
        JPanel p = new JPanel(new BorderLayout(12, 14));
        p.setBackground(color);
        p.setBorder(new EmptyBorder(y, x, y, x));
        return p;
    }

    private static JLabel label(String text, int size, Color color, boolean bold) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Dialog", bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    private static JButton button(String name) {
        JButton button = new JButton(name);
        button.setBackground(INK);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(7, 17, 7, 17));
        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Университетская информационная система");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new UniversityApp(Demo.create()).root);
            frame.pack();
            frame.setMinimumSize(frame.getSize());
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
