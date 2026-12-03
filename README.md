# KICKOFF - Booking Futsal
Aplikasi desktop sistem informasi pemesanan lapangan futsal berbasis Java Swing dan MySQL (JDBC) yang dirancang untuk mempermudah proses pengelolaan data lapangan, pemesanan jadwal, serta pembayaran melalui sistem DP maupun pelunasan. Aplikasi ini menerapkan empat pilar utama Pemrograman Berorientasi Objek (PBO), yaitu Encapsulation, Inheritance, Polymorphism, dan Abstraction, serta menggunakan pola desain DAO (Data Access Object) untuk mengelola akses data ke database.

# Identitas Kelompok
Kelas :3C 
Kelompok :Kelompok 01 
Anggota :
1. Muhammad Dafa Anggara Putra (2510631250012) 
2. Sarah Putri Aqillah (2510631250045)
3. Tema Proyek :Sistem Booking Lapangan Olahraga

## Teknologi
- Java 17+
- Swing
- MySQL/MariaDB (database `booking_futsal_update`)
- Maven
- MySQL Connector/J dan OpenPDF (otomatis diunduh Maven)

## Jalankan di VS Code
1. Install JDK 17+ dan extension **Extension Pack for Java**.
2. Pastikan MySQL/MariaDB aktif.
3. Backup database `booking_futsal_update`.
4. Jalankan `database/01_perbaikan_data_pelanggan.sql` di phpMyAdmin.
5. Buka folder ini di VS Code (`File > Open Folder`).
6. Tunggu Maven selesai mengunduh dependencies.
7. Pastikan `src/main/java/id/kickoff/config/Koneksi.java` cocok dengan username/password MySQL lokal.
8. Jalankan `src/main/java/id/kickoff/Main.java` atau `mvn clean compile`.

## Akun bawaan dari SQL dump
- Admin: `rizky@gmail.com` / `iky123`
- Admin: `Carmenita@gmail.com` / `carmen123`
- Pelanggan: `andi@gmail.com` / `andi123`

Password di database dump lama masih plaintext agar akun lama tetap bisa login. Ini hanya kompatibilitas tugas lokal; untuk penggunaan nyata, hash password dengan BCrypt.

## Alur DP dan pelunasan
1. Pelanggan membuat booking.
2. Pilih booking di tabel, klik **Bayar DP / Pelunasan**.
3. Masukkan nominal DP; transaksi tersimpan di tabel `pembayaran` sebagai `DP`.
4. Pembayaran berikutnya dicatat sebagai cicilan tambahan. Jika jumlahnya menutup sisa tagihan, jenis otomatis `Lunas`.
5. Status pembayaran hanya dijumlahkan bila `status_pembayaran='Berhasil'`.

## Catatan penting
- `pemesanan.id_pengguna` pada dump memiliki foreign key ke `pelanggan.id_pengguna`, bukan ke `pengguna` langsung. Karena itu SQL perbaikan menambahkan profil pelanggan yang belum ada tanpa menghapus data.
- `lapangan.status=1` dianggap aktif; `0` dianggap nonaktif, sesuai data contoh pada dump.
- Versi ini fondasi modular dan fitur utama; belum menyediakan unggah bukti transfer, validasi mutasi bank, reset password, edit jadwal booking, atau hash password BCrypt.
- Hapus booking juga menghapus baris pembayaran terkait. Gunakan hati-hati.
