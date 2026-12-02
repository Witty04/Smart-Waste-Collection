package smartwaste.dao.mysql;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import smartwaste.model.LaporanKapasitas;
import smartwaste.dao.LaporanDAO;

public final class MysqlLaporanDAO implements LaporanDAO {
    @Override
    public void insert(LaporanKapasitas laporan) throws SQLException {
        // TODO [ANGGOTA 1]: INSERT termasuk pelapor, lokasi, kapasitas, dan catatan.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("LaporanDAO.insert belum diimplementasikan.");
    }

    @Override
    public List<LaporanKapasitas> findByPelapor(String idPelapor) throws SQLException {
        // TODO [ANGGOTA 1]: SELECT WHERE id_pelapor, waktu terbaru dahulu.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("LaporanDAO.findByPelapor belum diimplementasikan.");
    }

    @Override
    public List<LaporanKapasitas> findLatestByLocation() throws SQLException {
        // TODO [ANGGOTA 2]: SELECT laporan terbaru tiap lokasi dengan urutan deterministik.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("LaporanDAO.findLatestByLocation belum diimplementasikan.");
    }

    @Override
    public void markReviewed(String idLaporan) throws SQLException {
        // TODO [ANGGOTA 2]: UPDATE status laporan menjadi DIPERIKSA.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("LaporanDAO.markReviewed belum diimplementasikan.");
    }

    @Override
    public List<LaporanKapasitas> findHistory(LocalDateTime from, LocalDateTime until, String idLokasi) throws SQLException {
        // TODO [ANGGOTA 3]: SELECT laporan dan pelapor dengan tanggal serta lokasi opsional.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("LaporanDAO.findHistory belum diimplementasikan.");
    }
}
