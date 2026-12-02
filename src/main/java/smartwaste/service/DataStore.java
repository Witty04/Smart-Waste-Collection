package smartwaste.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import smartwaste.model.*;

/** Penyimpanan data sementara (di memori). Satu objek dipakai bersama (Singleton). */
public class DataStore {
    private static DataStore instance;

    private ArrayList<Pengguna> daftarPengguna = new ArrayList<>();
    private ArrayList<LokasiPenampungan> daftarLokasi = new ArrayList<>();
    private ArrayList<LaporanKapasitas> daftarLaporan = new ArrayList<>();
    private ArrayList<Kendaraan> daftarKendaraan = new ArrayList<>();
    private ArrayList<PenugasanPengangkutan> daftarPenugasan = new ArrayList<>();
    private int noLaporan = 0;
    private int noPenugasan = 0;

    public static DataStore getInstance() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    private DataStore() { isiDataAwal(); }

    public ArrayList<Pengguna> getDaftarPengguna() { return daftarPengguna; }
    public ArrayList<LokasiPenampungan> getDaftarLokasi() { return daftarLokasi; }
    public ArrayList<LaporanKapasitas> getDaftarLaporan() { return daftarLaporan; }
    public ArrayList<Kendaraan> getDaftarKendaraan() { return daftarKendaraan; }
    public ArrayList<PenugasanPengangkutan> getDaftarPenugasan() { return daftarPenugasan; }

    public String idLaporanBaru() { return String.format("LP%03d", ++noLaporan); }
    public String idPenugasanBaru() { return String.format("TG%03d", ++noPenugasan); }

    public LokasiPenampungan cariLokasi(String idLokasi) {
        for (LokasiPenampungan l : daftarLokasi)
            if (l.getIdLokasi().equals(idLokasi)) return l;
        return null;
    }

    public LaporanKapasitas getLaporanTerbaru(LokasiPenampungan lokasi) {
        LaporanKapasitas terbaru = null;
        for (LaporanKapasitas lp : daftarLaporan) {
            if (lp.getLokasi() == lokasi &&
                (terbaru == null || lp.getTanggalLaporan().isAfter(terbaru.getTanggalLaporan())))
                terbaru = lp;
        }
        return terbaru;
    }

    public ArrayList<LaporanKapasitas> getLaporanTerbaruSemua() {
        ArrayList<LaporanKapasitas> hasil = new ArrayList<>();
        for (LokasiPenampungan l : daftarLokasi) {
            LaporanKapasitas lp = getLaporanTerbaru(l);
            if (lp != null) hasil.add(lp);
        }
        return hasil;
    }

    public ArrayList<Petugas> getPetugasTersedia() {
        ArrayList<Petugas> hasil = new ArrayList<>();
        for (Pengguna p : daftarPengguna)
            if (p instanceof Petugas && ((Petugas) p).isTersedia()) hasil.add((Petugas) p);
        return hasil;
    }

    public ArrayList<Kendaraan> getKendaraanTersedia() {
        ArrayList<Kendaraan> hasil = new ArrayList<>();
        for (Kendaraan k : daftarKendaraan) if (k.isTersedia()) hasil.add(k);
        return hasil;
    }

    public ArrayList<PenugasanPengangkutan> getPenugasanPetugas(Petugas petugas) {
        ArrayList<PenugasanPengangkutan> hasil = new ArrayList<>();
        for (PenugasanPengangkutan t : daftarPenugasan)
            if (t.getPetugas() == petugas) hasil.add(t);
        return hasil;
    }

    public void sinkronkanKetersediaanSumberDaya() {
        for (Pengguna pengguna : daftarPengguna) {
            if (pengguna instanceof Petugas petugas) {
                boolean memilikiTugasAktif = daftarPenugasan.stream()
                        .anyMatch(tugas -> tugas.getStatus() != StatusPenugasan.SELESAI
                                && tugas.getPetugas().getId().equals(petugas.getId()));
                petugas.setTersedia(!memilikiTugasAktif);
            }
        }
        for (Kendaraan kendaraan : daftarKendaraan) {
            boolean sedangDigunakan = daftarPenugasan.stream()
                    .anyMatch(tugas -> tugas.getStatus() != StatusPenugasan.SELESAI
                            && tugas.getKendaraan().getIdKendaraan().equals(kendaraan.getIdKendaraan()));
            kendaraan.setTersedia(!sedangDigunakan);
        }
    }

