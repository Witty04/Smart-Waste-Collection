package smartwaste.ui.pengurus;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import smartwaste.config.DatabaseConnection;
import smartwaste.dao.mysql.MysqlLaporanDAO;
import smartwaste.model.*;
import static smartwaste.ui.UITheme.*;

public final class PengurusFrame extends JFrame {
    private static final Color WARNA_ERROR = new Color(170, 35, 45);
    private static final Color WARNA_SUKSES = new Color(19, 110, 89);
    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("dd MMM, HH:mm", Locale.forLanguageTag("id-ID"));

    private final PengurusBlok user;
    private final MysqlLaporanDAO laporanDAO = new MysqlLaporanDAO();

    private final JComboBox<LokasiPenampungan> cmbLokasi = new JComboBox<>();
    private final JTextField txtKapasitas = new JTextField();
    private final JLabel lblValidasi = new JLabel(" ");
    private final JTextField txtJenisSampah = new JTextField();
    private final JTextArea txtCatatan = new JTextArea(4, 25);
    private final JButton btnKirim = primaryButton("Kirim");
    private final JButton btnReset = new JButton("Reset");
    private final JTable tblRiwayat;

    public PengurusFrame(PengurusBlok user) {
        super("Dashboard Pengurus Blok - Kirim Laporan Kapasitas");
        this.user = user;

        lblValidasi.setForeground(WARNA_ERROR);

        txtJenisSampah.setEditable(false);
        txtJenisSampah.setBackground(new Color(245, 248, 247));

        txtCatatan.setLineWrap(true);
        txtCatatan.setWrapStyleWord(true);
        JScrollPane scrollCatatan = new JScrollPane(txtCatatan);
        scrollCatatan.setPreferredSize(new Dimension(0, 90));

        JPanel tombolBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombolBar.setBackground(Color.WHITE);
        tombolBar.add(btnKirim);
        tombolBar.add(btnReset);

        JPanel form = fields(
                title("Form Laporan"),
                "Lokasi penampungan", cmbLokasi,
                "Kapasitas terisi (0-100)%", txtKapasitas,
                lblValidasi,
                "Jenis sampah", txtJenisSampah,
                "Catatan (opsional)", scrollCatatan,
                tombolBar);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 226, 222)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        tblRiwayat = table(new String[]{"Waktu", "Lokasi", "Kapasitas", "Status"}, new Object[0][0]);

