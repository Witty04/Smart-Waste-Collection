package smartwaste;

import java.time.LocalDateTime;
import smartwaste.model.*;
import smartwaste.service.*;

/** Uji alur tanpa GUI. Nanti diganti dengan: new LoginFrame().setVisible(true); */
public class ConsoleDemo {
    public static void main(String[] args) {
        AuthService auth = new AuthService();
        DataStore ds = DataStore.getInstance();
        PrioritasPengangkutan aturan = new PrioritasPengangkutan();

        System.out.println("=== 1. Login gagal ===");
        System.out.println(auth.login("admin01", "salah") == null ? "Username atau password salah" : "?");

        System.out.println("\n=== 2. Pengurus Blok C login & kirim laporan ===");
        PengurusBlok pengurus = (PengurusBlok) auth.login("blokc01", "123");
        System.out.println(pengurus.getRole() + ": " + pengurus.getNama());
        try {
            pengurus.kirimLaporan(ds.cariLokasi("L03"), 150);
        } catch (IllegalArgumentException e) {
            System.out.println("Validasi: " + e.getMessage());
        }
        try {
            pengurus.kirimLaporan(ds.cariLokasi("L01"), 50);
        } catch (IllegalStateException e) {
            System.out.println("Aturan bisnis: " + e.getMessage());
        }
        LaporanKapasitas lp = pengurus.kirimLaporan(ds.cariLokasi("L03"), 95);
        System.out.println("Laporan " + lp.getIdLaporan() + " terkirim (" + lp.getKapasitas() + "%)");

        System.out.println("\n=== 3. Admin login, lihat prioritas ===");
        Admin admin = (Admin) auth.login("admin01", "123");
        System.out.println(admin.getRole() + ": " + admin.getNama());
        for (LaporanKapasitas l : admin.lihatRekomendasi())
            System.out.printf("%-8s %3d%%  %s  [%s]%n", l.getLokasi().getNamaBlok(), l.getKapasitas(),
                    aturan.hitungPrioritas(l.getKapasitas()).getLabel(), l.getStatus().getLabel());
        admin.periksaLaporan(lp);

        System.out.println("\n=== 4. Admin membuat penugasan Blok C ===");
        Petugas petugas = ds.getPetugasTersedia().get(0);
        Kendaraan truk = ds.getKendaraanTersedia().get(0);
        PenugasanPengangkutan tugas = admin.buatPenugasan(
                ds.cariLokasi("L03"), petugas, truk, LocalDateTime.now().plusHours(1));
        System.out.println(tugas.getIdPenugasan() + " -> " + petugas.getNama() + ", " + truk.tampilkanInfo());

        System.out.println("\n=== 5. Petugas login & ubah status ===");
        Petugas p = (Petugas) auth.login(petugas.getUsername(), "123");
        System.out.println(p.getRole() + ": " + p.getNama());
        while (tugas.getStatus() != StatusPenugasan.SELESAI) {
            p.ubahStatus(tugas);
            System.out.println("Status: " + tugas.getStatus().getLabel());
        }
        System.out.println(truk.tampilkanInfo());
    }
}

