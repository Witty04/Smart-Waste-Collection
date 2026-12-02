package smartwaste.ui.admin;

import java.awt.*;
import javax.swing.*;
import smartwaste.model.Petugas;
import smartwaste.service.DataStore;
import static smartwaste.ui.UITheme.*;

final class DataPanel extends JPanel {
    private final JTabbedPane tabData = new JTabbedPane();
    private final DataStore data = DataStore.getInstance();
    private final JTable tblLokasi = table(new String[]{"ID","Nama Blok","Jenis Sampah","Penanggung Jawab","Aksi"},
        data.getDaftarLokasi().stream().map(l -> new Object[]{l.getIdLokasi(),l.getNamaBlok(),l.getJenisSampah(),
            data.getDaftarPengguna().stream().filter(smartwaste.model.PengurusBlok.class::isInstance)
                .map(smartwaste.model.PengurusBlok.class::cast)
                .filter(p -> l.getIdLokasi().equals(p.getIdBlokTanggungJawab()))
                .map(p -> p.getUsername()).findFirst().orElse("—"), "Ubah / Hapus"}).toArray(Object[][]::new));
    private final JTable tblPetugas = table(new String[]{"ID","Nama","Username","Status","Aksi"},
        data.getDaftarPengguna().stream().filter(Petugas.class::isInstance).map(Petugas.class::cast)
            .map(p -> new Object[]{p.getIdPetugas(),p.getNama(),p.getUsername(),p.isTersedia() ? "Tersedia" : "Bertugas","Ubah / Hapus"}).toArray(Object[][]::new));
    private final JTable tblKendaraan = table(new String[]{"ID","Nama","Plat","Kapasitas Angkut","Status","Aksi"},
        data.getDaftarKendaraan().stream().map(k -> new Object[]{k.getIdKendaraan(),k.getNama(),k.getPlat(),
            k.getKapasitasAngkut(),k.isTersedia() ? "Tersedia" : "Dipakai","Ubah / Hapus"}).toArray(Object[][]::new));

    DataPanel() {
        super(new BorderLayout());
        tabData.addTab("Lokasi", tab("Lokasi", tblLokasi, "Nama blok", new JTextField(),
                "Jenis sampah", new JComboBox<>(new String[]{"Campuran", "Organik", "Anorganik"}),
                "Penanggung jawab", new JTextField()));
        tabData.addTab("Petugas", tab("Petugas", tblPetugas, "Nama", new JTextField(),
                "Username", new JTextField(), "Password", new JPasswordField()));
        tabData.addTab("Kendaraan", tab("Kendaraan", tblKendaraan, "Nama", new JTextField(),
                "Plat nomor", new JTextField(), "Kapasitas angkut (m³)", new JTextField()));
        add(tabData);
    }

    private JPanel tab(String name, JTable table, Object... inputs) {
        JButton btnTambah = primaryButton("+ Tambah");
        JButton btnSimpan = primaryButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBatal = new JButton("Batal");
        JTextField search = new JTextField();
        JButton find = new JButton("Cari");
        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.add(search);
        JPanel buttons = new JPanel();
        for (JButton button : new JButton[]{find, btnTambah, btnUbah, btnHapus}) {
            buttons.add(button);
        }
        toolbar.add(buttons, BorderLayout.EAST);
        JPanel listing = panel();
        listing.add(toolbar, BorderLayout.NORTH);
        listing.add(new JScrollPane(table));
        Object[] fields = new Object[inputs.length + 3];
        fields[0] = title("Form " + name);
        System.arraycopy(inputs, 0, fields, 1, inputs.length);
        fields[fields.length - 2] = btnSimpan;
        fields[fields.length - 1] = btnBatal;
        JPanel content = panel();
        content.add(listing);
        JPanel form = fields(fields);
        form.setPreferredSize(new Dimension(230, 0));
        content.add(form, BorderLayout.EAST);
        for (JButton button : new JButton[]{find, btnTambah, btnUbah, btnHapus, btnSimpan}) {
            button.addActionListener(event -> dataAction(button.getText(), name));
        }
        btnBatal.addActionListener(event -> {
            for (Object input : inputs) {
                if (input instanceof JTextField text) text.setText("");
                if (input instanceof JComboBox<?> combo) combo.setSelectedIndex(0);
            }
        });
        return content;
    }

    private void dataAction(String actionName, String subject) {
        // TODO [ANGGOTA 2]: Implementasikan pencarian, edit, validasi, dan CRUD via DAO.
        todo(this, 2, actionName + " " + subject);
    }
}
