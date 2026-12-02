package smartwaste.dao.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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

    @Override
    public List<Petugas> findAllPetugas() throws SQLException {
        // TODO [ANGGOTA 2]: SELECT pengguna dengan role PETUGAS.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("PenggunaDAO.findAllPetugas belum diimplementasikan.");
    }

    @Override
    public void insertPetugas(Petugas petugas, String password) throws SQLException {
        // TODO [ANGGOTA 2]: INSERT pengguna dengan role PETUGAS.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("PenggunaDAO.insertPetugas belum diimplementasikan.");
    }

    @Override
    public void updatePetugas(Petugas petugas) throws SQLException {
        // TODO [ANGGOTA 2]: UPDATE identitas petugas berdasarkan id_pengguna.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("PenggunaDAO.updatePetugas belum diimplementasikan.");
    }

    @Override
    public void deletePetugas(String idPengguna) throws SQLException {
        // TODO [ANGGOTA 2]: DELETE pengguna PETUGAS setelah periksa referensi penugasan.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("PenggunaDAO.deletePetugas belum diimplementasikan.");
    }
}