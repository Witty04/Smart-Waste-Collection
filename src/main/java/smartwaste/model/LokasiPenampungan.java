package smartwaste.model;

public class LokasiPenampungan {
    private String idLokasi;
    private String namaBlok;
    private String jenisSampah;

    public LokasiPenampungan(String idLokasi, String namaBlok, String jenisSampah) {
        this.idLokasi = idLokasi;
        this.namaBlok = namaBlok;
        this.jenisSampah = jenisSampah;
    }

    public String getIdLokasi() { return idLokasi; }
    public String getNamaBlok() { return namaBlok; }
    public String getJenisSampah() { return jenisSampah; }

    public void ubahDataLokasi(String namaBlok, String jenisSampah) {
        this.namaBlok = namaBlok;
        this.jenisSampah = jenisSampah;
    }

    @Override
    public String toString() { return namaBlok; }   // agar tampil rapi di JComboBox
}
