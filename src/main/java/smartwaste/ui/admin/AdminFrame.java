package smartwaste.ui.admin;

import java.awt.*;
import javax.swing.*;
import smartwaste.model.Admin;
import smartwaste.model.LokasiPenampungan;
import static smartwaste.ui.UITheme.*;

public final class AdminFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel pnlKonten = new JPanel(cards);
    private final DashboardPanel pnlDashboard;
    private final DataPanel pnlData;
    private final PenugasanPanel pnlPenugasan;
    private final RiwayatPanel pnlRiwayat;

    public AdminFrame(Admin admin) {
        super("Dashboard Admin");
        JPanel root = panel();
        JPanel menu = panel();
        menu.add(fields(title("Smart Waste"), admin.getNama(), menu("Dashboard", "dashboard"),
                menu("Data", "data"), menu("Penugasan", "penugasan"), menu("Riwayat", "riwayat")), BorderLayout.NORTH);
        menu.add(exit(this), BorderLayout.SOUTH);

        pnlDashboard = new DashboardPanel(admin, this::bukaPenugasanUntukLokasi);
        pnlData = new DataPanel();
        pnlPenugasan = new PenugasanPanel();
        pnlRiwayat = new RiwayatPanel();

        pnlKonten.add(pnlDashboard, "dashboard");
        pnlKonten.add(pnlData, "data");
        pnlKonten.add(pnlPenugasan, "penugasan");
        pnlKonten.add(pnlRiwayat, "riwayat");

        root.add(menu, BorderLayout.WEST);
        root.add(pnlKonten, BorderLayout.CENTER);
        frame(this, root, 1130, 670);
    }

    void bukaPenugasanUntukLokasi(LokasiPenampungan lokasi) {
        pnlPenugasan.pilihLokasi(lokasi);
        cards.show(pnlKonten, "penugasan");
    }

    private JButton menu(String label, String card) {
        JButton button = new JButton(label);
        button.addActionListener(event -> {
            if ("dashboard".equals(card)) {
                pnlDashboard.muatData();
            } else if ("data".equals(card)) {
                pnlData.muatSemuaData();
            } else if ("penugasan".equals(card)) {
                pnlPenugasan.muatData();
            } else if ("riwayat".equals(card)) {
                pnlRiwayat.muatData();
            }
            cards.show(pnlKonten, card);
        });
        return button;
    }
}