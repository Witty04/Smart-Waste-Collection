package smartwaste.ui.admin;

import java.awt.*;
import javax.swing.*;
import smartwaste.model.*;
import smartwaste.service.DataStore;
import static smartwaste.ui.UITheme.*;

final class PenugasanPanel extends JPanel {
    private final DataStore data = DataStore.getInstance();
    private final JComboBox<LokasiPenampungan> cmbLokasi = new JComboBox<>(data.getDaftarLokasi().toArray(LokasiPenampungan[]::new));
    private final JComboBox<Petugas> cmbPetugas = new JComboBox<>(data.getPetugasTersedia().toArray(Petugas[]::new));
    private final JComboBox<Kendaraan> cmbKendaraan = new JComboBox<>(data.getKendaraanTersedia().toArray(Kendaraan[]::new));
    private final JTextField txtTanggal = new JTextField();
    private final JTextField txtJam = new JTextField();
    private final JButton btnSimpan = primaryButton("Simpan Penugasan");
    private final JButton btnBatal = new JButton("Batal");
    private final JLabel recommendation = new JLabel();

    PenugasanPanel() {
        super(new GridLayout(1, 2, 14, 0));
        add(fields(title("Form Penugasan"), "Lokasi", cmbLokasi, "Petugas", cmbPetugas,
                "Kendaraan", cmbKendaraan, "Tanggal (dd-MM-yyyy)", txtTanggal, "Jam (HH:mm)", txtJam,
                btnSimpan, btnBatal));
        JTable active = table(new String[]{"Lokasi","Petugas","Status"}, data.getDaftarPenugasan().stream()
                .filter(task -> task.getStatus() != StatusPenugasan.SELESAI)
                .map(task -> new Object[]{task.getLokasi(),task.getPetugas(),task.getStatus().getLabel()})
                .toArray(Object[][]::new));
        JPanel right = panel();
        right.add(fields(title("Rekomendasi Sistem"), recommendation, title("Alur Status Tugas"), ALUR,
                title("Tugas Aktif")), BorderLayout.NORTH);
        right.add(new JScrollPane(active));
        add(right);
        cmbLokasi.addActionListener(event -> updatePreview());
        updatePreview();
        btnSimpan.addActionListener(event -> simpan());
        btnBatal.addActionListener(event -> {
            cmbLokasi.setSelectedIndex(0);
            cmbPetugas.setSelectedIndex(0);
            cmbKendaraan.setSelectedIndex(0);
            txtTanggal.setText("");
            txtJam.setText("");
        });
    }

    private void updatePreview() {
        LokasiPenampungan location = (LokasiPenampungan) cmbLokasi.getSelectedItem();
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
        // TODO [ANGGOTA 3]: Validasi jadwal dan ketersediaan, lalu simpan dalam transaksi.
        todo(this, 3, "Simpan penugasan dan sinkronkan ketersediaan.");
    }
}
