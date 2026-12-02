package smartwaste.dao.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import smartwaste.config.DatabaseConnection;
import smartwaste.dao.PenugasanDAO;
import smartwaste.model.Kendaraan;
import smartwaste.model.LokasiPenampungan;
import smartwaste.model.Petugas;
import smartwaste.model.PenugasanPengangkutan;
import smartwaste.model.StatusPenugasan;

public final class MysqlPenugasanDAO implements PenugasanDAO {
    private static final String SELECT_TUGAS = "SELECT t.id_penugasan, t.jadwal, t.status, t.waktu_selesai, "
            + "l.id_lokasi, l.nama_blok, l.jenis_sampah, "
            + "p.id_pengguna AS petugas_id, p.nama AS petugas_nama, "
            + "p.username AS petugas_username, p.password AS petugas_password, "
            + "p.id_petugas AS petugas_no, p.tersedia AS petugas_tersedia, "
            + "k.id_kendaraan, k.nama AS kendaraan_nama, k.plat, "
            + "k.kapasitas_angkut, k.tersedia AS kendaraan_tersedia "
            + "FROM penugasan_pengangkutan t "
            + "JOIN lokasi_penampungan l ON t.id_lokasi = l.id_lokasi "
            + "JOIN pengguna p ON t.id_petugas = p.id_pengguna "
            + "JOIN kendaraan k ON t.id_kendaraan = k.id_kendaraan ";

