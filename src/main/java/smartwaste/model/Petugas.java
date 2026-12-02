package smartwaste.model;

import java.util.ArrayList;
import smartwaste.service.DataStore;
import javax.swing.SwingUtilities;
import smartwaste.ui.petugas.PetugasFrame;

public class Petugas extends Pengguna {
    private String idPetugas;
    private boolean tersedia = true;

    public Petugas(String id, String nama, String username, String password, String idPetugas) {
        super(id, nama, username, password);
        this.idPetugas = idPetugas;
    }

    public String getIdPetugas() { return idPetugas; }
    public boolean isTersedia() { return tersedia; }
    public void setTersedia(boolean tersedia) { this.tersedia = tersedia; }

    @Override
    public String getRole() { return "PETUGAS"; }

    @Override
    public void tampilkanDashboard() {
        SwingUtilities.invokeLater(() -> new PetugasFrame(this).setVisible(true));
    }

    /** Hanya tugas milik petugas ini. */
    public ArrayList<PenugasanPengangkutan> lihatTugas() {
        return DataStore.getInstance().getPenugasanPetugas(this);
    }

    public void ubahStatus(PenugasanPengangkutan tugas) {
        if (tugas.getPetugas() != this)
            throw new IllegalStateException("Ini bukan tugas Anda.");
        tugas.ubahStatus();
        DataStore.getInstance().sinkronkanKetersediaanSumberDaya();
    }

    @Override
    public String toString() { return getNama(); }
}
