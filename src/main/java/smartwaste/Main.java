package smartwaste;

import javax.swing.SwingUtilities;
import smartwaste.ui.LoginFrame;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
