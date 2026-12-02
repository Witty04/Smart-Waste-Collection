package smartwaste.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import smartwaste.service.DataStore;
import javax.swing.SwingUtilities;
import smartwaste.ui.admin.AdminFrame;

public class Admin extends Pengguna {

    public Admin(String id, String nama, String username, String password) {
        super(id, nama, username, password);
    }

    @Override
    public String getRole() { return "ADMIN"; }

    @Override
    public void tampilkanDashboard() {
        SwingUtilities.invokeLater(() -> new AdminFrame(this).setVisible(true));
    }

    /** Daftar laporan terbaru tiap lokasi, kapasitas tertinggi di atas. */
    public ArrayList<LaporanKapasitas> lihatRekomendasi() {
        ArrayList<LaporanKapasitas> hasil = DataStore.getInstance().getLaporanTerbaruSemua();
        hasil.sort((a, b) -> b.getKapasitas() - a.getKapasitas());
        return hasil;
    }

    public void periksaLaporan(LaporanKapasitas laporan) {
        laporan.tandaiDiperiksa();
    }

    public PenugasanPengangkutan buatPenugasan(LokasiPenampungan lokasi, Petugas petugas,
                                               Kendaraan kendaraan, LocalDateTime jadwal) {
        if (lokasi == null || petugas == null || kendaraan == null || jadwal == null)
            throw new IllegalArgumentException("Semua isian penugasan wajib diisi.");
        if (!petugas.isTersedia())
            throw new IllegalStateException(petugas.getNama() + " sedang bertugas.");
        if (!kendaraan.isTersedia())
            throw new IllegalStateException(kendaraan.getNama() + " sedang dipakai.");

        DataStore ds = DataStore.getInstance();
        PenugasanPengangkutan p = new PenugasanPengangkutan(
                ds.idPenugasanBaru(), lokasi, petugas, kendaraan, jadwal);
        ds.getDaftarPenugasan().add(p);
        return p;
    }

    // kelolaData(): CRUD lewat DataStore, misalnya:
    public void tambahLokasi(LokasiPenampungan l) { DataStore.getInstance().getDaftarLokasi().add(l); }
    public void tambahKendaraan(Kendaraan k)      { DataStore.getInstance().getDaftarKendaraan().add(k); }
    public void tambahPengguna(Pengguna p)        { DataStore.getInstance().getDaftarPengguna().add(p); }
}
