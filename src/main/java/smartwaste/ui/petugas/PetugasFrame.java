package smartwaste.ui.petugas;

import java.awt.*;
import javax.swing.*;
import smartwaste.model.*;
import smartwaste.service.DataStore;
import static smartwaste.ui.UITheme.*;

public final class PetugasFrame extends JFrame {
    private final JTable tblTugas;
    private final JLabel lblDetail = new JLabel("Pilih tugas untuk melihat detail.");
    private final JButton btnUbahStatus = primaryButton("Ubah Status");

    public PetugasFrame(Petugas user) {
        super("Dashboard Petugas");
        var tasks = user.lihatTugas();
        tblTugas = table(new String[]{"Lokasi","Jadwal","Kendaraan","Status"}, tasks.stream()
                .map(t -> new Object[]{t.getLokasi(),t.getJadwal(),t.getKendaraan(),t.getStatus().getLabel()})
                .toArray(Object[][]::new));
        btnUbahStatus.setEnabled(false);
        tblTugas.getSelectionModel().addListSelectionListener(event -> {
            int row = tblTugas.getSelectedRow();
            if (row < 0) {
                lblDetail.setText("Pilih tugas untuk melihat detail.");
                btnUbahStatus.setEnabled(false);
                return;
            }
            PenugasanPengangkutan task = tasks.get(tblTugas.convertRowIndexToModel(row));
            LaporanKapasitas report = DataStore.getInstance().getLaporanTerbaru(task.getLokasi());
            lblDetail.setText(task.getLokasi() + " | Kapasitas: " + (report == null ? "—" : report.getKapasitas() + "%")
                    + " | Kendaraan: " + task.getKendaraan());
            boolean active = task.getStatus() != StatusPenugasan.SELESAI;
            btnUbahStatus.setEnabled(active);
            btnUbahStatus.setText(active ? "Ubah ke: " + task.getStatus().berikutnya().getLabel() : "Tugas selesai");
        });
        JPanel header = panel();
        header.add(title("Daftar Tugas · " + user.getNama()));
        header.add(exit(this), BorderLayout.EAST);
        JPanel root = panel();
        root.add(header, BorderLayout.NORTH);
        root.add(new JScrollPane(tblTugas));
        root.add(fields(title("Detail Tugas"), lblDetail, ALUR, btnUbahStatus), BorderLayout.SOUTH);
        frame(this, root, 900, 570);
        btnUbahStatus.addActionListener(event -> ubahStatus());
    }

    private void ubahStatus() {
        // TODO [ANGGOTA 3]: Validasi pemilik tugas dan transisi, simpan, lalu muat ulang daftar.
        todo(this, 3, "Simpan perubahan status tugas.");
    }
}
