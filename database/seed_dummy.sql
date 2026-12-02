USE smartwaste_db;
START TRANSACTION;
INSERT INTO lokasi_penampungan VALUES
('L01','Blok A','Campuran'),('L02','Blok B','Campuran'),('L03','Blok C','Campuran'),('L04','Blok D','Campuran');

-- Akun khusus simulasi lokal.
INSERT INTO pengguna VALUES
('U01','Admin Utama','admin01','123','ADMIN',NULL,NULL,TRUE),
('U02','Pengurus A','bloka01','123','PENGURUS','L01',NULL,TRUE),
('U03','Pengurus B','blokb01','123','PENGURUS','L02',NULL,TRUE),
('U04','Pengurus C','blokc01','123','PENGURUS','L03',NULL,TRUE),
('U05','Pengurus D','blokd01','123','PENGURUS','L04',NULL,TRUE),
('U06','Petugas 1','petugas1','123','PETUGAS',NULL,'P01',FALSE),
('U07','Petugas 2','petugas2','123','PETUGAS',NULL,'P02',TRUE),
('U08','Petugas 3','petugas3','123','PETUGAS',NULL,'P03',TRUE);

INSERT INTO kendaraan VALUES
('K01','Truk 1','D 1234 AB',3.0,FALSE),('K02','Truk 2','D 5678 CD',2.0,TRUE);

INSERT INTO laporan_kapasitas VALUES
('LP001','L03','U04',95,'Perlu dijadwalkan','2026-11-30 08:15:00','TERKIRIM'),
('LP002','L02','U03',80,NULL,'2026-11-30 07:40:00','TERKIRIM'),
('LP003','L04','U05',60,NULL,'2026-11-29 17:05:00','DIPERIKSA'),
('LP004','L01','U02',30,NULL,'2026-11-29 16:20:00','DIPERIKSA'),
('LP005','L03','U04',70,NULL,'2026-11-28 09:00:00','DIPERIKSA'),
('LP006','L03','U04',45,NULL,'2026-11-25 08:30:00','DIPERIKSA');

INSERT INTO penugasan_pengangkutan VALUES
('TG001','L02','U06','K01','2026-11-30 08:00:00','BERLANGSUNG',NULL),
('TG002','L03','U06','K01','2026-11-30 10:00:00','DITUGASKAN',NULL),
('TG003','L04','U07','K02','2026-11-27 09:00:00','SELESAI','2026-11-27 09:45:00'),
('TG004','L01','U07','K02','2026-11-25 10:00:00','SELESAI','2026-11-25 11:05:00');
COMMIT;
