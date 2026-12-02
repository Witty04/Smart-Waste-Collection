package smartwaste.model;

import java.time.LocalDateTime;

public class PenugasanPengangkutan {
    private String idPenugasan;
    private LokasiPenampungan lokasi;
    private Petugas petugas;
    private Kendaraan kendaraan;
    private LocalDateTime jadwal;
    private StatusPenugasan status;
    private LocalDateTime waktuSelesai;

    public PenugasanPengangkutan(String idPenugasan, LokasiPenampungan lokasi, Petugas petugas,
                                 Kendaraan kendaraan, LocalDateTime jadwal) {
        this(idPenugasan, lokasi, petugas, kendaraan, jadwal, StatusPenugasan.DITUGASKAN, null);
        petugas.setTersedia(false);
        kendaraan.setTersedia(false);
    }

    public static PenugasanPengangkutan riwayatSelesai(String id, LokasiPenampungan lokasi,
            Petugas petugas, Kendaraan kendaraan, LocalDateTime jadwal, LocalDateTime waktuSelesai) {
        return new PenugasanPengangkutan(id, lokasi, petugas, kendaraan, jadwal,
                StatusPenugasan.SELESAI, waktuSelesai);
    }

    private PenugasanPengangkutan(String idPenugasan, LokasiPenampungan lokasi, Petugas petugas,
            Kendaraan kendaraan, LocalDateTime jadwal, StatusPenugasan status, LocalDateTime waktuSelesai) {
        this.idPenugasan = idPenugasan;
        this.lokasi = lokasi;
        this.petugas = petugas;
        this.kendaraan = kendaraan;
        this.jadwal = jadwal;
        this.status = status;
        this.waktuSelesai = waktuSelesai;
    }

    /** Maju satu langkah. Saat SELESAI, petugas dan kendaraan dibebaskan lagi. */
    public void ubahStatus() {
        if (status == StatusPenugasan.SELESAI)
            throw new IllegalStateException("Penugasan sudah selesai.");
        status = status.berikutnya();
        if (status == StatusPenugasan.SELESAI) {
            waktuSelesai = LocalDateTime.now();
            petugas.setTersedia(true);
            kendaraan.setTersedia(true);
        }
    }

    public String getIdPenugasan() { return idPenugasan; }
    public LokasiPenampungan getLokasi() { return lokasi; }
    public Petugas getPetugas() { return petugas; }
    public Kendaraan getKendaraan() { return kendaraan; }
    public LocalDateTime getJadwal() { return jadwal; }
    public StatusPenugasan getStatus() { return status; }
    public LocalDateTime getWaktuSelesai() { return waktuSelesai; }
}
