package smartwaste.ui;

import java.awt.*;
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

    public LoginFrame() {
        super("Smart Waste Collection System");
        lblPesan.setForeground(new Color(170, 35, 45));
        JPanel card = fields(title("Smart Waste Collection"), "Masuk untuk melanjutkan",
                "Username", txtUsername, "Password", txtPassword, lblPesan, btnMasuk,
                "Peran dikenali otomatis dari akun.");
        JPanel background = panel();
        background.setLayout(new GridBagLayout());
        background.add(card);
        frame(this, background, 620, 410);
        btnMasuk.addActionListener(event -> masuk());
        getRootPane().setDefaultButton(btnMasuk);
    }

    private void masuk() {
        // TODO [ANGGOTA 1]: Hubungkan AuthService dengan MySQL dan tangani SQLException.
        char[] password = txtPassword.getPassword();
        Pengguna akun;
        try {
            akun = new AuthService().login(txtUsername.getText().trim(), new String(password));
        } finally {
            Arrays.fill(password, '\0');
        }
        if (akun == null) {
            lblPesan.setText("Username atau password salah.");
            return;
        }
        setVisible(false);
        akun.tampilkanDashboard();
        dispose();
    }
}
