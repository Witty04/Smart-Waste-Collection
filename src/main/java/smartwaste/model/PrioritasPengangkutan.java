package smartwaste.model;

/** Aturan rule-based: 90-100 = Tinggi, 60-89 = Sedang, di bawah 60 = Rendah. */
public class PrioritasPengangkutan {
    private int batasTinggi = 90;
    private int batasSedang = 60;

    public Prioritas hitungPrioritas(int kapasitas) {
        if (kapasitas >= batasTinggi) return Prioritas.TINGGI;
        if (kapasitas >= batasSedang) return Prioritas.SEDANG;
        return Prioritas.RENDAH;
    }
}
