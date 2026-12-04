package smartwaste.ui.admin;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import smartwaste.dao.KendaraanDAO;
import smartwaste.dao.LokasiDAO;
import smartwaste.dao.PenggunaDAO;
import smartwaste.dao.PenugasanDAO;
import smartwaste.dao.mysql.MysqlKendaraanDAO;
import smartwaste.dao.mysql.MysqlLokasiDAO;
import smartwaste.dao.mysql.MysqlPenggunaDAO;
import smartwaste.dao.mysql.MysqlPenugasanDAO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import smartwaste.model.*;
import smartwaste.service.DataStore;
import static smartwaste.ui.UITheme.*;

final class PenugasanPanel extends JPanel {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);
    private final DataStore data = DataStore.getInstance();
    private final JComboBox<LokasiPenampungan> cmbLokasi = new JComboBox<>();
    private final JComboBox<Petugas> cmbPetugas = new JComboBox<>();
    private final JComboBox<Kendaraan> cmbKendaraan = new JComboBox<>();
    private final PenugasanDAO penugasanDAO = new MysqlPenugasanDAO();
    private final PenggunaDAO penggunaDAO = new MysqlPenggunaDAO();
    private final KendaraanDAO kendaraanDAO = new MysqlKendaraanDAO();
    private final LokasiDAO lokasiDAO = new MysqlLokasiDAO();
    private final JTextField txtTanggal = new JTextField();
    private final JTextField txtJam = new JTextField();
    private final JButton btnSimpan = primaryButton("Simpan Penugasan");
    private final JButton btnBatal = new JButton("Batal");
    private final JLabel recommendation = new JLabel();
    private final JTable activeTable;

    PenugasanPanel() {
        super(new GridLayout(1, 2, 14, 0));
        add(fields(title("Form Penugasan"), "Lokasi", cmbLokasi, "Petugas", cmbPetugas,
                "Kendaraan", cmbKendaraan, "Tanggal (dd-MM-yyyy)", txtTanggal, "Jam (HH:mm)", txtJam,
                btnSimpan, btnBatal));
        activeTable = table(new String[]{"Lokasi","Petugas","Status"}, new Object[0][]);
        JPanel right = panel();
        right.add(fields(title("Rekomendasi Sistem"), recommendation, title("Alur Status Tugas"), ALUR,
                title("Tugas Aktif")), BorderLayout.NORTH);
        right.add(new JScrollPane(activeTable));
        add(right);
        cmbLokasi.addActionListener(event -> updatePreview());
        muatTugasAktif();
        muatPilihanSumberDaya();
        btnSimpan.addActionListener(event -> simpan());
        btnBatal.addActionListener(event -> {
            if (cmbLokasi.getItemCount() > 0) cmbLokasi.setSelectedIndex(0);
            if (cmbPetugas.getItemCount() > 0) cmbPetugas.setSelectedIndex(0);
            if (cmbKendaraan.getItemCount() > 0) cmbKendaraan.setSelectedIndex(0);
            txtTanggal.setText("");
            txtJam.setText("");
        });
    }

    void muatData() {
        muatTugasAktif();
        muatPilihanSumberDaya();
    }

    private void updatePreview() {
        LokasiPenampungan location = (LokasiPenampungan) cmbLokasi.getSelectedItem();
        if (location == null) {
            recommendation.setText("Pilih lokasi");
            return;
        }
        LaporanKapasitas report = data.getLaporanTerbaru(data.cariLokasi(location.getIdLokasi()));
        recommendation.setText(report == null ? "Belum ada laporan" : location + " · " + report.getKapasitas()
                + "% · " + new PrioritasPengangkutan().hitungPrioritas(report.getKapasitas()).getLabel());
    }

    void pilihLokasi(LokasiPenampungan lokasi) {
        if (lokasi == null) {
            return;
        }
        for (int i = 0; i < cmbLokasi.getItemCount(); i++) {
            LokasiPenampungan item = cmbLokasi.getItemAt(i);
            if (item != null && item.getIdLokasi().equals(lokasi.getIdLokasi())) {
                cmbLokasi.setSelectedIndex(i);
                updatePreview();
                return;
            }
        }
        cmbLokasi.addItem(lokasi);
        cmbLokasi.setSelectedItem(lokasi);
        updatePreview();
    }

    private void simpan() {
        LokasiPenampungan lokasi = (LokasiPenampungan) cmbLokasi.getSelectedItem();
        Petugas petugas = (Petugas) cmbPetugas.getSelectedItem();
        Kendaraan kendaraan = (Kendaraan) cmbKendaraan.getSelectedItem();
        if (lokasi == null || petugas == null || kendaraan == null) {
            JOptionPane.showMessageDialog(this, "Pilih lokasi, petugas, dan kendaraan yang tersedia.",
                    "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDateTime jadwal;
        try {
            LocalDate tanggal = LocalDate.parse(txtTanggal.getText().trim(), DATE_FORMAT);
            LocalTime jam = LocalTime.parse(txtJam.getText().trim(), TIME_FORMAT);
            jadwal = LocalDateTime.of(tanggal, jam);
        } catch (DateTimeParseException error) {
            JOptionPane.showMessageDialog(this, "Tanggal harus dd-MM-yyyy dan jam harus HH:mm.",
                    "Jadwal tidak valid", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!jadwal.isAfter(LocalDateTime.now())) {
            JOptionPane.showMessageDialog(this, "Jadwal harus berada di masa depan.",
                    "Jadwal tidak valid", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!petugas.isTersedia() || !kendaraan.isTersedia()) {
            JOptionPane.showMessageDialog(this, "Petugas atau kendaraan sudah digunakan pada tugas aktif.",
                    "Sumber daya tidak tersedia", JOptionPane.WARNING_MESSAGE);
            muatTugasAktif();
            return;
        }

        PenugasanPengangkutan tugas = new PenugasanPengangkutan(
        null, lokasi, petugas, kendaraan, jadwal);
        try {
            penugasanDAO.insert(tugas);
        } catch (SQLException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(),
                    "Gagal menyimpan penugasan", JOptionPane.ERROR_MESSAGE);
            return;
        }
        muatTugasAktif();
        muatPilihanSumberDaya();
        JOptionPane.showMessageDialog(this, "Penugasan berhasil disimpan.");
    }

    private boolean punyaTugasAktif(Petugas petugas, Kendaraan kendaraan) {
        return data.getDaftarPenugasan().stream()
                .filter(tugas -> tugas.getStatus() != StatusPenugasan.SELESAI)
                .anyMatch(tugas -> tugas.getPetugas().getId().equals(petugas.getId())
                        || tugas.getKendaraan().getIdKendaraan().equals(kendaraan.getIdKendaraan()));
    }

    private void muatTugasAktif() {
        List<PenugasanPengangkutan> aktif;
        try {
            aktif = penugasanDAO.findActive();
        } catch (SQLException error) {
            aktif = new ArrayList<>();
        }
        Object[][] rows = aktif.stream()
                .map(task -> new Object[]{task.getLokasi(), task.getPetugas(), task.getStatus().getLabel()})
                .toArray(Object[][]::new);
        activeTable.setModel(new DefaultTableModel(rows, new String[]{"Lokasi", "Petugas", "Status"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
    }

    private void muatPilihanSumberDaya() {
        LokasiPenampungan lokasiTerpilih = (LokasiPenampungan) cmbLokasi.getSelectedItem();
        try {
            cmbLokasi.setModel(new DefaultComboBoxModel<>(lokasiDAO.findAll().toArray(LokasiPenampungan[]::new)));
            cmbPetugas.setModel(new DefaultComboBoxModel<>(penggunaDAO.findAllPetugas().stream()
                    .filter(Petugas::isTersedia).toArray(Petugas[]::new)));
            cmbKendaraan.setModel(new DefaultComboBoxModel<>(kendaraanDAO.findAll().stream()
                    .filter(Kendaraan::isTersedia).toArray(Kendaraan[]::new)));
        } catch (SQLException error) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + error.getMessage(),
                    "Error database", JOptionPane.ERROR_MESSAGE);
        }
        if (lokasiTerpilih != null) pilihLokasi(lokasiTerpilih);
        updatePreview();
    }
}
