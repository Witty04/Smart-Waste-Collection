package smartwaste.ui.admin;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import smartwaste.dao.KendaraanDAO;
import smartwaste.dao.PenggunaDAO;
import smartwaste.dao.mysql.MysqlKendaraanDAO;
import smartwaste.dao.mysql.MysqlLokasiDAO;
import smartwaste.dao.mysql.MysqlPenggunaDAO;
import smartwaste.model.Kendaraan;
import smartwaste.model.LokasiPenampungan;
import smartwaste.model.PengurusBlok;
import smartwaste.model.Petugas;
import smartwaste.service.DataStore;
import static smartwaste.ui.UITheme.*;

final class DataPanel extends JPanel {
    private final JTabbedPane tabData = new JTabbedPane();

    private final MysqlLokasiDAO lokasiDAO = new MysqlLokasiDAO();
    private final PenggunaDAO penggunaDAO = new MysqlPenggunaDAO();
    private final KendaraanDAO kendaraanDAO = new MysqlKendaraanDAO();

    private final JTable tblLokasi = buatTabelData(new String[]{"ID", "Nama Blok", "Jenis Sampah", "Penanggung Jawab", "Aksi"}, 4);
    private final JTable tblPetugas = buatTabelData(new String[]{"ID", "Nama", "Username", "Status", "Aksi"}, 4);
    private final JTable tblKendaraan = buatTabelData(new String[]{"ID", "Nama", "Plat", "Kapasitas Angkut", "Status", "Aksi"}, 5);

