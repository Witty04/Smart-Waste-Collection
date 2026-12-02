package smartwaste.model;

public enum Prioritas {
    TINGGI("Tinggi"), SEDANG("Sedang"), RENDAH("Rendah");

    private final String label;
    Prioritas(String label) { this.label = label; }
    public String getLabel() { return label; }
}
