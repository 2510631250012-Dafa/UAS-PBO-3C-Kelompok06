-- BACKUP database sebelum menjalankan script.
USE booking_futsal_update;
-- Tabel pemesanan memiliki FK ke pelanggan(id_pengguna), jadi semua akun non-admin
-- yang belum tercatat sebagai pelanggan perlu dibuatkan profil pelanggan.
INSERT IGNORE INTO pelanggan(id_pengguna,alamat,poin)
SELECT p.id_pengguna,'Belum diisi',0
FROM pengguna p
LEFT JOIN admin a ON a.id_pengguna=p.id_pengguna
LEFT JOIN pelanggan pl ON pl.id_pengguna=p.id_pengguna
WHERE a.id_pengguna IS NULL AND pl.id_pengguna IS NULL;

-- Audit: hasil query idealnya kosong.
SELECT pm.id_pemesanan,pm.id_pengguna
FROM pemesanan pm LEFT JOIN pelanggan pl ON pl.id_pengguna=pm.id_pengguna
WHERE pl.id_pengguna IS NULL;

-- Audit bentrok jadwal historis; jangan otomatis menghapus transaksi.
SELECT a.id_pemesanan booking_1,b.id_pemesanan booking_2,a.id_lapangan,a.tanggal_booking
FROM pemesanan a JOIN pemesanan b ON a.id_lapangan=b.id_lapangan
 AND a.tanggal_booking=b.tanggal_booking AND a.id_pemesanan<b.id_pemesanan
 AND a.jam_mulai<b.jam_selesai AND a.jam_selesai>b.jam_mulai
WHERE a.status_booking NOT IN('Dibatalkan','Ditolak')
 AND b.status_booking NOT IN('Dibatalkan','Ditolak');

-- Struktur pembayaran yang sudah ada mendukung beberapa baris per booking:
-- jenis_pembayaran='DP' untuk cicilan awal, 'Lunas' untuk pembayaran terakhir.
-- Setiap baris berhasil dijumlahkan untuk menghitung sisa tagihan.
