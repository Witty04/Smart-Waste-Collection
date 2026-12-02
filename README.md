# Smart Waste Collection System

Starter UAS PBO D04 untuk tiga anggota. Gunakan JDK 17+ dan Maven. Buka folder yang berisi pom.xml di IDE atau jalankan:

```powershell
mvn compile exec:java
```

Tampilan Swing dan navigasi dapat dicoba dengan data demo dalam memori. Akun demo: admin01, bloka01–blokd01, petugas1–petugas3. Kata sandi semua akun demo: 123.

## MySQL lokal

1. Jalankan MySQL. Di Workbench, buka dan jalankan database/schema.sql, lalu database/seed_dummy.sql pada koneksi yang sama. Di phpMyAdmin (XAMPP/Laragon), impor kedua berkas dengan urutan yang sama. Seed ditujukan untuk database baru.
2. Salin src/main/resources/db.properties.example menjadi db.properties di folder yang sama. Isi URL, username, dan password sesuai server lokal. File lokal diabaikan Git.
3. DatabaseConnection menyediakan koneksi JDBC. Integrasi login, pembacaan data, dan mutasi MySQL dikerjakan oleh anggota pada TODO.

## GitHub

Ekstrak ZIP dan buka folder smart-waste-collection. Buat repo GitHub kosong, ganti USERNAME, lalu jalankan:

```powershell
git init -b main
git add .
git status --short
git commit -m "Tambahkan starter Smart Waste Collection"
git remote add origin https://github.com/USERNAME/smart-waste-collection.git
git push -u origin main
```

Undang dua anggota via Settings → Collaborators. Masing-masing buat branch dari main, push, lalu ajukan pull request ke main. Lihat [pembagian tugas](docs/PEMBAGIAN_TUGAS.md). Console demo lama dapat dijalankan lewat kelas smartwaste.ConsoleDemo.
