package smartwaste.ui.admin;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import smartwaste.dao.LaporanDAO;
import smartwaste.dao.LokasiDAO;
import smartwaste.dao.PenugasanDAO;
import smartwaste.dao.mysql.MysqlLaporanDAO;
import smartwaste.dao.mysql.MysqlLokasiDAO;
import smartwaste.dao.mysql.MysqlPenugasanDAO;
import smartwaste.model.LaporanKapasitas;
import smartwaste.model.LokasiPenampungan;
import smartwaste.model.PenugasanPengangkutan;
import smartwaste.service.DataStore;
import static smartwaste.ui.UITheme.*;

final class RiwayatPanel extends JPanel {
    private static final DateTimeFormatter FORMAT_INPUT_TANGGAL = DateTimeFormatter
            .ofPattern("dd-MM-uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMAT_TAMPIL_WAKTU = DateTimeFormatter
            .ofPattern("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"));

    private final LokasiDAO lokasiDAO = new MysqlLokasiDAO();
    private final LaporanDAO laporanDAO = new MysqlLaporanDAO();
    private final PenugasanDAO penugasanDAO = new MysqlPenugasanDAO();

    private final JTabbedPane tabRiwayat = new JTabbedPane();
    private final JTextField txtDari = buatFieldTanggal("dd-MM-yyyy");
    private final JTextField txtSampai = buatFieldTanggal("dd-MM-yyyy");
    private final JComboBox<Object> cmbBlok = new JComboBox<>();
    private final JButton btnTampilkan = primaryButton("Tampilkan");
    private final JButton btnReset = new JButton("Reset");

    private final JTable tblLaporan;
    private final JTable tblRiwayat;
    private final JLabel lblCatatan = new JLabel("Pilih laporan untuk melihat catatan (hanya baca).");
    private final JLabel lblRingkasan = new JLabel(" ");

    private List<LaporanKapasitas> daftarLaporan = new ArrayList<>();
    private List<PenugasanPengangkutan> daftarPenugasan = new ArrayList<>();

