package smartwaste.dao;

import java.sql.SQLException;
import java.util.List;
import smartwaste.model.LokasiPenampungan;

public interface LokasiDAO {
    List<LokasiPenampungan> findAll() throws SQLException;

    void insert(LokasiPenampungan lokasi) throws SQLException;

    void update(LokasiPenampungan lokasi) throws SQLException;

    void delete(String idLokasi) throws SQLException;
}
