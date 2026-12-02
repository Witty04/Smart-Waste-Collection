# Pembagian tugas

| Anggota | Branch | File dan pekerjaan |
|---|---|---|
| 1 | feature/auth-pengurus | DatabaseConnection, AuthService, LoginFrame, PenggunaDAO (login), LaporanDAO (kirim dan daftar pribadi), PengurusFrame (validasi, akses blok, refresh) |
| 2 | feature/admin-dashboard-data | DashboardPanel, DataPanel, LokasiDAO, KendaraanDAO, PenggunaDAO (CRUD Petugas), pemeriksaan laporan, KPI, rekomendasi dan pencarian |
| 3 | feature/penugasan-petugas-riwayat | PenugasanPanel, PetugasFrame, RiwayatPanel, PenugasanDAO, filter tanggal/blok dan sinkronisasi ketersediaan |

Anggota 1 dan 2 menyepakati kontrak PenggunaDAO sebelum mulai. Anggota 2 dan 3 menyepakati data lokasi yang diteruskan dari Dashboard ke Penugasan. Cari TODO dengan tag masing-masing. Buat branch dari main, commit per perubahan, push branch, dan minta review melalui PR ke main.

## Skenario pengujian setelah integrasi

- [ ] Login valid membuka layar yang sesuai dengan tiap peran.
- [ ] Login salah menampilkan pesan.
- [ ] Laporan dengan kapasitas 0 dan 100 diterima.
- [ ] Kapasitas di luar 0–100 ditolak.
- [ ] Pengurus hanya dapat mengirim untuk blok tanggung jawabnya.
- [ ] Dashboard mengurutkan prioritas dengan batas 60 dan 90.
- [ ] Lokasi, petugas, dan kendaraan bisa ditambah, dicari, diubah, dan dihapus saat aman.
- [ ] Penugasan menolak petugas atau kendaraan yang sedang tidak tersedia.
- [ ] Petugas hanya melihat tugas sendiri, mengikuti urutan status, dan melepas sumber daya saat tugas selesai serta tidak ada tugas aktif lain.
- [ ] Filter tanggal dan blok konsisten untuk kedua tab riwayat.
