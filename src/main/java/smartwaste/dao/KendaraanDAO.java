package smartwaste.dao;

import java.sql.SQLException;
import java.util.List;
import smartwaste.model.Kendaraan;

public interface KendaraanDAO {
    List<Kendaraan> findAll() throws SQLException;

    void insert(Kendaraan kendaraan) throws SQLException;

    void update(Kendaraan kendaraan) throws SQLException;

    void delete(String idKendaraan) throws SQLException;
}
