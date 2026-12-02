package smartwaste.dao.mysql;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import smartwaste.model.*;
import smartwaste.dao.PenggunaDAO;

public final class MysqlPenggunaDAO implements PenggunaDAO {
    @Override
    public Optional<Pengguna> findByUsername(String username) throws SQLException {
        // TODO [ANGGOTA 1]: SELECT melalui username dan petakan role ke subclass.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("PenggunaDAO.findByUsername belum diimplementasikan.");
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
