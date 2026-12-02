package smartwaste.ui.admin;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import smartwaste.model.LaporanKapasitas;
import smartwaste.model.PenugasanPengangkutan;
import smartwaste.service.DataStore;
import static smartwaste.ui.UITheme.*;

final class RiwayatPanel extends JPanel {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);
    private final JTabbedPane tabRiwayat = new JTabbedPane();
    private final JTextField txtDari = new JTextField(10);
    private final JTextField txtSampai = new JTextField(10);
    private final JComboBox<String> cmbBlok = new JComboBox<>(new String[]{"Semua","Blok A","Blok B","Blok C","Blok D"});
    private final JButton btnTampilkan = primaryButton("Tampilkan");
    private final JTable tblLaporan;
    private final JTable tblRiwayat;
    private final DataStore data = DataStore.getInstance();
    private List<LaporanKapasitas> filteredReports = new ArrayList<>();

    RiwayatPanel() {
        super(new BorderLayout(8, 8));
        tblLaporan = table(new String[]{"Waktu","Blok","Kapasitas","Pelapor","Status"}, new Object[0][]);
        tblRiwayat = table(new String[]{"Tanggal","Blok","Petugas","Kendaraan","Status Akhir","Selesai"},
                new Object[0][]);
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Dari (dd-MM-yyyy)"));
        filters.add(txtDari);
        filters.add(new JLabel("Sampai (dd-MM-yyyy)"));
        filters.add(txtSampai);
        filters.add(cmbBlok);
        filters.add(btnTampilkan);

        JPanel reportTab = panel();
        JLabel note = new JLabel("Pilih laporan untuk melihat catatan.");
        tblLaporan.getSelectionModel().addListSelectionListener(event -> {
            int row = tblLaporan.getSelectedRow();
            if (row < 0) return;
            String text = filteredReports.get(tblLaporan.convertRowIndexToModel(row)).getCatatan();
            note.setText(text == null ? "Tidak ada catatan." : text);
        });
        reportTab.add(new JScrollPane(tblLaporan));
        reportTab.add(note, BorderLayout.SOUTH);
        tabRiwayat.addTab("Riwayat Laporan", reportTab);
        tabRiwayat.addTab("Riwayat Pengangkutan", new JScrollPane(tblRiwayat));
        add(filters, BorderLayout.NORTH);
        add(tabRiwayat);
        btnTampilkan.addActionListener(event -> filter());
        filter();
    }

    private void filter() {
        LocalDate from;
        LocalDate until;
        try {
            from = txtDari.getText().isBlank() ? null : LocalDate.parse(txtDari.getText().trim(), DATE_FORMAT);
            until = txtSampai.getText().isBlank() ? null : LocalDate.parse(txtSampai.getText().trim(), DATE_FORMAT);
        } catch (DateTimeParseException error) {
            JOptionPane.showMessageDialog(this, "Tanggal harus menggunakan format dd-MM-yyyy.",
                    "Filter tidak valid", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (from != null && until != null && from.isAfter(until)) {
            JOptionPane.showMessageDialog(this, "Tanggal awal tidak boleh melewati tanggal akhir.",
                    "Filter tidak valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String blok = (String) cmbBlok.getSelectedItem();
        filteredReports = data.getDaftarLaporan().stream()
                .filter(report -> matches(report.getTanggalLaporan().toLocalDate(), from, until))
                .filter(report -> matchesBlock(report.getLokasi().getNamaBlok(), blok))
                .toList();
        List<PenugasanPengangkutan> filteredAssignments = data.getDaftarPenugasan().stream()
                .filter(task -> matches(task.getJadwal().toLocalDate(), from, until))
                .filter(task -> matchesBlock(task.getLokasi().getNamaBlok(), blok))
                .toList();

        Object[][] reportRows = filteredReports.stream()
                .map(report -> new Object[]{report.getTanggalLaporan(), report.getLokasi(),
                    report.getKapasitas() + "%", report.getPelapor().getUsername(), report.getStatus().getLabel()})
                .toArray(Object[][]::new);
        tblLaporan.setModel(readOnlyModel(reportRows,
                new String[]{"Waktu","Blok","Kapasitas","Pelapor","Status"}));
        Object[][] assignmentRows = filteredAssignments.stream()
                .map(task -> new Object[]{task.getJadwal(), task.getLokasi(), task.getPetugas(),
                    task.getKendaraan(), task.getStatus().getLabel(), task.getWaktuSelesai()})
                .toArray(Object[][]::new);
        tblRiwayat.setModel(readOnlyModel(assignmentRows,
                new String[]{"Tanggal","Blok","Petugas","Kendaraan","Status Akhir","Selesai"}));
    }

    private boolean matches(LocalDate date, LocalDate from, LocalDate until) {
        return (from == null || !date.isBefore(from)) && (until == null || !date.isAfter(until));
    }

    private boolean matchesBlock(String namaBlok, String blok) {
        return blok == null || "Semua".equals(blok) || blok.equals(namaBlok);
    }

    private DefaultTableModel readOnlyModel(Object[][] rows, String[] columns) {
        return new DefaultTableModel(rows, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
