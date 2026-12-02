package smartwaste.dao.mysql;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import smartwaste.model.*;
import smartwaste.dao.PenugasanDAO;

public final class MysqlPenugasanDAO implements PenugasanDAO {
    @Override
    public void insert(PenugasanPengangkutan tugas) throws SQLException {
        // TODO [ANGGOTA 3]: INSERT dan tandai ketersediaan dalam satu transaksi setelah cek konflik.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("PenugasanDAO.insert belum diimplementasikan.");
    }

    @Override
    public List<PenugasanPengangkutan> findActive() throws SQLException {
        // TODO [ANGGOTA 3]: SELECT tugas dengan status selain SELESAI.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("PenugasanDAO.findActive belum diimplementasikan.");
    }

    @Override
    public List<PenugasanPengangkutan> findByPetugas(String idPengguna) throws SQLException {
        // TODO [ANGGOTA 3]: SELECT tugas dengan id_petugas milik pengguna.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("PenugasanDAO.findByPetugas belum diimplementasikan.");
    }

    @Override
    public void updateStatus(String idPenugasan, String idPengguna, StatusPenugasan status) throws SQLException {
        // TODO [ANGGOTA 3]: UPDATE status dan sinkronkan sumber daya dalam satu transaksi. Rollback jika gagal.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("PenugasanDAO.updateStatus belum diimplementasikan.");
    }

    @Override
    public List<PenugasanPengangkutan> findHistory(LocalDateTime from, LocalDateTime until, String idLokasi) throws SQLException {
        // TODO [ANGGOTA 3]: SELECT penugasan dan relasinya dengan filter tanggal dan lokasi opsional.
        // Gunakan DatabaseConnection, PreparedStatement, dan try-with-resources.
        throw new UnsupportedOperationException("PenugasanDAO.findHistory belum diimplementasikan.");
    }
}
