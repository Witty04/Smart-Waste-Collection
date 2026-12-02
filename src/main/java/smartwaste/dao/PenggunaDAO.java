package smartwaste.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import smartwaste.model.*;

public interface PenggunaDAO {
    Optional<Pengguna> findByUsername(String username) throws SQLException;

    List<Petugas> findAllPetugas() throws SQLException;

    void insertPetugas(Petugas petugas, String password) throws SQLException;

    void updatePetugas(Petugas petugas, String password) throws SQLException;

    void deletePetugas(String idPengguna) throws SQLException;
}
