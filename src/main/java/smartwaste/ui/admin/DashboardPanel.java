package smartwaste.ui.admin;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import smartwaste.config.DatabaseConnection;
import smartwaste.dao.LaporanDAO;
import smartwaste.dao.PenggunaDAO;
import smartwaste.dao.mysql.MysqlLaporanDAO;
import smartwaste.dao.mysql.MysqlPenggunaDAO;
import smartwaste.model.*;
import smartwaste.service.DataStore;
import static smartwaste.ui.UITheme.*;

final class DashboardPanel extends JPanel {
    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM, HH:mm", LOCALE_ID);

    private final Admin admin;
    private final Consumer<LokasiPenampungan> onBuatTugas;
    private final LaporanDAO laporanDAO = new MysqlLaporanDAO();
    private final PenggunaDAO penggunaDAO = new MysqlPenggunaDAO();
    private final PrioritasPengangkutan calculator = new PrioritasPengangkutan();

    private final JTable tblPrioritas;
    private final JButton btnBuatTugas = primaryButton("Buat Tugas");
    private final JButton btnPeriksa = primaryButton("Periksa Laporan");
    private final JButton btnMuatUlang = new JButton("Muat Ulang");

    private final JLabel lblTotalLaporan = title("0");
    private final JLabel lblPrioritasTinggi = title("0");
    private final JLabel lblPetugasTersedia = title("0");
    private final JLabel lblTugasBerjalan = title("0");

    private List<LaporanKapasitas> daftarLaporanTerbaru = new ArrayList<>();

    DashboardPanel(Admin admin) {
        this(admin, null);
    }

    DashboardPanel(Admin admin, Consumer<LokasiPenampungan> onBuatTugas) {
        super(new BorderLayout(12, 12));
        this.admin = admin;
        this.onBuatTugas = onBuatTugas;

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Blok", "Kapasitas", "Waktu Lapor", "Prioritas", "Aksi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };

        tblPrioritas = new JTable(model);
        tblPrioritas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPrioritas.setRowHeight(32);
        tblPrioritas.setFillsViewportHeight(true);
        aturRendererTabel();

        JPanel stats = new JPanel(new GridLayout(1, 4, 8, 0));
        stats.add(fields(lblTotalLaporan, "Laporan terbaru"));
        stats.add(fields(lblPrioritasTinggi, "Prioritas tinggi"));
        stats.add(fields(lblPetugasTersedia, "Petugas tersedia"));
        stats.add(fields(lblTugasBerjalan, "Tugas berjalan"));

