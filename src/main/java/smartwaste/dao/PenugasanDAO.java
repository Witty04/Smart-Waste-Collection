package smartwaste.dao;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import smartwaste.model.*;

public interface PenugasanDAO {
    void insert(PenugasanPengangkutan tugas) throws SQLException;

    List<PenugasanPengangkutan> findActive() throws SQLException;

    List<PenugasanPengangkutan> findByPetugas(String idPengguna) throws SQLException;

    void updateStatus(String idPenugasan, String idPengguna, StatusPenugasan status) throws SQLException;

    List<PenugasanPengangkutan> findHistory(LocalDateTime from, LocalDateTime until, String idLokasi) throws SQLException;
}
