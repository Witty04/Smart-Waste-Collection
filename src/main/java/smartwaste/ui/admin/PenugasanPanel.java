package smartwaste.ui.admin;

import java.awt.*;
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
    private final JComboBox<LokasiPenampungan> cmbLokasi = new JComboBox<>(data.getDaftarLokasi().toArray(LokasiPenampungan[]::new));
    private final JComboBox<Petugas> cmbPetugas = new JComboBox<>(data.getPetugasTersedia().toArray(Petugas[]::new));
    private final JComboBox<Kendaraan> cmbKendaraan = new JComboBox<>(data.getKendaraanTersedia().toArray(Kendaraan[]::new));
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
        updatePreview();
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
        LaporanKapasitas report = data.getLaporanTerbaru(location);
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
        if (!petugas.isTersedia() || !kendaraan.isTersedia()
                || punyaTugasAktif(petugas, kendaraan)) {
            JOptionPane.showMessageDialog(this, "Petugas atau kendaraan sudah digunakan pada tugas aktif.",
                    "Sumber daya tidak tersedia", JOptionPane.WARNING_MESSAGE);
            muatTugasAktif();
            return;
        }

        PenugasanPengangkutan tugas = new PenugasanPengangkutan(
                data.idPenugasanBaru(), lokasi, petugas, kendaraan, jadwal);
        data.getDaftarPenugasan().add(tugas);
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
        Object[][] rows = data.getDaftarPenugasan().stream()
                .filter(task -> task.getStatus() != StatusPenugasan.SELESAI)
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
        cmbLokasi.setModel(new DefaultComboBoxModel<>(data.getDaftarLokasi().toArray(LokasiPenampungan[]::new)));
        if (lokasiTerpilih != null) {
            cmbLokasi.setSelectedItem(lokasiTerpilih);
        }
        cmbPetugas.setModel(new DefaultComboBoxModel<>(data.getPetugasTersedia().toArray(Petugas[]::new)));
        cmbKendaraan.setModel(new DefaultComboBoxModel<>(data.getKendaraanTersedia().toArray(Kendaraan[]::new)));
        updatePreview();
    }
}
