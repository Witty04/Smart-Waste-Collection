package smartwaste.model;

import java.time.LocalDateTime;
import smartwaste.service.DataStore;
import javax.swing.SwingUtilities;
import smartwaste.ui.pengurus.PengurusFrame;

public class PengurusBlok extends Pengguna {
    private String idBlokTanggungJawab;   // = idLokasi milik pengurus ini

    public PengurusBlok(String id, String nama, String username, String password,
                        String idBlokTanggungJawab) {
        super(id, nama, username, password);
        this.idBlokTanggungJawab = idBlokTanggungJawab;
    }

    public String getIdBlokTanggungJawab() { return idBlokTanggungJawab; }

    @Override
    public String getRole() { return "PENGURUS"; }

    @Override
    public void tampilkanDashboard() {
        SwingUtilities.invokeLater(() -> new PengurusFrame(this).setVisible(true));
    }

    public LaporanKapasitas kirimLaporan(LokasiPenampungan lokasi, int kapasitas) {
        if (lokasi == null || !lokasi.getIdLokasi().equals(idBlokTanggungJawab))
            throw new IllegalStateException("Anda hanya boleh melapor untuk blok Anda sendiri.");

        DataStore ds = DataStore.getInstance();
        LaporanKapasitas laporan = new LaporanKapasitas(
                ds.idLaporanBaru(), lokasi, this, kapasitas, LocalDateTime.now());
        ds.getDaftarLaporan().add(laporan);
        return laporan;
    }
}