    public String generateNextId() throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(id_penugasan, 3) AS UNSIGNED)) AS max_no "
                + "FROM penugasan_pengangkutan WHERE id_penugasan REGEXP '^TG[0-9]+$'";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int next = rs.next() ? rs.getInt("max_no") + 1 : 1;
            return String.format("TG%03d", next);
        }
    }

    @Override
    public void insert(PenugasanPengangkutan tugas) throws SQLException {
        if (tugas == null || tugas.getLokasi() == null || tugas.getPetugas() == null
                || tugas.getKendaraan() == null || tugas.getJadwal() == null) {
            throw new IllegalArgumentException("Data penugasan, lokasi, petugas, kendaraan, dan jadwal wajib diisi.");
        }
        if (tugas.getStatus() != StatusPenugasan.DITUGASKAN) {
            throw new IllegalArgumentException("Penugasan baru harus berstatus DITUGASKAN.");
        }
        String idPenugasan = tugas.getIdPenugasan() == null || tugas.getIdPenugasan().isBlank()
                ? generateNextId()
                : tugas.getIdPenugasan().trim();

        String checkPetugas = "SELECT tersedia, role FROM pengguna WHERE id_pengguna = ? FOR UPDATE";
        String checkKendaraan = "SELECT tersedia FROM kendaraan WHERE id_kendaraan = ? FOR UPDATE";
        String insert = "INSERT INTO penugasan_pengangkutan "
                + "(id_penugasan, id_lokasi, id_petugas, id_kendaraan, jadwal, status, waktu_selesai) "
                + "VALUES (?, ?, ?, ?, ?, 'DITUGASKAN', NULL)";
        String updatePetugas = "UPDATE pengguna SET tersedia = FALSE WHERE id_pengguna = ?";
        String updateKendaraan = "UPDATE kendaraan SET tersedia = FALSE WHERE id_kendaraan = ?";

        try (Connection conn = DatabaseConnection.open()) {
            conn.setAutoCommit(false);
            try {
                boolean petugasTersedia;
                try (PreparedStatement ps = conn.prepareStatement(checkPetugas)) {
                    ps.setString(1, tugas.getPetugas().getId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() || !"PETUGAS".equals(rs.getString("role"))) {
                            throw new SQLException("Petugas tidak ditemukan: " + tugas.getPetugas().getId());
                        }
                        petugasTersedia = rs.getBoolean("tersedia");
                    }
                }

                boolean kendaraanTersedia;
                try (PreparedStatement ps = conn.prepareStatement(checkKendaraan)) {
                    ps.setString(1, tugas.getKendaraan().getIdKendaraan());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Kendaraan tidak ditemukan: " + tugas.getKendaraan().getIdKendaraan());
                        }
                        kendaraanTersedia = rs.getBoolean("tersedia");
                    }
                }

                if (!petugasTersedia || hasActiveAssignment(conn, "id_petugas", tugas.getPetugas().getId())) {
                    throw new SQLException("Petugas sedang memiliki penugasan aktif.");
                }
                if (!kendaraanTersedia
                        || hasActiveAssignment(conn, "id_kendaraan", tugas.getKendaraan().getIdKendaraan())) {
                    throw new SQLException("Kendaraan sedang digunakan pada penugasan aktif.");
                }

                try (PreparedStatement ps = conn.prepareStatement(insert)) {
                    ps.setString(1, idPenugasan);
                    ps.setString(2, tugas.getLokasi().getIdLokasi());
                    ps.setString(3, tugas.getPetugas().getId());
                    ps.setString(4, tugas.getKendaraan().getIdKendaraan());
                    ps.setTimestamp(5, Timestamp.valueOf(tugas.getJadwal()));
                    ps.executeUpdate();
                }
                try (PreparedStatement psPetugas = conn.prepareStatement(updatePetugas);
                     PreparedStatement psKendaraan = conn.prepareStatement(updateKendaraan)) {
                    psPetugas.setString(1, tugas.getPetugas().getId());
                    psPetugas.executeUpdate();
                    psKendaraan.setString(1, tugas.getKendaraan().getIdKendaraan());
                    psKendaraan.executeUpdate();
                }
                conn.commit();
            } catch (SQLException | RuntimeException error) {
                rollback(conn, error);
                throw error;
            }
        }
    }

    @Override
    public List<PenugasanPengangkutan> findActive() throws SQLException {
        return find(SELECT_TUGAS + "WHERE t.status <> 'SELESAI' "
                + "ORDER BY t.jadwal ASC, t.id_penugasan ASC", null);
    }

    @Override
    public List<PenugasanPengangkutan> findByPetugas(String idPengguna) throws SQLException {
        if (idPengguna == null || idPengguna.isBlank()) {
            return new ArrayList<>();
        }
        return find(SELECT_TUGAS + "WHERE t.id_petugas = ? "
                + "ORDER BY t.jadwal ASC, t.id_penugasan ASC", idPengguna.trim());
    }

    @Override
    public void updateStatus(String idPenugasan, String idPengguna, StatusPenugasan status) throws SQLException {
        if (idPenugasan == null || idPenugasan.isBlank()
                || idPengguna == null || idPengguna.isBlank() || status == null) {
            throw new IllegalArgumentException("ID penugasan, ID petugas, dan status wajib diisi.");
        }

        String lockTugas = "SELECT id_petugas, id_kendaraan, status FROM penugasan_pengangkutan "
                + "WHERE id_penugasan = ? FOR UPDATE";
        String update = "UPDATE penugasan_pengangkutan SET status = ?, waktu_selesai = ? "
                + "WHERE id_penugasan = ?";

        try (Connection conn = DatabaseConnection.open()) {
            conn.setAutoCommit(false);
            try {
                String idPetugas;
                String idKendaraan;
                StatusPenugasan current;
                try (PreparedStatement ps = conn.prepareStatement(lockTugas)) {
                    ps.setString(1, idPenugasan.trim());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Penugasan tidak ditemukan: " + idPenugasan);
                        }
                        idPetugas = rs.getString("id_petugas");
                        idKendaraan = rs.getString("id_kendaraan");
                        current = StatusPenugasan.valueOf(rs.getString("status"));
                    }
                }
                if (!idPetugas.equals(idPengguna.trim())) {
                    throw new SQLException("Penugasan ini bukan milik petugas tersebut.");
                }
                if (status != current.berikutnya() || current == StatusPenugasan.SELESAI) {
                    throw new SQLException("Transisi status tidak valid: " + current + " ke " + status + ".");
                }

                try (PreparedStatement ps = conn.prepareStatement(update)) {
                    ps.setString(1, status.name());
                    if (status == StatusPenugasan.SELESAI) {
                        ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                    } else {
                        ps.setTimestamp(2, null);
                    }
                    ps.setString(3, idPenugasan.trim());
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Status penugasan gagal diperbarui: " + idPenugasan);
                    }
                }

                lockResourceRows(conn, idPetugas, idKendaraan);
                setAvailability(conn, "pengguna", "id_pengguna", idPetugas,
                        !hasActiveAssignment(conn, "id_petugas", idPetugas));
                setAvailability(conn, "kendaraan", "id_kendaraan", idKendaraan,
                        !hasActiveAssignment(conn, "id_kendaraan", idKendaraan));
                conn.commit();
            } catch (SQLException | RuntimeException error) {
                rollback(conn, error);
                throw error;
            }
        }
    }

    @Override
    public List<PenugasanPengangkutan> findHistory(LocalDateTime from, LocalDateTime until, String idLokasi)
            throws SQLException {
        if (from != null && until != null && from.isAfter(until)) {
            throw new IllegalArgumentException("Tanggal awal tidak boleh melewati tanggal akhir.");
        }
        StringBuilder sql = new StringBuilder(SELECT_TUGAS).append("WHERE 1 = 1");
        if (from != null) sql.append(" AND t.jadwal >= ?");
        if (until != null) sql.append(" AND t.jadwal <= ?");
        if (idLokasi != null && !idLokasi.isBlank()) sql.append(" AND t.id_lokasi = ?");
        sql.append(" ORDER BY t.jadwal DESC, t.id_penugasan DESC");

        List<PenugasanPengangkutan> daftar = new ArrayList<>();
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int parameter = 1;
            if (from != null) ps.setTimestamp(parameter++, Timestamp.valueOf(from));
            if (until != null) ps.setTimestamp(parameter++, Timestamp.valueOf(until));
            if (idLokasi != null && !idLokasi.isBlank()) ps.setString(parameter, idLokasi.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mapPenugasan(rs));
                }
            }
        }
        return daftar;
    }

    private List<PenugasanPengangkutan> find(String sql, String idPengguna) throws SQLException {
        List<PenugasanPengangkutan> daftar = new ArrayList<>();
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (idPengguna != null) ps.setString(1, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mapPenugasan(rs));
                }
            }
        }
        return daftar;
    }

    private PenugasanPengangkutan mapPenugasan(ResultSet rs) throws SQLException {
        LokasiPenampungan lokasi = new LokasiPenampungan(
                rs.getString("id_lokasi"), rs.getString("nama_blok"), rs.getString("jenis_sampah"));
        Petugas petugas = new Petugas(
                rs.getString("petugas_id"), rs.getString("petugas_nama"),
                rs.getString("petugas_username"), rs.getString("petugas_password"), rs.getString("petugas_no"));
        petugas.setTersedia(rs.getBoolean("petugas_tersedia"));
        Kendaraan kendaraan = new Kendaraan(
                rs.getString("id_kendaraan"), rs.getString("kendaraan_nama"),
                rs.getString("plat"), rs.getDouble("kapasitas_angkut"));
        kendaraan.setTersedia(rs.getBoolean("kendaraan_tersedia"));

        LocalDateTime jadwal = rs.getTimestamp("jadwal").toLocalDateTime();
        Timestamp selesai = rs.getTimestamp("waktu_selesai");
        LocalDateTime waktuSelesai = selesai == null ? null : selesai.toLocalDateTime();
        StatusPenugasan status = StatusPenugasan.valueOf(rs.getString("status"));
        if (status == StatusPenugasan.SELESAI) {
            return PenugasanPengangkutan.riwayatSelesai(
                    rs.getString("id_penugasan"), lokasi, petugas, kendaraan, jadwal, waktuSelesai);
        }
        PenugasanPengangkutan tugas = new PenugasanPengangkutan(
                rs.getString("id_penugasan"), lokasi, petugas, kendaraan, jadwal);
        while (tugas.getStatus() != status) {
            tugas.ubahStatus();
        }
        return tugas;
    }

    private boolean hasActiveAssignment(Connection conn, String column, String id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM penugasan_pengangkutan WHERE " + column + " = ? AND status <> 'SELESAI'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private void lockResourceRows(Connection conn, String idPetugas, String idKendaraan) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id_pengguna FROM pengguna WHERE id_pengguna = ? FOR UPDATE")) {
            ps.setString(1, idPetugas);
            ps.executeQuery().close();
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id_kendaraan FROM kendaraan WHERE id_kendaraan = ? FOR UPDATE")) {
            ps.setString(1, idKendaraan);
            ps.executeQuery().close();
        }
    }

    private void setAvailability(Connection conn, String table, String idColumn, String id, boolean available)
            throws SQLException {
        String sql = "UPDATE " + table + " SET tersedia = ? WHERE " + idColumn + " = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, available);
            ps.setString(2, id);
            ps.executeUpdate();
        }
    }

    private void rollback(Connection conn, Exception error) {
        try {
            conn.rollback();
        } catch (SQLException rollbackError) {
            error.addSuppressed(rollbackError);
        }
    }
}
