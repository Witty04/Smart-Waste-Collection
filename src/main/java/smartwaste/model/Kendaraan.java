package smartwaste.model;

public class Kendaraan {
    private String idKendaraan;
    private String nama;
    private String plat;
    private double kapasitasAngkut;      // m3
    private boolean tersedia = true;

    public Kendaraan(String idKendaraan, String nama, String plat, double kapasitasAngkut) {
        this.idKendaraan = idKendaraan;
        this.nama = nama;
        this.plat = plat;
        this.kapasitasAngkut = kapasitasAngkut;
    }

    public String getIdKendaraan() { return idKendaraan; }
    public String getNama() { return nama; }
    public String getPlat() { return plat; }
    public double getKapasitasAngkut() { return kapasitasAngkut; }
    public void setNama(String nama) { this.nama = nama; }
    public void setPlat(String plat) { this.plat = plat; }
    public void setKapasitasAngkut(double kapasitasAngkut) {
        if (!Double.isFinite(kapasitasAngkut) || kapasitasAngkut <= 0) {
            throw new IllegalArgumentException("Kapasitas angkut harus lebih besar dari nol.");
        }
        this.kapasitasAngkut = kapasitasAngkut;
    }

    public boolean isTersedia() { return tersedia; }
    public void setTersedia(boolean tersedia) { this.tersedia = tersedia; }

    public String tampilkanInfo() {
        return nama + " (" + plat + ", " + kapasitasAngkut + " m3) - "
                + (tersedia ? "Tersedia" : "Dipakai");
    }

    @Override
    public String toString() { return nama; }
}
