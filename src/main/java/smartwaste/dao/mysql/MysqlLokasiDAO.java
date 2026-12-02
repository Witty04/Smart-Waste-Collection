package smartwaste.dao.mysql;

import java.sql.SQLException;
import java.util.List;
import smartwaste.model.LokasiPenampungan;
import smartwaste.dao.LokasiDAO;

public final class MysqlLokasiDAO implements LokasiDAO {
    @Override
    public List<LokasiPenampungan> findAll() throws SQLException {
        // TODO [ANGGOTA 2]: SELECT semua lokasi.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("LokasiDAO.findAll belum diimplementasikan.");
    }

    @Override
    public void insert(LokasiPenampungan lokasi) throws SQLException {
        // TODO [ANGGOTA 2]: INSERT lokasi.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("LokasiDAO.insert belum diimplementasikan.");
    }

    @Override
    public void update(LokasiPenampungan lokasi) throws SQLException {
        // TODO [ANGGOTA 2]: UPDATE berdasarkan id_lokasi.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("LokasiDAO.update belum diimplementasikan.");
    }

    @Override
    public void delete(String idLokasi) throws SQLException {
        // TODO [ANGGOTA 2]: DELETE hanya jika lokasi aman dihapus.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("LokasiDAO.delete belum diimplementasikan.");
    }
}