    RiwayatPanel() {
        super(new BorderLayout(8, 8));
        setOpaque(false);

        tblLaporan = table(new String[]{"Waktu", "Blok", "Kapasitas", "Pelapor", "Status"}, new Object[0][0]);
        tblRiwayat = table(new String[]{"Tanggal", "Blok", "Petugas", "Kendaraan", "Status Akhir", "Selesai"}, new Object[0][0]);

        txtDari.setToolTipText("Format: dd-MM-yyyy (kosongkan jika tanpa batas awal)");
        txtSampai.setToolTipText("Format: dd-MM-yyyy (kosongkan jika tanpa batas akhir)");

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filters.setBackground(Color.WHITE);
        filters.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 226, 222)),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        filters.add(new JLabel("Dari tanggal"));
        filters.add(txtDari);
        filters.add(new JLabel("Sampai tanggal"));
        filters.add(txtSampai);
        filters.add(new JLabel("Blok"));
        filters.add(cmbBlok);
        filters.add(btnTampilkan);
        filters.add(btnReset);

        lblCatatan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 226, 222)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        lblCatatan.setOpaque(true);
        lblCatatan.setBackground(Color.WHITE);

        tblLaporan.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                perbaruiCatatan();
            }
        });

        JPanel reportTab = panel();
        reportTab.add(new JScrollPane(tblLaporan), BorderLayout.CENTER);
        reportTab.add(lblCatatan, BorderLayout.SOUTH);

        JPanel taskTab = panel();
        taskTab.add(new JScrollPane(tblRiwayat), BorderLayout.CENTER);

        tabRiwayat.addTab("Riwayat Laporan", reportTab);
        tabRiwayat.addTab("Riwayat Pengangkutan", taskTab);

        lblRingkasan.setForeground(new Color(90, 105, 100));

        add(filters, BorderLayout.NORTH);
        add(tabRiwayat, BorderLayout.CENTER);
        add(lblRingkasan, BorderLayout.SOUTH);

        btnTampilkan.addActionListener(event -> filter());
        btnReset.addActionListener(event -> resetFilter());
        txtDari.addActionListener(event -> filter());
        txtSampai.addActionListener(event -> filter());

        muatData();
    }

    private static JTextField buatFieldTanggal(String placeholder) {
        return new JTextField(10) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(Color.GRAY);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    FontMetrics fm = g2.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(placeholder, getInsets().left + 4, y);
                    g2.dispose();
                }
            }
        };
    }

    void muatData() {
        muatDaftarBlok();
        filter();
    }

    private void muatDaftarBlok() {
        Object terpilih = cmbBlok.getSelectedItem();
        String idLokasiTerpilih = (terpilih instanceof LokasiPenampungan l) ? l.getIdLokasi() : null;

        List<LokasiPenampungan> lokasiList;
        try {
            lokasiList = lokasiDAO.findAll();
        } catch (SQLException ex) {
            lokasiList = new ArrayList<>(DataStore.getInstance().getDaftarLokasi());
        }

        cmbBlok.removeAllItems();
        cmbBlok.addItem("Semua");
        int idxPilih = 0;
        for (int i = 0; i < lokasiList.size(); i++) {
            LokasiPenampungan lok = lokasiList.get(i);
            cmbBlok.addItem(lok);
            if (idLokasiTerpilih != null && idLokasiTerpilih.equals(lok.getIdLokasi())) {
                idxPilih = i + 1;
            }
        }
        cmbBlok.setSelectedIndex(idxPilih);
    }

    private void resetFilter() {
        txtDari.setText("");
        txtSampai.setText("");
        if (cmbBlok.getItemCount() > 0) {
            cmbBlok.setSelectedIndex(0);
        }
        filter();
    }

    private void filter() {
        LocalDateTime dari = null;
        LocalDateTime sampai = null;

        String teksDari = txtDari.getText().trim();
        if (!teksDari.isEmpty()) {
            try {
                dari = LocalDate.parse(teksDari, FORMAT_INPUT_TANGGAL).atStartOfDay();
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this,
                        "Format 'Dari tanggal' tidak valid. Gunakan dd-MM-yyyy (contoh: 25-11-2026).",
                        "Validasi Tanggal",
                        JOptionPane.WARNING_MESSAGE);
                txtDari.requestFocusInWindow();
                return;
            }
        }

        String teksSampai = txtSampai.getText().trim();
        if (!teksSampai.isEmpty()) {
            try {
                sampai = LocalDate.parse(teksSampai, FORMAT_INPUT_TANGGAL).atTime(LocalTime.of(23, 59, 59));
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this,
                        "Format 'Sampai tanggal' tidak valid. Gunakan dd-MM-yyyy (contoh: 30-11-2026).",
                        "Validasi Tanggal",
                        JOptionPane.WARNING_MESSAGE);
                txtSampai.requestFocusInWindow();
                return;
            }
        }

        if (dari != null && sampai != null && dari.isAfter(sampai)) {
            JOptionPane.showMessageDialog(this,
                    "'Dari tanggal' tidak boleh lebih besar dari 'Sampai tanggal'.",
                    "Rentang Tanggal Tidak Valid",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Object blokTerpilih = cmbBlok.getSelectedItem();
        String idLokasi = (blokTerpilih instanceof LokasiPenampungan l) ? l.getIdLokasi() : null;

        List<LaporanKapasitas> hasilLaporan;
        List<PenugasanPengangkutan> hasilPenugasan;

        try {
            hasilLaporan = laporanDAO.findHistory(dari, sampai, idLokasi);
            hasilPenugasan = penugasanDAO.findHistory(dari, sampai, idLokasi);
        } catch (SQLException ex) {
            // Fallback ke DataStore jika koneksi database belum tersedia
            hasilLaporan = filterLaporanDataStore(dari, sampai, idLokasi);
            hasilPenugasan = filterPenugasanDataStore(dari, sampai, idLokasi);
        }

        daftarLaporan = hasilLaporan;
        daftarPenugasan = hasilPenugasan;

        isiTabelLaporan();
        isiTabelPenugasan();
        perbaruiCatatan();

        lblRingkasan.setText("Menampilkan " + daftarLaporan.size() + " riwayat laporan dan "
                + daftarPenugasan.size() + " riwayat pengangkutan.");
    }

    private void isiTabelLaporan() {
        DefaultTableModel model = (DefaultTableModel) tblLaporan.getModel();
        model.setRowCount(0);
        for (LaporanKapasitas r : daftarLaporan) {
            String waktu = r.getTanggalLaporan() != null
                    ? r.getTanggalLaporan().format(FORMAT_TAMPIL_WAKTU)
                    : "-";
            model.addRow(new Object[]{
                    waktu,
                    r.getLokasi().getNamaBlok(),
                    r.getKapasitas() + "%",
                    r.getPelapor().getUsername(),
                    r.getStatus().getLabel()
            });
        }
    }

    private void isiTabelPenugasan() {
        DefaultTableModel model = (DefaultTableModel) tblRiwayat.getModel();
        model.setRowCount(0);
        for (PenugasanPengangkutan t : daftarPenugasan) {
            String jadwal = t.getJadwal() != null
                    ? t.getJadwal().format(FORMAT_TAMPIL_WAKTU)
                    : "-";
            String selesai = t.getWaktuSelesai() != null
                    ? t.getWaktuSelesai().format(FORMAT_TAMPIL_WAKTU)
                    : "-";
            model.addRow(new Object[]{
                    jadwal,
                    t.getLokasi().getNamaBlok(),
                    t.getPetugas().getNama(),
                    t.getKendaraan().getNama() + " (" + t.getKendaraan().getPlat() + ")",
                    t.getStatus().getLabel(),
                    selesai
            });
        }
    }

    private void perbaruiCatatan() {
        int row = tblLaporan.getSelectedRow();
        if (row < 0 || row >= daftarLaporan.size()) {
            lblCatatan.setText("Pilih laporan untuk melihat catatan (hanya baca).");
            return;
        }
        String text = daftarLaporan.get(tblLaporan.convertRowIndexToModel(row)).getCatatan();
        lblCatatan.setText("Catatan (hanya baca): "
                + (text == null || text.isBlank() ? "Tidak ada catatan." : text));
    }

    private List<LaporanKapasitas> filterLaporanDataStore(LocalDateTime dari, LocalDateTime sampai, String idLokasi) {
        List<LaporanKapasitas> hasil = new ArrayList<>();
        for (LaporanKapasitas r : DataStore.getInstance().getDaftarLaporan()) {
            if (dari != null && r.getTanggalLaporan().isBefore(dari)) continue;
            if (sampai != null && r.getTanggalLaporan().isAfter(sampai)) continue;
            if (idLokasi != null && !idLokasi.equals(r.getLokasi().getIdLokasi())) continue;
            hasil.add(r);
        }
        hasil.sort((a, b) -> b.getTanggalLaporan().compareTo(a.getTanggalLaporan()));
        return hasil;
    }

    private List<PenugasanPengangkutan> filterPenugasanDataStore(LocalDateTime dari, LocalDateTime sampai, String idLokasi) {
        List<PenugasanPengangkutan> hasil = new ArrayList<>();
        for (PenugasanPengangkutan t : DataStore.getInstance().getDaftarPenugasan()) {
            if (dari != null && t.getJadwal().isBefore(dari)) continue;
            if (sampai != null && t.getJadwal().isAfter(sampai)) continue;
            if (idLokasi != null && !idLokasi.equals(t.getLokasi().getIdLokasi())) continue;
            hasil.add(t);
        }
        hasil.sort((a, b) -> b.getJadwal().compareTo(a.getJadwal()));
        return hasil;
    }
}