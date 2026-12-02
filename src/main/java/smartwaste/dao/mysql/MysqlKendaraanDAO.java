package smartwaste.dao.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import smartwaste.config.DatabaseConnection;
import smartwaste.dao.KendaraanDAO;
import smartwaste.model.Kendaraan;

public final class MysqlKendaraanDAO implements KendaraanDAO {

    public String generateNextId() throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(id_kendaraan, 2) AS UNSIGNED)) AS max_no "
                + "FROM kendaraan WHERE id_kendaraan REGEXP '^K[0-9]+$'";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int next = 1;
            if (rs.next()) {
                next = rs.getInt("max_no") + 1;
            }
            return String.format("K%02d", next);
        }
    }

    @Override
    public List<Kendaraan> findAll() throws SQLException {
        List<Kendaraan> daftar = new ArrayList<>();
        String sql = "SELECT id_kendaraan, nama, plat, kapasitas_angkut, tersedia "
                + "FROM kendaraan ORDER BY id_kendaraan ASC";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Kendaraan k = new Kendaraan(
                        rs.getString("id_kendaraan"),
                        rs.getString("nama"),
                        rs.getString("plat"),
                        rs.getDouble("kapasitas_angkut")
                );
                k.setTersedia(rs.getBoolean("tersedia"));
                daftar.add(k);
            }
        }
        return daftar;
    }

    @Override
    public void insert(Kendaraan kendaraan) throws SQLException {
        if (kendaraan == null) {
            throw new IllegalArgumentException("Data kendaraan tidak boleh kosong.");
        }
        String nama = kendaraan.getNama() == null ? "" : kendaraan.getNama().trim();
        String plat = kendaraan.getPlat() == null ? "" : kendaraan.getPlat().trim().toUpperCase();
        if (nama.isEmpty() || plat.isEmpty()) {
            throw new IllegalArgumentException("Nama kendaraan dan nomor plat wajib diisi.");
        }
        if (!Double.isFinite(kendaraan.getKapasitasAngkut()) || kendaraan.getKapasitasAngkut() <= 0) {
            throw new IllegalArgumentException("Kapasitas angkut harus lebih besar dari 0.");
        }

        String idKendaraan = (kendaraan.getIdKendaraan() == null || kendaraan.getIdKendaraan().isBlank())
                ? generateNextId()
                : kendaraan.getIdKendaraan().trim();

        String sql = "INSERT INTO kendaraan (id_kendaraan, nama, plat, kapasitas_angkut, tersedia) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idKendaraan);
            ps.setString(2, nama);
            ps.setString(3, plat);
            ps.setDouble(4, kendaraan.getKapasitasAngkut());
            ps.setBoolean(5, kendaraan.isTersedia());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Nomor plat '" + plat + "' sudah terdaftar.", e);
        }
    }

    @Override
    public void update(Kendaraan kendaraan) throws SQLException {
        if (kendaraan == null || kendaraan.getIdKendaraan() == null || kendaraan.getIdKendaraan().isBlank()) {
            throw new IllegalArgumentException("ID kendaraan wajib diisi untuk pembaruan.");
        }
        String nama = kendaraan.getNama() == null ? "" : kendaraan.getNama().trim();
        String plat = kendaraan.getPlat() == null ? "" : kendaraan.getPlat().trim().toUpperCase();
        if (nama.isEmpty() || plat.isEmpty()) {
            throw new IllegalArgumentException("Nama kendaraan dan nomor plat wajib diisi.");
        }
        if (!Double.isFinite(kendaraan.getKapasitasAngkut()) || kendaraan.getKapasitasAngkut() <= 0) {
            throw new IllegalArgumentException("Kapasitas angkut harus lebih besar dari 0.");
        }

        String sql = "UPDATE kendaraan SET nama = ?, plat = ?, kapasitas_angkut = ?, tersedia = ? "
                + "WHERE id_kendaraan = ?";

        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, plat);
            ps.setDouble(3, kendaraan.getKapasitasAngkut());
            ps.setBoolean(4, kendaraan.isTersedia());
            ps.setString(5, kendaraan.getIdKendaraan().trim());

            if (ps.executeUpdate() == 0) {
                throw new SQLException("Data kendaraan tidak ditemukan: " + kendaraan.getIdKendaraan());
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Nomor plat '" + plat + "' sudah digunakan kendaraan lain.", e);
        }
    }

    @Override
    public void delete(String idKendaraan) throws SQLException {
        if (idKendaraan == null || idKendaraan.isBlank()) {
            throw new IllegalArgumentException("ID kendaraan wajib diisi.");
        }
        String id = idKendaraan.trim();

        String cekStatus = "SELECT tersedia FROM kendaraan WHERE id_kendaraan = ?";
        String cekPenugasan = "SELECT COUNT(*) FROM penugasan_pengangkutan WHERE id_kendaraan = ?";
        String sqlDelete = "DELETE FROM kendaraan WHERE id_kendaraan = ?";

        try (Connection conn = DatabaseConnection.open()) {
            try (PreparedStatement psStatus = conn.prepareStatement(cekStatus)) {
                psStatus.setString(1, id);
                try (ResultSet rs = psStatus.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Data kendaraan tidak ditemukan: " + id);
                    }
                    if (!rs.getBoolean("tersedia")) {
                        throw new SQLException("Kendaraan tidak dapat dihapus karena sedang dipakai bertugas.");
                    }
                }
            }

            try (PreparedStatement psRef = conn.prepareStatement(cekPenugasan)) {
                psRef.setString(1, id);
                try (ResultSet rs = psRef.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new SQLException("Kendaraan tidak dapat dihapus karena memiliki riwayat penugasan.");
                    }
                }
            }

            try (PreparedStatement psDel = conn.prepareStatement(sqlDelete)) {
                psDel.setString(1, id);
                psDel.executeUpdate();
            }
        }
    }
}