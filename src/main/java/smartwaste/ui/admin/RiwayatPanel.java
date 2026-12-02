package smartwaste.ui.admin;

import java.awt.*;
import javax.swing.*;
import smartwaste.service.DataStore;
import static smartwaste.ui.UITheme.*;

final class RiwayatPanel extends JPanel {
    private final JTabbedPane tabRiwayat = new JTabbedPane();
    private final JTextField txtDari = new JTextField(10);
    private final JTextField txtSampai = new JTextField(10);
    private final JComboBox<String> cmbBlok = new JComboBox<>(new String[]{"Semua","Blok A","Blok B","Blok C","Blok D"});
    private final JButton btnTampilkan = primaryButton("Tampilkan");
    private final JTable tblLaporan;
    private final JTable tblRiwayat;

    RiwayatPanel() {
        super(new BorderLayout(8, 8));
        var data = DataStore.getInstance();
        var reports = data.getDaftarLaporan();
        tblLaporan = table(new String[]{"Waktu","Blok","Kapasitas","Pelapor","Status"}, reports.stream()
                .map(r -> new Object[]{r.getTanggalLaporan(),r.getLokasi(),r.getKapasitas() + "%",
                    r.getPelapor().getUsername(),r.getStatus().getLabel()}).toArray(Object[][]::new));
        tblRiwayat = table(new String[]{"Tanggal","Blok","Petugas","Kendaraan","Status Akhir","Selesai"},
                data.getDaftarPenugasan().stream().map(t -> new Object[]{t.getJadwal(),t.getLokasi(),
                    t.getPetugas(),t.getKendaraan(),t.getStatus().getLabel(),t.getWaktuSelesai()}).toArray(Object[][]::new));
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Dari tanggal"));
        filters.add(txtDari);
        filters.add(new JLabel("Sampai tanggal"));
        filters.add(txtSampai);
        filters.add(cmbBlok);
        filters.add(btnTampilkan);

        JPanel reportTab = panel();
        JLabel note = new JLabel("Pilih laporan untuk melihat catatan.");
        tblLaporan.getSelectionModel().addListSelectionListener(event -> {
            int row = tblLaporan.getSelectedRow();
            if (row < 0) return;
            String text = reports.get(tblLaporan.convertRowIndexToModel(row)).getCatatan();
            note.setText(text == null ? "Tidak ada catatan." : text);
        });
        reportTab.add(new JScrollPane(tblLaporan));
        reportTab.add(note, BorderLayout.SOUTH);
        tabRiwayat.addTab("Riwayat Laporan", reportTab);
        tabRiwayat.addTab("Riwayat Pengangkutan", new JScrollPane(tblRiwayat));
        add(filters, BorderLayout.NORTH);
        add(tabRiwayat);
        btnTampilkan.addActionListener(event -> filter());
    }

    private void filter() {
        // TODO [ANGGOTA 3]: Terapkan filter tanggal dan blok untuk kedua tab.
        todo(this, 3, "Filter riwayat berdasarkan tanggal dan blok.");
    }
}
