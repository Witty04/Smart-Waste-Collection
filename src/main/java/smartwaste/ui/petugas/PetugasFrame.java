package smartwaste.ui.petugas;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import smartwaste.model.*;
import smartwaste.service.DataStore;
import static smartwaste.ui.UITheme.*;
import java.sql.SQLException;
import smartwaste.dao.PenugasanDAO;
import smartwaste.dao.mysql.MysqlPenugasanDAO;

public final class PetugasFrame extends JFrame {
    private final Petugas user;
    private final PenugasanDAO penugasanDAO = new MysqlPenugasanDAO();
    private final JTable tblTugas;
    private final JLabel lblDetail = new JLabel("Pilih tugas untuk melihat detail.");
    private final JButton btnUbahStatus = primaryButton("Ubah Status");
    private List<PenugasanPengangkutan> tasks = new ArrayList<>();

    public PetugasFrame(Petugas user) {
        super("Dashboard Petugas");
        this.user = user;
        tblTugas = table(new String[]{"Lokasi","Jadwal","Kendaraan","Status"}, new Object[0][]);
        btnUbahStatus.setEnabled(false);
        tblTugas.getSelectionModel().addListSelectionListener(event -> {
            int row = tblTugas.getSelectedRow();
            if (row < 0) {
                lblDetail.setText("Pilih tugas untuk melihat detail.");
                btnUbahStatus.setEnabled(false);
                return;
            }
            PenugasanPengangkutan task = tasks.get(tblTugas.convertRowIndexToModel(row));
            DataStore ds = DataStore.getInstance();
            LaporanKapasitas report = ds.getLaporanTerbaru(ds.cariLokasi(task.getLokasi().getIdLokasi()));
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
        muatTugas();
        btnUbahStatus.addActionListener(event -> ubahStatus());
    }

    private void ubahStatus() {
        int selectedRow = tblTugas.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= tasks.size()) {
            JOptionPane.showMessageDialog(this, "Pilih tugas yang akan diperbarui.",
                    "Tugas belum dipilih", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PenugasanPengangkutan task = tasks.get(tblTugas.convertRowIndexToModel(selectedRow));
        if (!user.getId().equals(task.getPetugas().getId())) {
            JOptionPane.showMessageDialog(this, "Tugas ini bukan milik Anda.",
                    "Akses ditolak", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (task.getStatus() == StatusPenugasan.SELESAI) {
            JOptionPane.showMessageDialog(this, "Tugas ini sudah selesai.",
                    "Status tidak valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            penugasanDAO.updateStatus(task.getIdPenugasan(), user.getId(), task.getStatus().berikutnya());
            muatTugas();
       } catch (SQLException | IllegalStateException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(),
                    "Status tidak dapat diperbarui", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatTugas() {
        try {
            tasks = new ArrayList<>(penugasanDAO.findByPetugas(user.getId()));
        } catch (SQLException error) {
            tasks = new ArrayList<>();
            JOptionPane.showMessageDialog(this, "Gagal memuat tugas: " + error.getMessage(),
                    "Error database", JOptionPane.ERROR_MESSAGE);
        }
        Object[][] rows = tasks.stream()
                .map(task -> new Object[]{task.getLokasi(), task.getJadwal(), task.getKendaraan(),
                    task.getStatus().getLabel()})
                .toArray(Object[][]::new);
        tblTugas.setModel(new DefaultTableModel(rows, new String[]{"Lokasi","Jadwal","Kendaraan","Status"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblTugas.clearSelection();
        lblDetail.setText("Pilih tugas untuk melihat detail.");
        btnUbahStatus.setEnabled(false);
        btnUbahStatus.setText("Ubah Status");
    }
}
