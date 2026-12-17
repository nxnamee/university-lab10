import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

public class StaffTest {
    static void check(boolean value, String test) {
        if (!value) throw new AssertionError(test);
        System.out.println("PASS: " + test);
    }
    static void layout(Container c) {
        c.doLayout();
        for (Component child : c.getComponents()) if (child instanceof Container p) layout(p);
    }
    static void capture(StaffPanel panel, String file) throws Exception {
        if (!GraphicsEnvironment.isHeadless()) {
            panel.paintImmediately(0, 0, panel.getWidth(), panel.getHeight());
            Toolkit.getDefaultToolkit().sync();
            Point origin = panel.getLocationOnScreen();
            BufferedImage screen = new Robot().createScreenCapture(new Rectangle(origin.x, origin.y, panel.getWidth(), panel.getHeight()));
            ImageIO.write(screen, "png", new File(file));
            return;
        }
        panel.setSize(panel.getPreferredSize());
        layout(panel);
        BufferedImage image = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        panel.printAll(g);
        g.dispose();
        ImageIO.write(image, "png", new File(file));
    }
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                StaffService service = new StaffService();
                StaffPanel p = new StaffPanel(service);
                JFrame frame = null;
                if (!GraphicsEnvironment.isHeadless()) {
                    frame = new JFrame("Университетская информационная система");
                    frame.setContentPane(p);
                    frame.pack();
                    frame.setLocation(60, 80);
                    frame.setVisible(true);
                }
                check(p.table.getRowCount() == 4, "UC1: initial records");
                p.query.setText("ИНФОРМАТИКА"); p.search.doClick();
                check(p.table.getRowCount() == 2, "UC1: case-insensitive search");
                p.query.setText("несуществующая кафедра"); p.search.doClick();
                check(p.table.getRowCount() == 0, "UC1: empty result");
                capture(p, "images/search-empty.png");
                p.query.setText(""); p.search.doClick();
                p.add.doClick();
                check(p.table.getRowCount() == 4 && p.status.getText().startsWith("Ошибка"), "UC2: reject empty fields");
                p.name.setText("Кузнецова Елена Андреевна"); p.department.setText("Информатика");
                p.position.setText("Доцент"); p.initialHours.setText("210"); p.add.doClick();
                check(p.table.getRowCount() == 5 && service.totalHours() == 1350, "UC2: add employee");
                p.assign.doClick();
                check(p.status.getText().contains("выберите"), "UC3: no selected employee");
                p.table.setRowSelectionInterval(4,4); p.assignedHours.setText("-1"); p.assign.doClick();
                check(service.totalHours() == 1350, "UC3: negative hours rejected");
                p.assignedHours.setText("260"); p.assign.doClick();
                check(service.totalHours() == 1400 && p.table.getValueAt(4,3).equals(260), "UC3: update workload");
                capture(p, "images/workload.png");
                p.report.doClick();
                check(p.reportResult.getText().equals("Всего: 1400 ч."), "UC4: total hours");
                p.query.setText("Информатика"); p.search.doClick(); p.report.doClick();
                check(p.reportResult.getText().equals("Всего: 1400 ч."), "UC4: report independent of filter");
                p.query.setText(""); p.search.doClick();
                capture(p, "images/run.png");
                if (frame != null) frame.dispose();
            } catch (Exception ex) { throw new RuntimeException(ex); }
        });
    }
}
