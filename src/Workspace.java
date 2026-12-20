import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Function;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Формы меняют общую модель. После сохранения списки строятся заново. */
public class Workspace {
    private final University university;
    private final Runnable changed;
    final JPanel page = new JPanel(new BorderLayout(24, 18));
    final JPanel form = new JPanel(new GridLayout(0, 2, 14, 14));
    final JLabel notice = new JLabel(" ");
    final JButton submit = new JButton("Сохранить");
    final JList<String> actions;
    private Runnable command;

    public Workspace(University university, Runnable changed, boolean personnel) {
        this.university = university;
        this.changed = changed;
        String[] office = {"Регистрация сотрудника", "Новый факультет", "Новая кафедра",
                "Назначение декана", "Прикрепление к кафедре"};
        String[] academic = {"Новый проект", "Новый курс"};
        actions = new JList<>(personnel ? office : academic);
        actions.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        actions.setFixedCellHeight(46);
        actions.setFixedCellWidth(265);
        actions.setFont(new Font("Dialog", Font.PLAIN, 16));
        actions.setSelectionBackground(new Color(0, 110, 102));
        actions.setSelectionForeground(Color.WHITE);
        actions.setBorder(new EmptyBorder(10, 10, 10, 10));
        page.setBorder(new EmptyBorder(26, 22, 26, 22));
        page.add(actions, BorderLayout.WEST);
        JPanel editor = new JPanel(new BorderLayout(0, 24));
        editor.setBackground(Color.WHITE);
        editor.setBorder(new EmptyBorder(24, 28, 24, 28));
        form.setOpaque(false);
        editor.add(form, BorderLayout.NORTH);
        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setOpaque(false);
        submit.setPreferredSize(new Dimension(160, 42));
        submit.setBackground(new Color(23, 45, 70));
        submit.setForeground(Color.WHITE);
        footer.add(submit, BorderLayout.EAST);
        footer.add(notice);
        editor.add(footer, BorderLayout.SOUTH);
        page.add(editor);
        actions.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) edit(actions.getSelectedIndex() + (personnel ? 0 : 5));
        });
        submit.addActionListener(event -> apply());
        actions.setSelectedIndex(0);
    }

    private void apply() {
        try {
            command.run();
        } catch (NumberFormatException e) {
            error("Проверьте числовые поля");
            return;
        } catch (DateTimeParseException e) {
            error("Введите дату в формате ГГГГ-ММ-ДД");
            return;
        } catch (IllegalArgumentException e) {
            error(e.getMessage());
            return;
        }
        changed.run();
    }

    private void error(String text) {
        notice.setForeground(new Color(164, 37, 43));
        notice.setText(text);
    }

    private void row(String title, JComponent input) {
        JLabel label = new JLabel(title);
        label.setLabelFor(input);
        input.setPreferredSize(new Dimension(270, 36));
        Font font = new Font("Dialog", Font.PLAIN, 15);
        label.setFont(font);
        input.setFont(font);
        form.add(label);
        form.add(input);
    }

    private JTextField field(String title) {
        JTextField value = new JTextField();
        row(title, value);
        return value;
    }

    private String text(JTextField field) {
        String value = field.getText().strip();
        if (value.isEmpty() || value.contains("<") || value.contains(">"))
            throw new IllegalArgumentException("Заполните все поля без знаков < и >");
        return value;
    }

    private <T> JComboBox<String> pick(String title, List<T> list, Function<T, String> caption) {
        JComboBox<String> box = new JComboBox<>(list.stream().map(caption).toArray(String[]::new));
        row(title, box);
        if (list.isEmpty()) {
            submit.setEnabled(false);
            error("Нет доступных значений для поля «" + title + "»");
        }
        return box;
    }

    private void employeeForm() {
        JComboBox<String> role = new JComboBox<>(new String[]{"Научный сотрудник", "Преподаватель", "Административный сотрудник"});
        row("Должность", role);
        JTextField code = field("Социальный код");
        JTextField name = field("Имя и фамилия");
        JTextField email = field("Электронная почта");
        JTextField area = field("Область исследований");
        List<Institute> institutes = university.institutes();
        var chair = pick("Кафедра", institutes, i -> i.name);
        var course = pick("Первый курс", university.courses, c -> c.name);
        course.setEnabled(false);
        role.addActionListener(e -> {
            area.setEnabled(role.getSelectedIndex() != 2);
            chair.setEnabled(area.isEnabled());
            course.setEnabled(role.getSelectedIndex() == 1);
        });
        command = () -> {
            int id = Integer.parseInt(text(code));
            String fullName = text(name);
            String mail = text(email);
            if (!mail.matches("[^@\\s]+@[^@\\s]+[.][^@\\s]+"))
                throw new IllegalArgumentException("Проверьте адрес электронной почты");
            Employee employee;
            if (role.getSelectedIndex() == 2) {
                employee = new AdministrativeEmployee(id, fullName, mail);
            } else {
                var chairs = List.of(institutes.get(chair.getSelectedIndex()));
                employee = role.getSelectedIndex() == 1
                        ? new Lecturer(id, fullName, mail, text(area), chairs, university.courses.get(course.getSelectedIndex()))
                        : new ResearchAssociate(id, fullName, mail, text(area), chairs);
            }
            university.register(employee);
        };
    }

    private void edit(int index) {
        form.removeAll();
        notice.setText(" ");
        submit.setEnabled(true);
        List<Faculty> faculties = university.faculties;
        List<Employee> candidates = university.staff.stream()
                .filter(p -> faculties.stream().noneMatch(f -> f.dean == p)).toList();
        switch (index) {
            case 0 -> employeeForm();
            case 1 -> {
                var name = field("Название факультета");
                var dean = pick("Декан", candidates, p -> p.ssNo + " · " + p.name);
                var first = field("Первая кафедра");
                var address = field("Адрес кафедры");
                command = () -> university.addFaculty(new Faculty(text(name), candidates.get(dean.getSelectedIndex()),
                        List.of(new Institute(text(first), text(address)))));
            }
            case 2 -> {
                var faculty = pick("Факультет", faculties, f -> f.name);
                var name = field("Название кафедры");
                var address = field("Адрес");
                command = () -> university.addInstitute(faculties.get(faculty.getSelectedIndex()),
                        new Institute(text(name), text(address)));
            }
            case 3 -> {
                var faculty = pick("Факультет", faculties, f -> f.name);
                var dean = pick("Новый декан", candidates, p -> p.ssNo + " · " + p.name);
                command = () -> university.appoint(faculties.get(faculty.getSelectedIndex()), candidates.get(dean.getSelectedIndex()));
            }
            case 4 -> {
                List<ResearchAssociate> staff = university.staff.stream().filter(ResearchAssociate.class::isInstance)
                        .map(ResearchAssociate.class::cast).toList();
                var person = pick("Сотрудник", staff, p -> p.ssNo + " · " + p.name);
                var chairs = university.institutes();
                var chair = pick("Дополнительная кафедра", chairs, i -> i.name);
                command = () -> university.attach(staff.get(person.getSelectedIndex()), chairs.get(chair.getSelectedIndex()));
            }
            case 5 -> {
                var name = field("Название проекта");
                var start = field("Начало (ГГГГ-ММ-ДД)");
                var end = field("Окончание (ГГГГ-ММ-ДД)");
                command = () -> university.addProject(new Project(text(name), LocalDate.parse(text(start)), LocalDate.parse(text(end))));
            }
            case 6 -> {
                var id = field("Номер курса");
                var name = field("Название курса");
                var hours = field("Часов в неделю");
                command = () -> university.addCourse(new Course(Integer.parseInt(text(id)), text(name),
                        Double.parseDouble(text(hours).replace(',', '.'))));
            }
            default -> throw new IllegalArgumentException("Неизвестный раздел");
        }
        form.revalidate();
        form.repaint();
    }
}
