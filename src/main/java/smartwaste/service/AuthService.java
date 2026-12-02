package smartwaste.service;

import smartwaste.model.Pengguna;

/** "Satpam": mencocokkan username/password dan mengembalikan objek akun (null jika gagal). */
public class AuthService {
    public Pengguna login(String username, String password) {
        // TODO [ANGGOTA 1]: Gunakan PenggunaDAO dan tangani kegagalan koneksi.
        for (Pengguna p : DataStore.getInstance().getDaftarPengguna())
            if (p.login(username, password)) return p;
        return null;
    }
}
