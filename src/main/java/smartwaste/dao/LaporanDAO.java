package smartwaste.dao;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import smartwaste.model.LaporanKapasitas;

public interface LaporanDAO {
    void insert(LaporanKapasitas laporan) throws SQLException;

    List<LaporanKapasitas> findByPelapor(String idPelapor) throws SQLException;

    List<LaporanKapasitas> findLatestByLocation() throws SQLException;

    void markReviewed(String idLaporan) throws SQLException;

    List<LaporanKapasitas> findHistory(LocalDateTime from, LocalDateTime until, String idLokasi) throws SQLException;
}
