package smartwaste.ui.pengurus;

import java.awt.*;
import javax.swing.*;
import smartwaste.model.*;
import smartwaste.service.DataStore;
import static smartwaste.ui.UITheme.*;

public final class PengurusFrame extends JFrame {
    private final JComboBox<LokasiPenampungan> cmbLokasi = new JComboBox<>();
    private final JTextField txtKapasitas = new JTextField();
    private final JLabel lblValidasi = new JLabel(" ");
    private final JTextArea txtCatatan = new JTextArea(4, 25);
    private final JButton btnKirim = primaryButton("Kirim Laporan");
    private final JButton btnReset = new JButton("Reset");
    private final JTable tblRiwayat;

    public PengurusFrame(PengurusBlok user) {
        super("Dashboard Pengurus Blok");
        DataStore data = DataStore.getInstance();
        LokasiPenampungan location = data.cariLokasi(user.getIdBlokTanggungJawab());
        if (location != null) cmbLokasi.addItem(location);
        lblValidasi.setForeground(new Color(170, 35, 45));
        txtCatatan.setLineWrap(true);
        txtCatatan.setWrapStyleWord(true);
        JPanel form = fields(title("Form Laporan"), "Lokasi penampungan", cmbLokasi, "Kapasitas terisi (0–100%)",
                txtKapasitas, lblValidasi, "Jenis sampah", location == null ? "—" : location.getJenisSampah(),
                "Catatan (opsional)", new JScrollPane(txtCatatan), btnKirim, btnReset);
        tblRiwayat = table(new String[]{"Waktu","Lokasi","Kapasitas","Status"}, data.getDaftarLaporan().stream()
                .filter(r -> r.getPelapor().getId().equals(user.getId()))
                .map(r -> new Object[]{r.getTanggalLaporan(),r.getLokasi(),r.getKapasitas() + "%",
                    r.getStatus().getLabel()}).toArray(Object[][]::new));
        JPanel history = panel();
        history.add(title("Riwayat Laporan Saya"), BorderLayout.NORTH);
        history.add(new JScrollPane(tblRiwayat));
        JPanel sections = new JPanel(new GridLayout(1, 2, 12, 0));
        sections.add(form);
        sections.add(history);
        JPanel header = panel();
        header.add(title(user.getNama()));
        header.add(exit(this), BorderLayout.EAST);
        JPanel root = panel();
        root.add(header, BorderLayout.NORTH);
        root.add(sections);
        frame(this, root, 1000, 590);
        btnKirim.addActionListener(event -> kirim());
        btnReset.addActionListener(event -> {
            txtKapasitas.setText("");
            txtCatatan.setText("");
            lblValidasi.setText(" ");
        });
    }

    private void kirim() {
        // TODO [ANGGOTA 1]: Validasi kapasitas dan hak akses, simpan, lalu muat ulang riwayat.
        todo(this, 1, "Validasi dan kirim laporan kapasitas.");
    }
}
