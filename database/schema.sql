CREATE DATABASE IF NOT EXISTS smartwaste_db CHARACTER SET utf8mb4;
USE smartwaste_db;

CREATE TABLE IF NOT EXISTS lokasi_penampungan (
  id_lokasi VARCHAR(16) PRIMARY KEY,
  nama_blok VARCHAR(100) NOT NULL,
  jenis_sampah VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS pengguna (
  id_pengguna VARCHAR(16) PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role ENUM('ADMIN','PENGURUS','PETUGAS') NOT NULL,
  id_blok_tanggung_jawab VARCHAR(16),
  id_petugas VARCHAR(16) UNIQUE,
  tersedia BOOLEAN NOT NULL DEFAULT TRUE,
  FOREIGN KEY (id_blok_tanggung_jawab) REFERENCES lokasi_penampungan(id_lokasi)
);

CREATE TABLE IF NOT EXISTS kendaraan (
  id_kendaraan VARCHAR(16) PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  plat VARCHAR(16) NOT NULL UNIQUE,
  kapasitas_angkut DOUBLE NOT NULL CHECK (kapasitas_angkut > 0),
  tersedia BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS laporan_kapasitas (
  id_laporan VARCHAR(16) PRIMARY KEY,
  id_lokasi VARCHAR(16) NOT NULL,
  id_pelapor VARCHAR(16) NOT NULL,
  kapasitas INT NOT NULL CHECK (kapasitas BETWEEN 0 AND 100),
  catatan TEXT,
  tanggal_laporan DATETIME NOT NULL,
  status ENUM('TERKIRIM','DIPERIKSA') NOT NULL DEFAULT 'TERKIRIM',
  FOREIGN KEY (id_lokasi) REFERENCES lokasi_penampungan(id_lokasi),
  FOREIGN KEY (id_pelapor) REFERENCES pengguna(id_pengguna)
);

CREATE TABLE IF NOT EXISTS penugasan_pengangkutan (
  id_penugasan VARCHAR(16) PRIMARY KEY,
  id_lokasi VARCHAR(16) NOT NULL,
  id_petugas VARCHAR(16) NOT NULL,
  id_kendaraan VARCHAR(16) NOT NULL,
  jadwal DATETIME NOT NULL,
  status ENUM('DITUGASKAN','OTW','BERLANGSUNG','SELESAI') NOT NULL DEFAULT 'DITUGASKAN',
  waktu_selesai DATETIME,
  FOREIGN KEY (id_lokasi) REFERENCES lokasi_penampungan(id_lokasi),
  FOREIGN KEY (id_petugas) REFERENCES pengguna(id_pengguna),
  FOREIGN KEY (id_kendaraan) REFERENCES kendaraan(id_kendaraan)
);
