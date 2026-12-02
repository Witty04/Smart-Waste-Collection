package smartwaste.model;

/** Kelas abstrak: induk dari Admin, PengurusBlok, dan Petugas. */
public abstract class Pengguna {
    private String id;
    private String nama;
    private String username;
    private String password;

    public Pengguna(String id, String nama, String username, String password) {
        this.id = id;
        this.nama = nama;
        this.username = username;
        this.password = password;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    /** Dipanggil AuthService: true jika username dan password cocok. */
    public boolean login(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    public void logout() {
        System.out.println(nama + " keluar dari sistem.");
    }

    public abstract String getRole();

    /** Polymorphism: tiap peran membuka dashboard yang berbeda. */
    public abstract void tampilkanDashboard();
}
