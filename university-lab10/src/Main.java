import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Университетская информационная система");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new StaffPanel(new StaffService()));
            frame.pack();
            frame.setMinimumSize(new Dimension(1000, 620));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
final class Employee {
    final String name, department, position;
    int hours;
    Employee(String name, String department, String position, int hours) {
        this.name = name; this.department = department; this.position = position; this.hours = hours;
    }
}
final class StaffService {
    private final List<Employee> staff = new ArrayList<>();
    StaffService() {
        add("Иванова Анна Викторовна", "Информатика", "Доцент", 320);
        add("Петров Илья Олегович", "Математика", "Профессор", 280);
        add("Соколова Мария Игоревна", "Информатика", "Ассистент", 240);
        add("Орлов Дмитрий Павлович", "Физика", "Старший преподаватель", 300);
    }
    void add(String name, String department, String position, int hours) {
        if (name.isBlank() || department.isBlank() || position.isBlank() || hours < 0)
            throw new IllegalArgumentException("Заполните все поля; часы должны быть неотрицательными.");
        staff.add(new Employee(name.strip(), department.strip(), position.strip(), hours));
    }
    List<Employee> find(String query) {
        String q = query.strip().toLowerCase(Locale.ROOT);
        List<Employee> result = new ArrayList<>();
        for (Employee e : staff)
            if ((e.name + " " + e.department).toLowerCase(Locale.ROOT).contains(q)) result.add(e);
        return result;
    }
    void assign(Employee e, int hours) {
        if (hours < 0 || !staff.contains(e)) throw new IllegalArgumentException("Некорректная нагрузка или сотрудник.");
        e.hours = hours;
    }
    long totalHours() {
        long sum = 0;
        for (Employee e : staff) sum += e.hours;
        return sum;
    }
}
final class StaffPanel extends JPanel {
    private final StaffService service;
    final JTextField query = new JTextField(22), name = new JTextField(), department = new JTextField(),
            position = new JTextField(), initialHours = new JTextField("0"), assignedHours = new JTextField();
    final JButton search = new JButton("Найти"), add = new JButton("Добавить"),
            assign = new JButton("Сохранить нагрузку"), report = new JButton("Сформировать отчёт");
    final JLabel status = new JLabel(), reportResult = new JLabel("Отчёт ещё не сформирован");
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ФИО", "Кафедра", "Должность", "Часы"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    final JTable table = new JTable(model);
    private List<Employee> visible;
    StaffPanel(StaffService service) {
        this.service = service;
        setLayout(new BorderLayout(16, 16));
        setPreferredSize(new Dimension(1100, 660));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        setBackground(new Color(239, 243, 248));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Университетская информационная система");
        title.setFont(new Font("Dialog", Font.BOLD, 24)); title.setForeground(new Color(22, 46, 69));
        header.add(title, BorderLayout.NORTH);
        header.add(new JLabel("Учёт научно-педагогического состава • Отдел кадров"), BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10)); center.setOpaque(false);
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); toolbar.setOpaque(false);
        toolbar.add(new JLabel("ФИО или кафедра:")); toolbar.add(query); toolbar.add(search);
        center.add(toolbar, BorderLayout.NORTH);
        table.setRowHeight(34); table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setPreferredWidth(225);
        table.getColumnModel().getColumn(1).setPreferredWidth(105);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(45);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(table.getTableHeader());
        center.add(scroll, BorderLayout.CENTER);
        JPanel summary = new JPanel(new BorderLayout(8, 8));
        summary.setBorder(BorderFactory.createTitledBorder("Общая учебная нагрузка"));
        summary.add(report, BorderLayout.WEST); summary.add(reportResult, BorderLayout.CENTER);
        center.add(summary, BorderLayout.SOUTH); add(center, BorderLayout.CENTER);

        JPanel side = new JPanel(); side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setOpaque(false); side.setPreferredSize(new Dimension(300, 500));
        JPanel create = new JPanel(new GridLayout(0, 1, 4, 4));
        create.setBorder(BorderFactory.createTitledBorder("Новый сотрудник"));
        for (Component component : new Component[]{new JLabel("ФИО"), name, new JLabel("Кафедра"), department,
                new JLabel("Должность"), position, new JLabel("Начальная нагрузка, ч."), initialHours, add})
            create.add(component);
        create.setMaximumSize(new Dimension(300, 315));
        JPanel workload = new JPanel(new GridLayout(0, 1, 4, 4));
        workload.setBorder(BorderFactory.createTitledBorder("Назначение нагрузки"));
        workload.add(new JLabel("Выберите строку в таблице"));
        workload.add(new JLabel("Новая нагрузка, ч.")); workload.add(assignedHours); workload.add(assign);
        workload.setMaximumSize(new Dimension(300, 145));
        side.add(create); side.add(Box.createVerticalStrut(12)); side.add(workload);
        side.add(Box.createVerticalGlue()); add(side, BorderLayout.EAST);
        status.setForeground(new Color(25, 61, 93)); add(status, BorderLayout.SOUTH);
        search.addActionListener(e -> refresh()); query.addActionListener(e -> refresh());
        add.addActionListener(e -> addEmployee()); assign.addActionListener(e -> assignHours());
        report.addActionListener(e -> showReport()); refresh();
    }
    void refresh() {
        visible = service.find(query.getText());
        model.setRowCount(0);
        for (Employee e : visible) model.addRow(new Object[]{e.name, e.department, e.position, e.hours});
        status.setText("Найдено сотрудников: " + visible.size());
    }
    void addEmployee() {
        try {
            service.add(name.getText(), department.getText(), position.getText(), Integer.parseInt(initialHours.getText().strip()));
            name.setText(""); department.setText(""); position.setText(""); initialHours.setText("0");
            query.setText(""); refresh(); reportResult.setText("Данные изменились — обновите отчёт");
            status.setText("Сотрудник добавлен. Всего: " + visible.size());
        } catch (IllegalArgumentException ex) { status.setText("Ошибка: заполните поля, часы — целое число ≥ 0."); }
    }
    void assignHours() {
        int i = table.getSelectedRow();
        if (i < 0) { status.setText("Ошибка: выберите сотрудника в таблице."); return; }
        try {
            service.assign(visible.get(i), Integer.parseInt(assignedHours.getText().strip()));
            refresh(); reportResult.setText("Данные изменились — обновите отчёт");
            status.setText("Учебная нагрузка сохранена.");
        } catch (IllegalArgumentException ex) { status.setText("Ошибка: часы должны быть целым числом ≥ 0."); }
    }
    void showReport() { reportResult.setText("Всего: " + service.totalHours() + " ч."); }
}
