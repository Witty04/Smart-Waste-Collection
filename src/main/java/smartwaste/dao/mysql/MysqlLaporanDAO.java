package smartwaste.dao.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import smartwaste.config.DatabaseConnection;
import smartwaste.dao.LaporanDAO;
import smartwaste.model.LaporanKapasitas;
import smartwaste.model.LokasiPenampungan;
import smartwaste.model.PengurusBlok;

public final class MysqlLaporanDAO implements LaporanDAO {

    public String generateNextId() throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(id_laporan, 3) AS UNSIGNED)) AS max_no "
                + "FROM laporan_kapasitas WHERE id_laporan REGEXP '^LP[0-9]+$'";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int next = 1;
            if (rs.next()) {
                next = rs.getInt("max_no") + 1;
            }
            return String.format("LP%03d", next);
        }
    }

    @Override
    public void insert(LaporanKapasitas laporan) throws SQLException {
        if (laporan == null || laporan.getPelapor() == null) {
            throw new IllegalArgumentException("Data laporan dan pelapor wajib diisi.");
        }
        laporan.validasiLaporan();

        String idLaporan = (laporan.getIdLaporan() == null || laporan.getIdLaporan().isBlank())
                ? generateNextId()
                : laporan.getIdLaporan().trim();

        String sql = "INSERT INTO laporan_kapasitas "
                + "(id_laporan, id_lokasi, id_pelapor, kapasitas, catatan, tanggal_laporan, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idLaporan);
            ps.setString(2, laporan.getLokasi().getIdLokasi());
            ps.setString(3, laporan.getPelapor().getId());
            ps.setInt(4, laporan.getKapasitas());

            String catatan = laporan.getCatatan();
            if (catatan == null || catatan.isBlank()) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, catatan.trim());
            }

            LocalDateTime waktu = laporan.getTanggalLaporan() != null
                    ? laporan.getTanggalLaporan()
                    : LocalDateTime.now();
            ps.setTimestamp(6, Timestamp.valueOf(waktu));
            ps.setString(7, laporan.getStatus().name());

            ps.executeUpdate();
        }
    }

    @Override
    public List<LaporanKapasitas> findByPelapor(String idPelapor) throws SQLException {
        List<LaporanKapasitas> daftar = new ArrayList<>();
        if (idPelapor == null || idPelapor.isBlank()) {
            return daftar;
        }

        String sql = "SELECT l.id_laporan, l.kapasitas, l.catatan, l.tanggal_laporan, l.status, "
                + "lok.id_lokasi, lok.nama_blok, lok.jenis_sampah, "
                + "u.id_pengguna, u.nama, u.username, u.password, u.id_blok_tanggung_jawab "
                + "FROM laporan_kapasitas l "
                + "JOIN lokasi_penampungan lok ON l.id_lokasi = lok.id_lokasi "
                + "JOIN pengguna u ON l.id_pelapor = u.id_pengguna "
                + "WHERE l.id_pelapor = ? "
                + "ORDER BY l.tanggal_laporan DESC, l.id_laporan DESC";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPelapor.trim());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LokasiPenampungan lokasi = new LokasiPenampungan(
                            rs.getString("id_lokasi"),
                            rs.getString("nama_blok"),
                            rs.getString("jenis_sampah"));

                    PengurusBlok pelapor = new PengurusBlok(
                            rs.getString("id_pengguna"),
                            rs.getString("nama"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("id_blok_tanggung_jawab"));

                    Timestamp ts = rs.getTimestamp("tanggal_laporan");
                    LocalDateTime tanggal = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();

                    LaporanKapasitas laporan = new LaporanKapasitas(
                            rs.getString("id_laporan"),
                            lokasi,
                            pelapor,
                            rs.getInt("kapasitas"),
                            tanggal,
                            rs.getString("catatan"));

                    if ("DIPERIKSA".equalsIgnoreCase(rs.getString("status"))) {
                        laporan.tandaiDiperiksa();
                    }

                    daftar.add(laporan);
                }
            }
        }
        return daftar;
    }

    @Override
    public List<LaporanKapasitas> findLatestByLocation() throws SQLException {
        List<LaporanKapasitas> daftar = new ArrayList<>();
        String sql = "SELECT l.id_laporan, l.kapasitas, l.catatan, l.tanggal_laporan, l.status, "
                + "lok.id_lokasi, lok.nama_blok, lok.jenis_sampah, "
                + "u.id_pengguna, u.nama, u.username, u.password, u.id_blok_tanggung_jawab "
                + "FROM laporan_kapasitas l "
                + "JOIN lokasi_penampungan lok ON l.id_lokasi = lok.id_lokasi "
                + "JOIN pengguna u ON l.id_pelapor = u.id_pengguna "
                + "WHERE NOT EXISTS ("
                + "SELECT 1 FROM laporan_kapasitas newer "
                + "WHERE newer.id_lokasi = l.id_lokasi "
                + "AND (newer.tanggal_laporan > l.tanggal_laporan "
                + "OR (newer.tanggal_laporan = l.tanggal_laporan "
                + "AND newer.id_laporan > l.id_laporan))) "
                + "ORDER BY lok.id_lokasi ASC, l.tanggal_laporan DESC, l.id_laporan DESC";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapLaporan(rs));
            }
        }
        return daftar;
    }

    @Override
    public void markReviewed(String idLaporan) throws SQLException {
        if (idLaporan == null || idLaporan.isBlank()) {
            throw new IllegalArgumentException("ID laporan wajib diisi.");
        }
        String sql = "UPDATE laporan_kapasitas SET status = 'DIPERIKSA' WHERE id_laporan = ?";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idLaporan.trim());
            if (ps.executeUpdate() == 0) {
                try (PreparedStatement check = conn.prepareStatement(
                        "SELECT 1 FROM laporan_kapasitas WHERE id_laporan = ?")) {
                    check.setString(1, idLaporan.trim());
                    try (ResultSet rs = check.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Laporan tidak ditemukan: " + idLaporan);
                        }
                    }
                }
            }
        }
    }

    @Override
    public List<LaporanKapasitas> findHistory(LocalDateTime from, LocalDateTime until, String idLokasi) throws SQLException {
        if (from != null && until != null && from.isAfter(until)) {
            throw new IllegalArgumentException("Tanggal awal tidak boleh melewati tanggal akhir.");
        }
        List<LaporanKapasitas> daftar = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT l.id_laporan, l.kapasitas, l.catatan, "
                + "l.tanggal_laporan, l.status, lok.id_lokasi, lok.nama_blok, lok.jenis_sampah, "
                + "u.id_pengguna, u.nama, u.username, u.password, u.id_blok_tanggung_jawab "
                + "FROM laporan_kapasitas l "
                + "JOIN lokasi_penampungan lok ON l.id_lokasi = lok.id_lokasi "
                + "JOIN pengguna u ON l.id_pelapor = u.id_pengguna WHERE 1 = 1");
        if (from != null) sql.append(" AND l.tanggal_laporan >= ?");
        if (until != null) sql.append(" AND l.tanggal_laporan <= ?");
        if (idLokasi != null && !idLokasi.isBlank()) sql.append(" AND l.id_lokasi = ?");
        sql.append(" ORDER BY l.tanggal_laporan DESC, l.id_laporan DESC");

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int parameter = 1;
            if (from != null) ps.setTimestamp(parameter++, Timestamp.valueOf(from));
            if (until != null) ps.setTimestamp(parameter++, Timestamp.valueOf(until));
            if (idLokasi != null && !idLokasi.isBlank()) ps.setString(parameter, idLokasi.trim());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mapLaporan(rs));
                }
            }
        }
        return daftar;
    }

    private LaporanKapasitas mapLaporan(ResultSet rs) throws SQLException {
        LokasiPenampungan lokasi = new LokasiPenampungan(
                rs.getString("id_lokasi"),
                rs.getString("nama_blok"),
                rs.getString("jenis_sampah"));
        PengurusBlok pelapor = new PengurusBlok(
                rs.getString("id_pengguna"),
                rs.getString("nama"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("id_blok_tanggung_jawab"));
        Timestamp ts = rs.getTimestamp("tanggal_laporan");
        LocalDateTime tanggal = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
        LaporanKapasitas laporan = new LaporanKapasitas(
                rs.getString("id_laporan"),
                lokasi,
                pelapor,
                rs.getInt("kapasitas"),
                tanggal,
                rs.getString("catatan"));
        if ("DIPERIKSA".equalsIgnoreCase(rs.getString("status"))) {
            laporan.tandaiDiperiksa();
        }
        return laporan;
    }
}