package smartwaste.ui.admin;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import smartwaste.model.*;
import smartwaste.service.DataStore;
import static smartwaste.ui.UITheme.*;

final class DashboardPanel extends JPanel {
    private final JTable tblPrioritas;
    private final JButton btnBuatTugas = primaryButton("Buat Tugas");
    private final JButton btnPeriksa = primaryButton("Periksa Laporan");

    DashboardPanel(Admin admin) {
        super(new BorderLayout(12, 12));
        var reports = admin.lihatRekomendasi();
        var calculator = new PrioritasPengangkutan();
        var date = DateTimeFormatter.ofPattern("dd/MM HH:mm");
        Object[][] rows = reports.stream().map(report -> new Object[] {
            report.getLokasi(), report.getKapasitas(), report.getTanggalLaporan().format(date),
            calculator.hitungPrioritas(report.getKapasitas()).getLabel(), "Pilih baris"
        }).toArray(Object[][]::new);
        tblPrioritas = table(new String[]{"Blok", "Kapasitas", "Waktu Lapor", "Prioritas", "Aksi"}, rows);
        tblPrioritas.getColumnModel().getColumn(1).setCellRenderer((table, value, selected, focus, row, column) -> {
            int percent = (Integer) value;
            JProgressBar progress = new JProgressBar(0, 100);
            progress.setValue(percent);
            progress.setString(percent + "%");
            progress.setStringPainted(true);
            return progress;
        });
        tblPrioritas.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override protected void setValue(Object value) {
                super.setValue(value);
                setForeground(switch (String.valueOf(value).toLowerCase(java.util.Locale.ROOT)) {
                    case "tinggi" -> new Color(155, 38, 48);
                    case "sedang" -> new Color(134, 81, 8);
                    default -> new Color(19, 110, 89);
                });
            }
        });

        var data = DataStore.getInstance();
        JPanel stats = new JPanel(new GridLayout(1, 4, 8, 0));
        stats.add(fields(title("" + reports.size()), "Laporan terbaru"));
        stats.add(fields(title("" + reports.stream().filter(r -> r.getKapasitas() >= 90).count()), "Prioritas tinggi"));
        stats.add(fields(title("" + data.getPetugasTersedia().size()), "Petugas tersedia"));
        stats.add(fields(title("" + data.getDaftarPenugasan().stream()
                .filter(t -> t.getStatus() != StatusPenugasan.SELESAI).count()), "Tugas berjalan"));
        JPanel body = panel();
        body.add(title("Rekomendasi Prioritas Pengangkutan"), BorderLayout.NORTH);
        body.add(new JScrollPane(tblPrioritas));
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.add(btnBuatTugas);
        footer.add(btnPeriksa);
        footer.add(new JLabel("Tinggi 90–100% | Sedang 60–89% | Rendah <60%"));
        body.add(footer, BorderLayout.SOUTH);
        add(stats, BorderLayout.NORTH);
        add(body);
        btnBuatTugas.addActionListener(event -> buatTugas());
        btnPeriksa.addActionListener(event -> periksa());
    }

    private void buatTugas() {
        // TODO [ANGGOTA 2]: Teruskan lokasi terpilih ke panel Penugasan.
        todo(this, 2, "Buka penugasan untuk lokasi yang dipilih.");
    }

    private void periksa() {
        // TODO [ANGGOTA 2]: Konfirmasi, simpan status DIPERIKSA, dan muat ulang KPI dari DB.
        todo(this, 2, "Periksa laporan dan muat ulang dashboard.");
    }
}
