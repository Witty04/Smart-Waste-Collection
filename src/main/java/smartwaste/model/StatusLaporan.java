package smartwaste.model;

public enum StatusLaporan {
    TERKIRIM("Terkirim"), DIPERIKSA("Diperiksa");

    private final String label;
    StatusLaporan(String label) { this.label = label; }
    public String getLabel() { return label; }
}
