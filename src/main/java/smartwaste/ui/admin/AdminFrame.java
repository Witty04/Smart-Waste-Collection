package smartwaste.ui.admin;

import java.awt.*;
import javax.swing.*;
import smartwaste.model.Admin;
import static smartwaste.ui.UITheme.*;

public final class AdminFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel pnlKonten = new JPanel(cards);

    public AdminFrame(Admin admin) {
        super("Dashboard Admin");
        JPanel root = panel();
        JPanel menu = panel();
        menu.add(fields(title("Smart Waste"), admin.getNama(), menu("Dashboard", "dashboard"),
                menu("Data", "data"), menu("Penugasan", "penugasan"), menu("Riwayat", "riwayat")), BorderLayout.NORTH);
        menu.add(exit(this), BorderLayout.SOUTH);
        pnlKonten.add(new DashboardPanel(admin), "dashboard");
        pnlKonten.add(new DataPanel(), "data");
        pnlKonten.add(new PenugasanPanel(), "penugasan");
        pnlKonten.add(new RiwayatPanel(), "riwayat");
        root.add(menu, BorderLayout.WEST);
        root.add(pnlKonten, BorderLayout.CENTER);
        frame(this, root, 1130, 670);
    }

    private JButton menu(String label, String card) {
        JButton button = new JButton(label);
        button.addActionListener(event -> cards.show(pnlKonten, card));
        return button;
    }
}
