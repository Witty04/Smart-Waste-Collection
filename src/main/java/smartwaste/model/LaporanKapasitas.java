package smartwaste.model;

import java.time.LocalDateTime;

public class LaporanKapasitas {
    private String idLaporan;
    private LokasiPenampungan lokasi;
    private PengurusBlok pelapor;
    private int kapasitas;               // 0 - 100 (persen)
    private LocalDateTime tanggalLaporan;
    private StatusLaporan status;
    private final String catatan;

    public LaporanKapasitas(String idLaporan, LokasiPenampungan lokasi, PengurusBlok pelapor,
                            int kapasitas, LocalDateTime tanggalLaporan) {
        this(idLaporan, lokasi, pelapor, kapasitas, tanggalLaporan, null);
    }

    public LaporanKapasitas(String idLaporan, LokasiPenampungan lokasi, PengurusBlok pelapor,
                            int kapasitas, LocalDateTime tanggalLaporan, String catatan) {
        this.catatan = catatan;
        this.idLaporan = idLaporan;
        this.lokasi = lokasi;
        this.pelapor = pelapor;
        this.kapasitas = kapasitas;
        this.tanggalLaporan = tanggalLaporan;
        this.status = StatusLaporan.TERKIRIM;
        validasiLaporan();
    }

    /** Aturan bisnis: laporan harus punya lokasi dan kapasitas 0-100. */
    public void validasiLaporan() {
        if (lokasi == null)
            throw new IllegalArgumentException("Lokasi wajib dipilih.");
        if (kapasitas < 0 || kapasitas > 100)
            throw new IllegalArgumentException("Kapasitas harus 0-100.");
    }

    public void tandaiDiperiksa() { this.status = StatusLaporan.DIPERIKSA; }

    public String getIdLaporan() { return idLaporan; }
    public LokasiPenampungan getLokasi() { return lokasi; }
    public PengurusBlok getPelapor() { return pelapor; }
    public int getKapasitas() { return kapasitas; }
    public LocalDateTime getTanggalLaporan() { return tanggalLaporan; }
    public String getCatatan() { return catatan; }
    public StatusLaporan getStatus() { return status; }
}