    private final JTextField txtCariLokasi = buatSearchField("Cari lokasi...");
    private final JTextField txtCariPetugas = buatSearchField("Cari...");
    private final JTextField txtCariKendaraan = buatSearchField("Cari...");

    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"Campuran", "Organik", "Anorganik"});
    private final JTextField txtPenanggungJawab = new JTextField();

    private final JTextField txtNamaPetugas = new JTextField();
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();

    private final JTextField txtNamaKendaraan = new JTextField();
    private final JTextField txtPlat = new JTextField();
    private final JTextField txtKapasitas = new JTextField();

    private List<LokasiPenampungan> daftarLokasi = new ArrayList<>();
    private Map<String, String> mapPenanggungJawab = new HashMap<>();
    private List<Petugas> daftarPetugas = new ArrayList<>();
    private List<Kendaraan> daftarKendaraan = new ArrayList<>();

    private String editIdLokasi = null;
    private Petugas editPetugas = null;
    private Kendaraan editKendaraan = null;

    DataPanel() {
        super(new BorderLayout());
        txtPassword.setToolTipText("Wajib diisi saat tambah baru. Kosongkan saat ubah jika tidak mengganti password.");

        pasangAksiTabel(tblLokasi, 4, "Lokasi");
        pasangAksiTabel(tblPetugas, 4, "Petugas");
        pasangAksiTabel(tblKendaraan, 5, "Kendaraan");

        tabData.addTab("Lokasi", tab("Lokasi", tblLokasi, txtCariLokasi,
                "Nama blok", txtNama,
                "Jenis sampah", cmbJenis,
                "Penanggung jawab", txtPenanggungJawab));
        tabData.addTab("Petugas", tab("Petugas", tblPetugas, txtCariPetugas,
                "Nama", txtNamaPetugas,
                "Username", txtUsername,
                "Password", txtPassword));
        tabData.addTab("Kendaraan", tab("Kendaraan", tblKendaraan, txtCariKendaraan,
                "Nama", txtNamaKendaraan,
                "Plat nomor", txtPlat,
                "Kapasitas angkut (m3)", txtKapasitas));

        add(tabData, BorderLayout.CENTER);
        muatSemuaData();
    }

    private static JTable buatTabelData(String[] columns, int aksiCol) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == aksiCol;
            }
        };
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(32);
        table.setFillsViewportHeight(true);
        return table;
    }

    private static JTextField buatSearchField(String placeholder) {
        return new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(Color.GRAY);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    FontMetrics fm = g2.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(placeholder, getInsets().left + 4, y);
                    g2.dispose();
                }
            }
        };
    }

    private void pasangAksiTabel(JTable table, int aksiCol, String subject) {
        table.getColumnModel().getColumn(aksiCol).setCellRenderer(new AksiRowRenderer());
        table.getColumnModel().getColumn(aksiCol).setCellEditor(new AksiRowEditor(table, subject));
        table.getColumnModel().getColumn(aksiCol).setPreferredWidth(145);
        table.getColumnModel().getColumn(aksiCol).setMinWidth(140);
    }

    private JPanel tab(String name, JTable table, JTextField search, Object... inputs) {
        JButton btnTambah = primaryButton("+ Tambah");
        JButton btnSimpan = primaryButton("Simpan");
        JButton btnBatal = new JButton("Batal");

        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.add(search, BorderLayout.CENTER);
        toolbar.add(btnTambah, BorderLayout.EAST);

        JPanel listing = panel();
        listing.add(toolbar, BorderLayout.NORTH);
        listing.add(new JScrollPane(table), BorderLayout.CENTER);

        Object[] fields = new Object[inputs.length + 3];
        fields[0] = title("Form " + name);
        System.arraycopy(inputs, 0, fields, 1, inputs.length);
        fields[fields.length - 2] = btnSimpan;
        fields[fields.length - 1] = btnBatal;

        JPanel content = panel();
        content.add(listing, BorderLayout.CENTER);
        JPanel form = fields(fields);
        form.setPreferredSize(new Dimension(245, 0));
        content.add(form, BorderLayout.EAST);

        btnTambah.addActionListener(event -> dataAction("+ Tambah", name));
        btnSimpan.addActionListener(event -> dataAction("Simpan", name));
        btnBatal.addActionListener(event -> resetForm(name));

        search.addActionListener(event -> dataAction("Cari", name));
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { dataAction("Cari", name); }
            @Override public void removeUpdate(DocumentEvent e) { dataAction("Cari", name); }
            @Override public void changedUpdate(DocumentEvent e) { dataAction("Cari", name); }
        });

        return content;
    }

    void muatSemuaData() {
        muatLokasi();
        muatPetugas();
        muatKendaraan();
    }

    private void muatLokasi() {
        try {
            daftarLokasi = lokasiDAO.findAll();
            mapPenanggungJawab = lokasiDAO.findPenanggungJawabByLokasi();
        } catch (SQLException ex) {
            DataStore ds = DataStore.getInstance();
            daftarLokasi = new ArrayList<>(ds.getDaftarLokasi());
            mapPenanggungJawab = new HashMap<>();
            for (var p : ds.getDaftarPengguna()) {
                if (p instanceof PengurusBlok pb && pb.getIdBlokTanggungJawab() != null) {
                    mapPenanggungJawab.put(pb.getIdBlokTanggungJawab(), pb.getUsername());
                }
            }
        }
        tampilkanTabelLokasi(txtCariLokasi.getText());
    }

    private void muatPetugas() {
        try {
            daftarPetugas = penggunaDAO.findAllPetugas();
        } catch (SQLException ex) {
            daftarPetugas = new ArrayList<>();
            for (var p : DataStore.getInstance().getDaftarPengguna()) {
                if (p instanceof Petugas petugas) {
                    daftarPetugas.add(petugas);
                }
            }
        }
        tampilkanTabelPetugas(txtCariPetugas.getText());
    }

    private void muatKendaraan() {
        try {
            daftarKendaraan = kendaraanDAO.findAll();
        } catch (SQLException ex) {
            daftarKendaraan = new ArrayList<>(DataStore.getInstance().getDaftarKendaraan());
        }
        tampilkanTabelKendaraan(txtCariKendaraan.getText());
    }

    private void tampilkanTabelLokasi(String keyword) {
        String q = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        DefaultTableModel model = (DefaultTableModel) tblLokasi.getModel();
        model.setRowCount(0);

        for (LokasiPenampungan l : daftarLokasi) {
            String pj = mapPenanggungJawab.getOrDefault(l.getIdLokasi(), "—");
            boolean cocok = q.isEmpty()
                    || l.getIdLokasi().toLowerCase(Locale.ROOT).contains(q)
                    || l.getNamaBlok().toLowerCase(Locale.ROOT).contains(q)
                    || l.getJenisSampah().toLowerCase(Locale.ROOT).contains(q)
                    || pj.toLowerCase(Locale.ROOT).contains(q);
            if (cocok) {
                model.addRow(new Object[]{l.getIdLokasi(), l.getNamaBlok(), l.getJenisSampah(), pj, "Ubah / Hapus"});
            }
        }
    }

    private void tampilkanTabelPetugas(String keyword) {
        String q = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        DefaultTableModel model = (DefaultTableModel) tblPetugas.getModel();
        model.setRowCount(0);

        for (Petugas p : daftarPetugas) {
            String status = p.isTersedia() ? "Tersedia" : "Bertugas";
            String idTampil = p.getIdPetugas() != null ? p.getIdPetugas() : p.getId();
            boolean cocok = q.isEmpty()
                    || idTampil.toLowerCase(Locale.ROOT).contains(q)
                    || p.getId().toLowerCase(Locale.ROOT).contains(q)
                    || p.getNama().toLowerCase(Locale.ROOT).contains(q)
                    || p.getUsername().toLowerCase(Locale.ROOT).contains(q)
                    || status.toLowerCase(Locale.ROOT).contains(q);
            if (cocok) {
                model.addRow(new Object[]{idTampil, p.getNama(), p.getUsername(), status, "Ubah / Hapus"});
            }
        }
    }

    private void tampilkanTabelKendaraan(String keyword) {
        String q = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        DefaultTableModel model = (DefaultTableModel) tblKendaraan.getModel();
        model.setRowCount(0);

        for (Kendaraan k : daftarKendaraan) {
            String status = k.isTersedia() ? "Tersedia" : "Dipakai";
            String kapasitasStr = formatKapasitas(k.getKapasitasAngkut());
            boolean cocok = q.isEmpty()
                    || k.getIdKendaraan().toLowerCase(Locale.ROOT).contains(q)
                    || k.getNama().toLowerCase(Locale.ROOT).contains(q)
                    || k.getPlat().toLowerCase(Locale.ROOT).contains(q)
                    || kapasitasStr.toLowerCase(Locale.ROOT).contains(q)
                    || status.toLowerCase(Locale.ROOT).contains(q);
            if (cocok) {
                model.addRow(new Object[]{
                        k.getIdKendaraan(), k.getNama(), k.getPlat(), kapasitasStr, status, "Ubah / Hapus"
                });
            }
        }
    }

    private static String formatKapasitas(double kapasitas) {
        if (kapasitas == Math.floor(kapasitas)) {
            return ((long) kapasitas) + " m3";
        }
        return kapasitas + " m3";
    }

    private void resetForm(String subject) {
        switch (subject) {
            case "Lokasi" -> {
                editIdLokasi = null;
                txtNama.setText("");
                cmbJenis.setSelectedIndex(0);
                txtPenanggungJawab.setText("");
                tblLokasi.clearSelection();
            }
            case "Petugas" -> {
                editPetugas = null;
                txtNamaPetugas.setText("");
                txtUsername.setText("");
                txtPassword.setText("");
                tblPetugas.clearSelection();
            }
            case "Kendaraan" -> {
                editKendaraan = null;
                txtNamaKendaraan.setText("");
                txtPlat.setText("");
                txtKapasitas.setText("");
                tblKendaraan.clearSelection();
            }
            default -> { }
        }
    }

    private void dataAction(String actionName, String subject) {
        try {
            switch (subject) {
                case "Lokasi" -> prosesLokasi(actionName);
                case "Petugas" -> prosesPetugas(actionName);
                case "Kendaraan" -> prosesKendaraan(actionName);
                default -> { }
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Input", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Operasi Gagal", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void prosesLokasi(String action) throws SQLException {
        switch (action) {
            case "Cari" -> tampilkanTabelLokasi(txtCariLokasi.getText());
            case "+ Tambah" -> {
                resetForm("Lokasi");
                txtNama.requestFocusInWindow();
            }
            case "Ubah" -> {
                int row = tblLokasi.getSelectedRow();
                if (row < 0) {
                    throw new IllegalArgumentException("Pilih baris lokasi yang ingin diubah terlebih dahulu.");
                }
                String id = String.valueOf(tblLokasi.getValueAt(row, 0));
                LokasiPenampungan terpilih = daftarLokasi.stream()
                        .filter(l -> l.getIdLokasi().equals(id))
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("Data lokasi tidak ditemukan."));

                editIdLokasi = terpilih.getIdLokasi();
                txtNama.setText(terpilih.getNamaBlok());
                cmbJenis.setSelectedItem(terpilih.getJenisSampah());
                txtPenanggungJawab.setText(mapPenanggungJawab.getOrDefault(editIdLokasi, ""));
            }
            case "Simpan" -> {
                String namaBlok = txtNama.getText().trim();
                String jenisSampah = String.valueOf(cmbJenis.getSelectedItem());
                String penanggungJawab = txtPenanggungJawab.getText().trim();

                if (namaBlok.isEmpty()) {
                    throw new IllegalArgumentException("Nama blok wajib diisi.");
                }

                if (editIdLokasi == null) {
                    String idBaru = lokasiDAO.generateNextId();
                    lokasiDAO.insert(new LokasiPenampungan(idBaru, namaBlok, jenisSampah));
                    if (!penanggungJawab.isEmpty() && !"—".equals(penanggungJawab)) {
                        lokasiDAO.aturPenanggungJawab(idBaru, penanggungJawab);
                    }
                    JOptionPane.showMessageDialog(this, "Data lokasi berhasil ditambahkan.");
                } else {
                    lokasiDAO.update(new LokasiPenampungan(editIdLokasi, namaBlok, jenisSampah));
                    lokasiDAO.aturPenanggungJawab(editIdLokasi, penanggungJawab);
                    JOptionPane.showMessageDialog(this, "Data lokasi berhasil diperbarui.");
                }
                muatLokasi();
                resetForm("Lokasi");
            }
            case "Hapus" -> {
                int row = tblLokasi.getSelectedRow();
                if (row < 0) {
                    throw new IllegalArgumentException("Pilih baris lokasi yang ingin dihapus terlebih dahulu.");
                }
                String id = String.valueOf(tblLokasi.getValueAt(row, 0));
                String namaBlok = String.valueOf(tblLokasi.getValueAt(row, 1));
                int konfirmasi = JOptionPane.showConfirmDialog(this,
                        "Hapus lokasi '" + namaBlok + "' (" + id + ")?",
                        "Konfirmasi Hapus Lokasi",
                        JOptionPane.YES_NO_OPTION);
                if (konfirmasi == JOptionPane.YES_OPTION) {
                    lokasiDAO.delete(id);
                    muatLokasi();
                    resetForm("Lokasi");
                    JOptionPane.showMessageDialog(this, "Data lokasi berhasil dihapus.");
                }
            }
            default -> { }
        }
    }

    private void prosesPetugas(String action) throws SQLException {
        switch (action) {
            case "Cari" -> tampilkanTabelPetugas(txtCariPetugas.getText());
            case "+ Tambah" -> {
                resetForm("Petugas");
                txtNamaPetugas.requestFocusInWindow();
            }
            case "Ubah" -> {
                int row = tblPetugas.getSelectedRow();
                if (row < 0) {
                    throw new IllegalArgumentException("Pilih baris petugas yang ingin diubah terlebih dahulu.");
                }
                String idKolom = String.valueOf(tblPetugas.getValueAt(row, 0));
                Petugas terpilih = daftarPetugas.stream()
                        .filter(p -> idKolom.equals(p.getIdPetugas()) || idKolom.equals(p.getId()))
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("Data petugas tidak ditemukan."));

                editPetugas = terpilih;
                txtNamaPetugas.setText(terpilih.getNama());
                txtUsername.setText(terpilih.getUsername());
                txtPassword.setText("");
            }
            case "Simpan" -> {
                String nama = txtNamaPetugas.getText().trim();
                String username = txtUsername.getText().trim();
                String password = new String(txtPassword.getPassword()).trim();

                if (nama.isEmpty() || username.isEmpty()) {
                    throw new IllegalArgumentException("Nama dan username petugas wajib diisi.");
                }

                if (editPetugas == null) {
                    if (password.isEmpty()) {
                        throw new IllegalArgumentException("Password wajib diisi untuk petugas baru.");
                    }
                    Petugas baru = new Petugas(null, nama, username, password, null);
                    penggunaDAO.insertPetugas(baru, password);
                    JOptionPane.showMessageDialog(this, "Data petugas berhasil ditambahkan.");
                } else {
                    Petugas diperbarui = new Petugas(
                            editPetugas.getId(),
                            nama,
                            username,
                            password,
                            editPetugas.getIdPetugas()
                    );
                    diperbarui.setTersedia(editPetugas.isTersedia());
                    penggunaDAO.updatePetugas(diperbarui, password);
                    JOptionPane.showMessageDialog(this, "Data petugas berhasil diperbarui.");
                }
                muatPetugas();
                resetForm("Petugas");
            }
            case "Hapus" -> {
                int row = tblPetugas.getSelectedRow();
                if (row < 0) {
                    throw new IllegalArgumentException("Pilih baris petugas yang ingin dihapus terlebih dahulu.");
                }
                String idKolom = String.valueOf(tblPetugas.getValueAt(row, 0));
                Petugas terpilih = daftarPetugas.stream()
                        .filter(p -> idKolom.equals(p.getIdPetugas()) || idKolom.equals(p.getId()))
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("Data petugas tidak ditemukan."));

                int konfirmasi = JOptionPane.showConfirmDialog(this,
                        "Hapus petugas '" + terpilih.getNama() + "' (" + idKolom + ")?",
                        "Konfirmasi Hapus Petugas",
                        JOptionPane.YES_NO_OPTION);
                if (konfirmasi == JOptionPane.YES_OPTION) {
                    penggunaDAO.deletePetugas(terpilih.getId());
                    muatPetugas();
                    resetForm("Petugas");
                    JOptionPane.showMessageDialog(this, "Data petugas berhasil dihapus.");
                }
            }
            default -> { }
        }
    }

    private void prosesKendaraan(String action) throws SQLException {
        switch (action) {
            case "Cari" -> tampilkanTabelKendaraan(txtCariKendaraan.getText());
            case "+ Tambah" -> {
                resetForm("Kendaraan");
                txtNamaKendaraan.requestFocusInWindow();
            }
            case "Ubah" -> {
                int row = tblKendaraan.getSelectedRow();
                if (row < 0) {
                    throw new IllegalArgumentException("Pilih baris kendaraan yang ingin diubah terlebih dahulu.");
                }
                String id = String.valueOf(tblKendaraan.getValueAt(row, 0));
                Kendaraan terpilih = daftarKendaraan.stream()
                        .filter(k -> k.getIdKendaraan().equals(id))
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("Data kendaraan tidak ditemukan."));

                editKendaraan = terpilih;
                txtNamaKendaraan.setText(terpilih.getNama());
                txtPlat.setText(terpilih.getPlat());
                double kap = terpilih.getKapasitasAngkut();
                txtKapasitas.setText(kap == Math.floor(kap) ? String.valueOf((long) kap) : String.valueOf(kap));
            }
            case "Simpan" -> {
                String nama = txtNamaKendaraan.getText().trim();
                String plat = txtPlat.getText().trim().toUpperCase(Locale.ROOT);
                String kapasitasText = txtKapasitas.getText().trim().replace(',', '.');

                if (nama.isEmpty() || plat.isEmpty() || kapasitasText.isEmpty()) {
                    throw new IllegalArgumentException("Nama, plat nomor, dan kapasitas angkut wajib diisi.");
                }

                double kapasitas;
                try {
                    kapasitas = Double.parseDouble(kapasitasText);
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Kapasitas angkut harus berupa angka yang valid.");
                }
                if (!Double.isFinite(kapasitas) || kapasitas <= 0) {
                    throw new IllegalArgumentException("Kapasitas angkut harus lebih besar dari 0.");
                }

                if (editKendaraan == null) {
                    kendaraanDAO.insert(new Kendaraan(null, nama, plat, kapasitas));
                    JOptionPane.showMessageDialog(this, "Data kendaraan berhasil ditambahkan.");
                } else {
                    Kendaraan diperbarui = new Kendaraan(editKendaraan.getIdKendaraan(), nama, plat, kapasitas);
                    diperbarui.setTersedia(editKendaraan.isTersedia());
                    kendaraanDAO.update(diperbarui);
                    JOptionPane.showMessageDialog(this, "Data kendaraan berhasil diperbarui.");
                }
                muatKendaraan();
                resetForm("Kendaraan");
            }
            case "Hapus" -> {
                int row = tblKendaraan.getSelectedRow();
                if (row < 0) {
                    throw new IllegalArgumentException("Pilih baris kendaraan yang ingin dihapus terlebih dahulu.");
                }
                String id = String.valueOf(tblKendaraan.getValueAt(row, 0));
                String nama = String.valueOf(tblKendaraan.getValueAt(row, 1));
                int konfirmasi = JOptionPane.showConfirmDialog(this,
                        "Hapus kendaraan '" + nama + "' (" + id + ")?",
                        "Konfirmasi Hapus Kendaraan",
                        JOptionPane.YES_NO_OPTION);
                if (konfirmasi == JOptionPane.YES_OPTION) {
                    kendaraanDAO.delete(id);
                    muatKendaraan();
                    resetForm("Kendaraan");
                    JOptionPane.showMessageDialog(this, "Data kendaraan berhasil dihapus.");
                }
            }
            default -> { }
        }
    }

    private static final class AksiRowRenderer extends JPanel implements TableCellRenderer {
        private final JButton btnUbah = new JButton("Ubah");
        private final JButton btnHapus = new JButton("Hapus");

        AksiRowRenderer() {
            super(new FlowLayout(FlowLayout.CENTER, 4, 2));
            btnUbah.setMargin(new Insets(2, 8, 2, 8));
            btnHapus.setMargin(new Insets(2, 8, 2, 8));
            add(btnUbah);
            add(btnHapus);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            return this;
        }
    }

    private final class AksiRowEditor extends AbstractCellEditor implements TableCellEditor {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
        private final JButton btnUbah = new JButton("Ubah");
        private final JButton btnHapus = new JButton("Hapus");
        private int editingRow = -1;

        AksiRowEditor(JTable table, String subject) {
            btnUbah.setMargin(new Insets(2, 8, 2, 8));
            btnHapus.setMargin(new Insets(2, 8, 2, 8));
            panel.add(btnUbah);
            panel.add(btnHapus);

            btnUbah.addActionListener(e -> {
                int targetRow = editingRow;
                fireEditingStopped();
                SwingUtilities.invokeLater(() -> {
                    if (targetRow >= 0 && targetRow < table.getRowCount()) {
                        table.setRowSelectionInterval(targetRow, targetRow);
                        dataAction("Ubah", subject);
                    }
                });
            });

            btnHapus.addActionListener(e -> {
                int targetRow = editingRow;
                fireEditingStopped();
                SwingUtilities.invokeLater(() -> {
                    if (targetRow >= 0 && targetRow < table.getRowCount()) {
                        table.setRowSelectionInterval(targetRow, targetRow);
                        dataAction("Hapus", subject);
                    }
                });
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.editingRow = row;
            panel.setBackground(table.getSelectionBackground());
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "Ubah / Hapus";
        }
    }
}