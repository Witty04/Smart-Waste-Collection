package smartwaste.dao.mysql;

import java.sql.SQLException;
import java.util.List;
import smartwaste.model.Kendaraan;
import smartwaste.dao.KendaraanDAO;

public final class MysqlKendaraanDAO implements KendaraanDAO {
    @Override
    public List<Kendaraan> findAll() throws SQLException {
        // TODO [ANGGOTA 2]: SELECT semua kendaraan.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("KendaraanDAO.findAll belum diimplementasikan.");
    }

    @Override
    public void insert(Kendaraan kendaraan) throws SQLException {
        // TODO [ANGGOTA 2]: INSERT kendaraan.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("KendaraanDAO.insert belum diimplementasikan.");
    }

    @Override
    public void update(Kendaraan kendaraan) throws SQLException {
        // TODO [ANGGOTA 2]: UPDATE berdasarkan id_kendaraan.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("KendaraanDAO.update belum diimplementasikan.");
    }

    @Override
    public void delete(String idKendaraan) throws SQLException {
        // TODO [ANGGOTA 2]: DELETE setelah periksa referensi penugasan.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("KendaraanDAO.delete belum diimplementasikan.");
    }
}