    /** Data contoh sesuai simulasi di dokumen (A 30%, B 80%, C 95%, D 60%). */
    private void isiDataAwal() {
        LokasiPenampungan a = new LokasiPenampungan("L01", "Blok A", "Campuran");
        LokasiPenampungan b = new LokasiPenampungan("L02", "Blok B", "Campuran");
        LokasiPenampungan c = new LokasiPenampungan("L03", "Blok C", "Campuran");
        LokasiPenampungan d = new LokasiPenampungan("L04", "Blok D", "Campuran");
        daftarLokasi.add(a); daftarLokasi.add(b); daftarLokasi.add(c); daftarLokasi.add(d);

        PengurusBlok pa = new PengurusBlok("U02", "Pengurus A", "bloka01", "123", "L01");
        PengurusBlok pb = new PengurusBlok("U03", "Pengurus B", "blokb01", "123", "L02");
        PengurusBlok pc = new PengurusBlok("U04", "Pengurus C", "blokc01", "123", "L03");
        PengurusBlok pd = new PengurusBlok("U05", "Pengurus D", "blokd01", "123", "L04");

        daftarPengguna.add(new Admin("U01", "Admin Utama", "admin01", "123"));
        daftarPengguna.add(pa); daftarPengguna.add(pb); daftarPengguna.add(pc); daftarPengguna.add(pd);
        Petugas p1 = new Petugas("U06", "Petugas 1", "petugas1", "123", "P01");
        Petugas p2 = new Petugas("U07", "Petugas 2", "petugas2", "123", "P02");
        daftarPengguna.add(p1);
        daftarPengguna.add(p2);
        daftarPengguna.add(new Petugas("U08", "Petugas 3", "petugas3", "123", "P03"));

        daftarKendaraan.add(new Kendaraan("K01", "Truk 1", "D 1234 AB", 3));
        daftarKendaraan.add(new Kendaraan("K02", "Truk 2", "D 5678 CD", 2));

        LocalDateTime now = LocalDateTime.of(2026, 11, 30, 10, 0);
        daftarLaporan.add(new LaporanKapasitas(idLaporanBaru(), a, pa, 30, now.minusHours(4)));
        daftarLaporan.add(new LaporanKapasitas(idLaporanBaru(), b, pb, 80, now.minusHours(3)));
        daftarLaporan.add(new LaporanKapasitas(idLaporanBaru(), c, pc, 95, now.minusHours(2), "Perlu dijadwalkan"));
        daftarLaporan.add(new LaporanKapasitas(idLaporanBaru(), d, pd, 60, now.minusDays(1)));
        daftarLaporan.add(new LaporanKapasitas(idLaporanBaru(), c, pc, 70, now.minusDays(2)));
        daftarLaporan.add(new LaporanKapasitas(idLaporanBaru(), c, pc, 45, now.minusDays(5)));
        for (LaporanKapasitas laporan : daftarLaporan) {
            if (laporan.getKapasitas() <= 70) laporan.tandaiDiperiksa();
        }

        Kendaraan truk1 = daftarKendaraan.get(0);
        Kendaraan truk2 = daftarKendaraan.get(1);
        PenugasanPengangkutan aktif = new PenugasanPengangkutan(idPenugasanBaru(), b, p1, truk1, now.minusHours(2));
        aktif.ubahStatus();
        aktif.ubahStatus();
        daftarPenugasan.add(aktif);
        daftarPenugasan.add(new PenugasanPengangkutan(idPenugasanBaru(), c, p1, truk1, now));
        daftarPenugasan.add(PenugasanPengangkutan.riwayatSelesai(idPenugasanBaru(), d, p2, truk2,
                now.minusDays(3), now.minusDays(3).plusMinutes(45)));
        daftarPenugasan.add(PenugasanPengangkutan.riwayatSelesai(idPenugasanBaru(), a, p2, truk2,
                now.minusDays(5), now.minusDays(5).plusHours(1)));
    }
}
