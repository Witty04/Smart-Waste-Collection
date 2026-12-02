package smartwaste.service;

import java.sql.SQLException;
import java.util.Optional;
import smartwaste.dao.PenggunaDAO;
import smartwaste.dao.mysql.MysqlPenggunaDAO;
import smartwaste.model.Pengguna;

/** "Satpam": mencocokkan username/password lewat PenggunaDAO (null jika gagal). */
public class AuthService {
    private final PenggunaDAO penggunaDAO;

    public AuthService() {
        this(new MysqlPenggunaDAO());
    }

    public AuthService(PenggunaDAO penggunaDAO) {
        this.penggunaDAO = penggunaDAO;
    }

    public Pengguna authenticate(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        String bersih = username.trim();
        Optional<Pengguna> hasil = penggunaDAO.findByUsername(bersih);
        if (hasil.isPresent() && hasil.get().login(bersih, password)) {
            return hasil.get();
        }
        return null;
    }

    public Pengguna login(String username, String password) {
        try {
            return authenticate(username, password);
        } catch (SQLException error) {
            System.err.println("Gagal terhubung ke database saat login: " + error.getMessage());
            return null;
        }
    }
}