        JPanel history = new JPanel(new BorderLayout(0, 12));
        history.setBackground(Color.WHITE);
        history.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 226, 222)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        history.add(title("Riwayat Laporan Saya"), BorderLayout.NORTH);
        history.add(new JScrollPane(tblRiwayat), BorderLayout.CENTER);

        JPanel sections = new JPanel(new GridLayout(1, 2, 14, 0));
        sections.setOpaque(false);
        sections.add(form);
        sections.add(history);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title("Dashboard Pengurus Blok — " + user.getNama()), BorderLayout.WEST);
        header.add(exit(this), BorderLayout.EAST);

        JPanel root = panel();
        root.add(header, BorderLayout.NORTH);
        root.add(sections, BorderLayout.CENTER);

        frame(this, root, 1020, 600);

        cmbLokasi.addActionListener(event -> perbaruiJenisSampah());
        btnKirim.addActionListener(event -> kirim());
        btnReset.addActionListener(event -> resetForm());

        muatLokasiTanggungJawab();
        muatRiwayat();
    }

    private void muatLokasiTanggungJawab() {
        cmbLokasi.removeAllItems();
        String idBlok = user.getIdBlokTanggungJawab();
        if (idBlok == null || idBlok.isBlank()) {
            txtJenisSampah.setText("—");
            btnKirim.setEnabled(false);
            tampilkanError("Akun Anda belum memiliki blok tanggung jawab.");
            return;
        }

        String sql = "SELECT id_lokasi, nama_blok, jenis_sampah "
                + "FROM lokasi_penampungan WHERE id_lokasi = ?";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idBlok);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LokasiPenampungan lokasi = new LokasiPenampungan(
                            rs.getString("id_lokasi"),
                            rs.getString("nama_blok"),
                            rs.getString("jenis_sampah"));
                    cmbLokasi.addItem(lokasi);
                    perbaruiJenisSampah();
                } else {
                    txtJenisSampah.setText("—");
                    btnKirim.setEnabled(false);
                    tampilkanError("Lokasi blok tanggung jawab (" + idBlok + ") tidak ditemukan di database.");
                }
            }
        } catch (SQLException error) {
            txtJenisSampah.setText("—");
            btnKirim.setEnabled(false);
            tampilkanError("Gagal memuat lokasi: " + error.getMessage());
        }
    }

    private void perbaruiJenisSampah() {
        LokasiPenampungan lokasi = (LokasiPenampungan) cmbLokasi.getSelectedItem();
        txtJenisSampah.setText(lokasi == null ? "—" : lokasi.getJenisSampah());
    }

    private void muatRiwayat() {
        DefaultTableModel model = (DefaultTableModel) tblRiwayat.getModel();
        model.setRowCount(0);

        try {
            List<LaporanKapasitas> daftar = laporanDAO.findByPelapor(user.getId());
            for (LaporanKapasitas r : daftar) {
                String waktu = r.getTanggalLaporan() != null
                        ? r.getTanggalLaporan().format(FORMAT_WAKTU)
                        : "-";
                model.addRow(new Object[]{
                        waktu,
                        r.getLokasi().getNamaBlok(),
                        r.getKapasitas() + "%",
                        r.getStatus().getLabel()
                });
            }
        } catch (SQLException error) {
            tampilkanError("Gagal memuat riwayat laporan: " + error.getMessage());
        }
    }

    private void kirim() {
        LokasiPenampungan lokasi = (LokasiPenampungan) cmbLokasi.getSelectedItem();
        if (lokasi == null || !lokasi.getIdLokasi().equals(user.getIdBlokTanggungJawab())) {
            tampilkanError("Anda hanya dapat mengirim laporan untuk blok tanggung jawab Anda.");
            return;
        }

        String teksKapasitas = txtKapasitas.getText().trim();
        if (teksKapasitas.isEmpty()) {
            tampilkanError("Kapasitas terisi wajib diisi (0-100).");
            txtKapasitas.requestFocusInWindow();
            return;
        }

        int kapasitas;
        try {
            kapasitas = Integer.parseInt(teksKapasitas);
        } catch (NumberFormatException error) {
            tampilkanError("Kapasitas harus berupa angka bulat antara 0 sampai 100.");
            txtKapasitas.requestFocusInWindow();
            return;
        }

        if (kapasitas < 0 || kapasitas > 100) {
            tampilkanError("Kapasitas harus berada di rentang 0 sampai 100.");
            txtKapasitas.requestFocusInWindow();
            return;
        }

        String catatan = txtCatatan.getText().trim();

        try {
            String idBaru = laporanDAO.generateNextId();
            LaporanKapasitas laporan = new LaporanKapasitas(
                    idBaru,
                    lokasi,
                    user,
                    kapasitas,
                    LocalDateTime.now(),
                    catatan.isEmpty() ? null : catatan);

            laporanDAO.insert(laporan);
            txtKapasitas.setText("");
            txtCatatan.setText("");
            tampilkanSukses("Laporan " + idBaru + " berhasil dikirim.");
            muatRiwayat();
        } catch (IllegalArgumentException error) {
            tampilkanError(error.getMessage());
        } catch (SQLException error) {
            tampilkanError("Gagal menyimpan laporan ke database.");
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan laporan:\n" + error.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        txtKapasitas.setText("");
        txtCatatan.setText("");
        lblValidasi.setText(" ");
        txtKapasitas.requestFocusInWindow();
    }

    private void tampilkanError(String pesan) {
        lblValidasi.setForeground(WARNA_ERROR);
        lblValidasi.setText(pesan);
    }

    private void tampilkanSukses(String pesan) {
        lblValidasi.setForeground(WARNA_SUKSES);
        lblValidasi.setText(pesan);
    }
}