package smartwaste.model;

public enum StatusPenugasan {
    DITUGASKAN("Ditugaskan"),
    OTW("Menuju Lokasi (OTW)"),
    BERLANGSUNG("Berlangsung"),
    SELESAI("Selesai");

    private final String label;
    StatusPenugasan(String label) { this.label = label; }
    public String getLabel() { return label; }

    /** Urutan: Ditugaskan -> OTW -> Berlangsung -> Selesai */
    public StatusPenugasan berikutnya() {
        if (this == SELESAI) return this;
        return values()[ordinal() + 1];
    }
}
