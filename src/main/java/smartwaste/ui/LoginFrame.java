package smartwaste.ui;

import java.awt.*;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.*;
import smartwaste.model.Pengguna;
import smartwaste.service.AuthService;
import static smartwaste.ui.UITheme.*;

public final class LoginFrame extends JFrame {
    private final JTextField txtUsername = new JTextField(24);
    private final JPasswordField txtPassword = new JPasswordField(24);
    private final JLabel lblPesan = new JLabel(" ");
    private final JButton btnMasuk = primaryButton("Masuk");
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        super("Smart Waste Collection System - Login");

        JLabel lblSubjudul = new JLabel("Masuk untuk melanjutkan");
        lblSubjudul.setForeground(new Color(90, 105, 100));

        lblPesan.setForeground(new Color(170, 35, 45));

        JLabel lblInfoPeran = new JLabel("Peran (Admin, Pengurus Blok, Petugas) dikenali otomatis dari akun.");
        lblInfoPeran.setFont(lblInfoPeran.getFont().deriveFont(11.5f));
        lblInfoPeran.setForeground(new Color(95, 110, 105));

        btnMasuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JPanel card = fields(
                title("Smart Waste Collection"),
                lblSubjudul,
                "Username", txtUsername,
                "Password", txtPassword,
                lblPesan,
                btnMasuk,
                lblInfoPeran);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 226, 222)),
                BorderFactory.createEmptyBorder(24, 28, 24, 28)));

        JPanel background = panel();
        background.setLayout(new GridBagLayout());
        background.add(card);

        frame(this, background, 640, 440);
        btnMasuk.addActionListener(event -> masuk());
        getRootPane().setDefaultButton(btnMasuk);
    }

    private void masuk() {
        String username = txtUsername.getText().trim();
        char[] password = txtPassword.getPassword();

        if (username.isEmpty() || password.length == 0) {
            Arrays.fill(password, '\0');
            lblPesan.setText("Username dan password wajib diisi.");
            return;
        }

        Pengguna akun;
        try {
            akun = authService.authenticate(username, new String(password));
        } catch (SQLException error) {
            lblPesan.setText("Gagal terhubung ke database. Periksa MySQL dan db.properties.");
            JOptionPane.showMessageDialog(this,
                    "Terjadi kesalahan koneksi database:\n" + error.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE);
            return;
        } finally {
            Arrays.fill(password, '\0');
        }

        if (akun == null) {
            lblPesan.setText("Username atau password salah.");
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
            return;
        }

        lblPesan.setText(" ");
        setVisible(false);
        akun.tampilkanDashboard();
        dispose();
    }
}