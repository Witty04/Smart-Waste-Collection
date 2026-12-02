package smartwaste.dao.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import smartwaste.config.DatabaseConnection;
import smartwaste.dao.LokasiDAO;
import smartwaste.model.LokasiPenampungan;

public final class MysqlLokasiDAO implements LokasiDAO {

    public String generateNextId() throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(id_lokasi, 2) AS UNSIGNED)) AS max_no "
                + "FROM lokasi_penampungan WHERE id_lokasi REGEXP '^L[0-9]+$'";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int next = 1;
            if (rs.next()) {
                next = rs.getInt("max_no") + 1;
            }
            return String.format("L%02d", next);
        }
    }

    @Override
    public List<LokasiPenampungan> findAll() throws SQLException {
        List<LokasiPenampungan> daftar = new ArrayList<>();
        String sql = "SELECT id_lokasi, nama_blok, jenis_sampah "
                + "FROM lokasi_penampungan ORDER BY id_lokasi ASC";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new LokasiPenampungan(
                        rs.getString("id_lokasi"),
                        rs.getString("nama_blok"),
                        rs.getString("jenis_sampah")
                ));
            }
        }
        return daftar;
    }

    @Override
    public void insert(LokasiPenampungan lokasi) throws SQLException {
        if (lokasi == null) {
            throw new IllegalArgumentException("Data lokasi tidak boleh kosong.");
        }
        String namaBlok = lokasi.getNamaBlok() == null ? "" : lokasi.getNamaBlok().trim();
        String jenisSampah = lokasi.getJenisSampah() == null ? "" : lokasi.getJenisSampah().trim();
        if (namaBlok.isEmpty() || jenisSampah.isEmpty()) {
            throw new IllegalArgumentException("Nama blok dan jenis sampah wajib diisi.");
        }

        String idLokasi = (lokasi.getIdLokasi() == null || lokasi.getIdLokasi().isBlank())
                ? generateNextId()
                : lokasi.getIdLokasi().trim();

        String sql = "INSERT INTO lokasi_penampungan (id_lokasi, nama_blok, jenis_sampah) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idLokasi);
            ps.setString(2, namaBlok);
            ps.setString(3, jenisSampah);
            ps.executeUpdate();
        }
    }

    @Override
    public void update(LokasiPenampungan lokasi) throws SQLException {
        if (lokasi == null || lokasi.getIdLokasi() == null || lokasi.getIdLokasi().isBlank()) {
            throw new IllegalArgumentException("ID lokasi wajib diisi untuk pembaruan.");
        }
        String namaBlok = lokasi.getNamaBlok() == null ? "" : lokasi.getNamaBlok().trim();
        String jenisSampah = lokasi.getJenisSampah() == null ? "" : lokasi.getJenisSampah().trim();
        if (namaBlok.isEmpty() || jenisSampah.isEmpty()) {
            throw new IllegalArgumentException("Nama blok dan jenis sampah wajib diisi.");
        }

        String sql = "UPDATE lokasi_penampungan SET nama_blok = ?, jenis_sampah = ? WHERE id_lokasi = ?";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaBlok);
            ps.setString(2, jenisSampah);
            ps.setString(3, lokasi.getIdLokasi().trim());

            if (ps.executeUpdate() == 0) {
                throw new SQLException("Data lokasi tidak ditemukan: " + lokasi.getIdLokasi());
            }
        }
    }

    @Override
    public void delete(String idLokasi) throws SQLException {
        if (idLokasi == null || idLokasi.isBlank()) {
            throw new IllegalArgumentException("ID lokasi wajib diisi.");
        }
        String id = idLokasi.trim();

        String cekPengurus = "SELECT COUNT(*) FROM pengguna WHERE id_blok_tanggung_jawab = ?";
        String cekLaporan = "SELECT COUNT(*) FROM laporan_kapasitas WHERE id_lokasi = ?";
        String cekPenugasan = "SELECT COUNT(*) FROM penugasan_pengangkutan WHERE id_lokasi = ?";
        String sqlDelete = "DELETE FROM lokasi_penampungan WHERE id_lokasi = ?";

        try (Connection conn = DatabaseConnection.open()) {
            if (hitungReferensi(conn, cekPengurus, id) > 0) {
                throw new SQLException("Lokasi tidak dapat dihapus karena masih memiliki pengurus blok.");
            }
            if (hitungReferensi(conn, cekLaporan, id) > 0) {
                throw new SQLException("Lokasi tidak dapat dihapus karena sudah memiliki riwayat laporan.");
            }
            if (hitungReferensi(conn, cekPenugasan, id) > 0) {
                throw new SQLException("Lokasi tidak dapat dihapus karena sudah tercatat pada penugasan.");
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlDelete)) {
                ps.setString(1, id);
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("Data lokasi tidak ditemukan: " + id);
                }
            }
        }
    }

    public Map<String, String> findPenanggungJawabByLokasi() throws SQLException {
        Map<String, String> map = new HashMap<>();
        String sql = "SELECT id_blok_tanggung_jawab, username FROM pengguna "
                + "WHERE role = 'PENGURUS' AND id_blok_tanggung_jawab IS NOT NULL";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("id_blok_tanggung_jawab"), rs.getString("username"));
            }
        }
        return map;
    }

    public void aturPenanggungJawab(String idLokasi, String usernamePengurus) throws SQLException {
        String id = idLokasi.trim();
        try (Connection conn = DatabaseConnection.open()) {
            if (usernamePengurus == null || usernamePengurus.isBlank() || "—".equals(usernamePengurus.trim())) {
                String clearSql = "UPDATE pengguna SET id_blok_tanggung_jawab = NULL "
                        + "WHERE id_blok_tanggung_jawab = ? AND role = 'PENGURUS'";
                try (PreparedStatement ps = conn.prepareStatement(clearSql)) {
                    ps.setString(1, id);
                    ps.executeUpdate();
                }
                return;
            }

            String uname = usernamePengurus.trim();
            String cekUser = "SELECT id_pengguna FROM pengguna WHERE username = ? AND role = 'PENGURUS'";
            try (PreparedStatement psCek = conn.prepareStatement(cekUser)) {
                psCek.setString(1, uname);
                try (ResultSet rs = psCek.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Username pengurus '" + uname + "' tidak ditemukan atau bukan role PENGURUS.");
                    }
                }
            }

            String clearOld = "UPDATE pengguna SET id_blok_tanggung_jawab = NULL "
                    + "WHERE id_blok_tanggung_jawab = ? AND role = 'PENGURUS'";
            try (PreparedStatement psClear = conn.prepareStatement(clearOld)) {
                psClear.setString(1, id);
                psClear.executeUpdate();
            }

            String assignNew = "UPDATE pengguna SET id_blok_tanggung_jawab = ? "
                    + "WHERE username = ? AND role = 'PENGURUS'";
            try (PreparedStatement psAssign = conn.prepareStatement(assignNew)) {
                psAssign.setString(1, id);
                psAssign.setString(2, uname);
                psAssign.executeUpdate();
            }
        }
    }

    private int hitungReferensi(Connection conn, String sql, String id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}