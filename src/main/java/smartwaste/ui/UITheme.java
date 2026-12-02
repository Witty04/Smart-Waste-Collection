package smartwaste.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public final class UITheme {
    private static final Color GREEN = new Color(19, 110, 89);
    private static final Color BACKGROUND = new Color(242, 247, 245);
    public static final String ALUR = "Ditugaskan  →  OTW  →  Berlangsung  →  Selesai";

    private UITheme() {}

    public static void frame(JFrame window, JComponent content, int width, int height) {
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setContentPane(content);
        window.setSize(width, height);
        window.setLocationRelativeTo(null);
    }

    public static JPanel panel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        return panel;
    }

    public static JPanel fields(Object... items) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.setBackground(Color.WHITE);
        for (Object item : items) {
            JComponent component = item instanceof String text ? new JLabel(text) : (JComponent) item;
            component.setAlignmentX(Component.LEFT_ALIGNMENT);
            if (component instanceof JTextField || component instanceof JComboBox<?>) {
                component.setMaximumSize(new Dimension(Integer.MAX_VALUE, component.getPreferredSize().height));
            }
            panel.add(component);
            panel.add(Box.createVerticalStrut(8));
        }
        return panel;
    }

    public static JLabel title(String name) {
        JLabel label = new JLabel(name);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 20f));
        label.setForeground(GREEN);
        return label;
    }

    public static JButton primaryButton(String label) {
        JButton button = new JButton(label);
        button.setForeground(Color.WHITE);
        button.setBackground(GREEN);
        return button;
    }

    public static void todo(Component parent, int owner, String task) {
        JOptionPane.showMessageDialog(parent, "TODO [ANGGOTA " + owner + "]: " + task);
    }

    public static JButton exit(JFrame window) {
        JButton button = new JButton("Keluar");
        button.addActionListener(event -> {
            window.dispose();
            new LoginFrame().setVisible(true);
        });
        return button;
    }

    public static JTable table(String[] columns, Object[][] rows) {
        JTable table = new JTable(new DefaultTableModel(rows, columns) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(27);
        table.setFillsViewportHeight(true);
        return table;
    }
}