        JPanel body = panel();
        body.add(title("Rekomendasi Prioritas Pengangkutan"), BorderLayout.NORTH);
        body.add(new JScrollPane(tblPrioritas), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        footer.add(btnBuatTugas);
        footer.add(btnPeriksa);
        footer.add(btnMuatUlang);
        footer.add(new JLabel("Tinggi 90-100% | Sedang 60-89% | Rendah di bawah 60%. Admin tetap menentukan penugasan."));
        body.add(footer, BorderLayout.SOUTH);

        add(stats, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        btnBuatTugas.addActionListener(event -> buatTugasDariBarisTerpilih());
        btnPeriksa.addActionListener(event -> periksa());
        btnMuatUlang.addActionListener(event -> muatData());

        muatData();
    }

    private void aturRendererTabel() {
        tblPrioritas.getColumnModel().getColumn(1).setCellRenderer((table, value, selected, focus, row, column) -> {
            int percent = (Integer) value;
            JProgressBar progress = new JProgressBar(0, 100);
            progress.setValue(percent);
            progress.setString(percent + "%");
            progress.setStringPainted(true);
            return progress;
        });

        tblPrioritas.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                super.setValue(value);
                setFont(getFont().deriveFont(Font.BOLD));
                setForeground(switch (String.valueOf(value).toLowerCase(Locale.ROOT)) {
                    case "tinggi" -> new Color(155, 38, 48);
                    case "sedang" -> new Color(134, 81, 8);
                    default -> new Color(19, 110, 89);
                });
            }
        });

        tblPrioritas.getColumnModel().getColumn(4).setCellRenderer(new AksiBuatTugasRenderer());
        tblPrioritas.getColumnModel().getColumn(4).setCellEditor(new AksiBuatTugasEditor());
        tblPrioritas.getColumnModel().getColumn(4).setPreferredWidth(120);
    }

    void muatData() {
        List<LaporanKapasitas> reports;
        int petugasTersedia;
        int tugasBerjalan;

        try {
            reports = new ArrayList<>(laporanDAO.findLatestByLocation());
            reports.sort((a, b) -> Integer.compare(b.getKapasitas(), a.getKapasitas()));

            petugasTersedia = (int) penggunaDAO.findAllPetugas().stream()
                    .filter(Petugas::isTersedia)
                    .count();
            tugasBerjalan = hitungTugasBerjalanDb();
        } catch (SQLException ex) {
            DataStore data = DataStore.getInstance();
            reports = admin.lihatRekomendasi();
            petugasTersedia = data.getPetugasTersedia().size();
            tugasBerjalan = (int) data.getDaftarPenugasan().stream()
                    .filter(t -> t.getStatus() != StatusPenugasan.SELESAI)
                    .count();
        }

        daftarLaporanTerbaru = reports;

        DefaultTableModel model = (DefaultTableModel) tblPrioritas.getModel();
        model.setRowCount(0);
        for (LaporanKapasitas report : reports) {
            model.addRow(new Object[]{
                    report.getLokasi(),
                    report.getKapasitas(),
                    report.getTanggalLaporan().format(DATE_FORMAT),
                    calculator.hitungPrioritas(report.getKapasitas()).getLabel(),
                    "Buat Tugas"
            });
        }

        long tinggiCount = reports.stream().filter(r -> r.getKapasitas() >= 90).count();
        lblTotalLaporan.setText(String.valueOf(reports.size()));
        lblPrioritasTinggi.setText(String.valueOf(tinggiCount));
        lblPetugasTersedia.setText(String.valueOf(petugasTersedia));
        lblTugasBerjalan.setText(String.valueOf(tugasBerjalan));
    }

    private int hitungTugasBerjalanDb() throws SQLException {
        String sql = "SELECT COUNT(*) FROM penugasan_pengangkutan WHERE status <> 'SELESAI'";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void buatTugasDariBarisTerpilih() {
        int selectedRow = tblPrioritas.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= daftarLaporanTerbaru.size()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih baris lokasi pada tabel prioritas terlebih dahulu.",
                    "Pilih Lokasi",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        buatTugasUntukBaris(selectedRow);
    }

    private void buatTugasUntukBaris(int row) {
        if (row < 0 || row >= daftarLaporanTerbaru.size()) {
            return;
        }
        LokasiPenampungan lokasi = daftarLaporanTerbaru.get(row).getLokasi();
        if (onBuatTugas != null) {
            onBuatTugas.accept(lokasi);
        } else {
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window instanceof AdminFrame frame) {
                frame.bukaPenugasanUntukLokasi(lokasi);
            }
        }
    }

    private void periksa() {
        int selectedRow = tblPrioritas.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= daftarLaporanTerbaru.size()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih baris laporan pada tabel terlebih dahulu.",
                    "Pilih Laporan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        LaporanKapasitas laporan = daftarLaporanTerbaru.get(selectedRow);
        if (laporan.getStatus() == StatusLaporan.DIPERIKSA) {
            JOptionPane.showMessageDialog(this,
                    "Laporan untuk " + laporan.getLokasi().getNamaBlok() + " sudah berstatus DIPERIKSA.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Tandai laporan " + laporan.getLokasi().getNamaBlok()
                        + " (" + laporan.getKapasitas() + "%) sebagai DIPERIKSA?",
                "Konfirmasi Pemeriksaan Laporan",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            laporanDAO.markReviewed(laporan.getIdLaporan());
            sinkronkanDataStore(laporan.getIdLaporan());
            muatData();
            JOptionPane.showMessageDialog(this,
                    "Status laporan berhasil diperbarui menjadi DIPERIKSA.",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memperbarui status laporan: " + ex.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sinkronkanDataStore(String idLaporan) {
        for (LaporanKapasitas item : DataStore.getInstance().getDaftarLaporan()) {
            if (item.getIdLaporan().equals(idLaporan)) {
                item.tandaiDiperiksa();
                break;
            }
        }
    }

    private static final class AksiBuatTugasRenderer extends JPanel implements TableCellRenderer {
        private final JButton btn = primaryButton("Buat Tugas");

        AksiBuatTugasRenderer() {
            super(new FlowLayout(FlowLayout.CENTER, 0, 2));
            btn.setMargin(new Insets(2, 10, 2, 10));
            add(btn);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            return this;
        }
    }

    private final class AksiBuatTugasEditor extends AbstractCellEditor implements TableCellEditor {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 2));
        private final JButton btn = primaryButton("Buat Tugas");
        private int editingRow = -1;

        AksiBuatTugasEditor() {
            btn.setMargin(new Insets(2, 10, 2, 10));
            panel.add(btn);
            btn.addActionListener(e -> {
                int targetRow = editingRow;
                fireEditingStopped();
                SwingUtilities.invokeLater(() -> buatTugasUntukBaris(targetRow));
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.editingRow = row;
            panel.setBackground(table.getSelectionBackground());
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "Buat Tugas";
        }
    }
}