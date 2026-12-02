package smartwaste.dao.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import smartwaste.config.DatabaseConnection;
import smartwaste.dao.PenggunaDAO;
import smartwaste.model.*;

public final class MysqlPenggunaDAO implements PenggunaDAO {
    @Override
    public Optional<Pengguna> findByUsername(String username) throws SQLException {
        if (username == null || username.isBlank()) {
            return Optional.empty();
        }

        String sql = "SELECT id_pengguna, nama, username, password, role, "
                + "id_blok_tanggung_jawab, id_petugas, tersedia "
                + "FROM pengguna WHERE username = ?";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }

                String id = rs.getString("id_pengguna");
                String nama = rs.getString("nama");
                String uname = rs.getString("username");
                String password = rs.getString("password");
                String role = rs.getString("role");

                if ("ADMIN".equalsIgnoreCase(role)) {
                    return Optional.of(new Admin(id, nama, uname, password));
                }
                if ("PENGURUS".equalsIgnoreCase(role)) {
                    String idBlok = rs.getString("id_blok_tanggung_jawab");
                    return Optional.of(new PengurusBlok(id, nama, uname, password, idBlok));
                }
                if ("PETUGAS".equalsIgnoreCase(role)) {
                    String idPetugas = rs.getString("id_petugas");
                    Petugas petugas = new Petugas(id, nama, uname, password, idPetugas);
                    petugas.setTersedia(rs.getBoolean("tersedia"));
                    return Optional.of(petugas);
                }

                throw new SQLException("Role pengguna tidak dikenali: " + role);
            }
        }
    }

    public String generateNextIdPengguna() throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(id_pengguna, 2) AS UNSIGNED)) AS max_no "
                + "FROM pengguna WHERE id_pengguna REGEXP '^U[0-9]+$'";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int next = 1;
            if (rs.next()) {
                next = rs.getInt("max_no") + 1;
            }
            return String.format("U%02d", next);
        }
    }

    public String generateNextIdPetugas() throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(id_petugas, 2) AS UNSIGNED)) AS max_no "
                + "FROM pengguna WHERE id_petugas REGEXP '^P[0-9]+$'";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int next = 1;
            if (rs.next()) {
                next = rs.getInt("max_no") + 1;
            }
            return String.format("P%02d", next);
        }
    }

    @Override
    public List<Petugas> findAllPetugas() throws SQLException {
        List<Petugas> daftar = new ArrayList<>();
        String sql = "SELECT id_pengguna, nama, username, password, id_petugas, tersedia "
                + "FROM pengguna WHERE role = 'PETUGAS' "
                + "ORDER BY id_petugas ASC, id_pengguna ASC";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Petugas petugas = new Petugas(
                        rs.getString("id_pengguna"),
                        rs.getString("nama"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("id_petugas")
                );
                petugas.setTersedia(rs.getBoolean("tersedia"));
                daftar.add(petugas);
            }
        }
        return daftar;
    }

    @Override
    public void insertPetugas(Petugas petugas, String password) throws SQLException {
        if (petugas == null) {
            throw new IllegalArgumentException("Data petugas tidak boleh kosong.");
        }
        String nama = petugas.getNama() == null ? "" : petugas.getNama().trim();
        String username = petugas.getUsername() == null ? "" : petugas.getUsername().trim();
        String pass = password == null ? "" : password.trim();

        if (nama.isEmpty() || username.isEmpty() || pass.isEmpty()) {
            throw new IllegalArgumentException("Nama, username, dan password petugas wajib diisi.");
        }

        String idPengguna = (petugas.getId() == null || petugas.getId().isBlank())
                ? generateNextIdPengguna()
                : petugas.getId().trim();
        String idPetugas = (petugas.getIdPetugas() == null || petugas.getIdPetugas().isBlank())
                ? generateNextIdPetugas()
                : petugas.getIdPetugas().trim();

        String sql = "INSERT INTO pengguna "
                + "(id_pengguna, nama, username, password, role, id_blok_tanggung_jawab, id_petugas, tersedia) "
                + "VALUES (?, ?, ?, ?, 'PETUGAS', NULL, ?, ?)";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPengguna);
            ps.setString(2, nama);
            ps.setString(3, username);
            ps.setString(4, pass);
            ps.setString(5, idPetugas);
            ps.setBoolean(6, petugas.isTersedia());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Username '" + username + "' atau ID petugas sudah digunakan.", e);
        }
    }

    @Override
    public void updatePetugas(Petugas petugas, String password) throws SQLException {
        if (petugas == null || petugas.getId() == null || petugas.getId().isBlank()) {
            throw new IllegalArgumentException("ID pengguna petugas wajib diisi untuk pembaruan.");
        }
        String nama = petugas.getNama() == null ? "" : petugas.getNama().trim();
        String username = petugas.getUsername() == null ? "" : petugas.getUsername().trim();
        if (nama.isEmpty() || username.isEmpty()) {
            throw new IllegalArgumentException("Nama dan username petugas wajib diisi.");
        }

        String passwordBaru = password;
        boolean ubahPassword = passwordBaru != null && !passwordBaru.isBlank();

        String sql = ubahPassword
                ? "UPDATE pengguna SET nama = ?, username = ?, password = ?, tersedia = ? "
                  + "WHERE id_pengguna = ? AND role = 'PETUGAS'"
                : "UPDATE pengguna SET nama = ?, username = ?, tersedia = ? "
                  + "WHERE id_pengguna = ? AND role = 'PETUGAS'";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, username);
            if (ubahPassword) {
                ps.setString(3, passwordBaru.trim());
                ps.setBoolean(4, petugas.isTersedia());
                ps.setString(5, petugas.getId().trim());
            } else {
                ps.setBoolean(3, petugas.isTersedia());
                ps.setString(4, petugas.getId().trim());
            }

            if (ps.executeUpdate() == 0) {
                throw new SQLException("Data petugas tidak ditemukan: " + petugas.getId());
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Username '" + username + "' sudah digunakan pengguna lain.", e);
        }
    }

    @Override
    public void deletePetugas(String idPengguna) throws SQLException {
        if (idPengguna == null || idPengguna.isBlank()) {
            throw new IllegalArgumentException("ID pengguna petugas wajib diisi.");
        }
        String id = idPengguna.trim();

        String cekStatus = "SELECT tersedia FROM pengguna WHERE id_pengguna = ? AND role = 'PETUGAS'";
        String cekPenugasan = "SELECT COUNT(*) FROM penugasan_pengangkutan WHERE id_petugas = ?";
        String sqlDelete = "DELETE FROM pengguna WHERE id_pengguna = ? AND role = 'PETUGAS'";

        try (Connection conn = DatabaseConnection.open()) {
            try (PreparedStatement psStatus = conn.prepareStatement(cekStatus)) {
                psStatus.setString(1, id);
                try (ResultSet rs = psStatus.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Data petugas tidak ditemukan: " + id);
                    }
                    if (!rs.getBoolean("tersedia")) {
                        throw new SQLException("Petugas tidak dapat dihapus karena sedang bertugas.");
                    }
                }
            }

            try (PreparedStatement psRef = conn.prepareStatement(cekPenugasan)) {
                psRef.setString(1, id);
                try (ResultSet rs = psRef.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new SQLException("Petugas tidak dapat dihapus karena memiliki riwayat penugasan.");
                    }
                }
            }

            try (PreparedStatement psDel = conn.prepareStatement(sqlDelete)) {
                psDel.setString(1, id);
                psDel.executeUpdate();
            }
        }
    }
}