# Hiro's Marine Application 2.0

Aplikasi desktop edukasi dan konservasi kelautan berbasis **JavaFX 22** dan **MySQL**, yang dikembangkan sebagai fork dan pembaruan menyeluruh dari [seipaa/Hiro-Marine-Application](https://github.com/seipaa/Hiro-Marine-Application).

## Pembaruan Utama (v2.0)

- **Tema Abyssal Deep-Sea Editorial**: Perombakan total UI/UX di seluruh layar (`Login`, `Register`, halaman utama, profil pengguna, berita, spesies laut, rekomendasi, dan *challenge*) dengan palet laut dalam (`#06131F` kanvas, `#0C2133` permukaan kartu, `#1E3A52` garis tipis, aksen bioluminesen *cyan* `#22D3EE`, dan tombol aksi *coral* `#F97316`).
- **Stylesheet Eksternal Konsisten**: Memindahkan gaya sub-halaman ke `src/main/resources/styles/abyssal-sub.css` agar seluruh `TextField`, `TextArea`, `ComboBox`, dropdown popup, dan `TabPane` tampil gelap dan kontras.
- **Animasi & Responsivitas**: Layout *split-screen* responsif saat jendela diperbesar (*maximize*), animasi transisi *slide + fade* antara `Login` ↔ `Register`, transisi antar-tab (`220ms`), serta efek *hover-lift* pada kartu konten.
- **Ikon Vektor Leaderboard & Avatar Modern**: Mengganti emoji gelap pada Leaderboard dengan ikon vektor `SVGPath` piala emas dan lencana angka kontras (`1`, `2`, `3`), serta mengganti ikon avatar default dengan siluet vektor *cyan*.
- **Upload Foto Profil**: User dapat mengunggah atau menghapus foto profil (PNG, JPG, JPEG maks. 5 MB) yang dipotong persegi ke tengah berbentuk bulat, disimpan ke kolom `profile_image` (`LONGBLOB`) di MySQL, dan langsung diperbarui di bilah navigasi utama.

## Teknologi

- Java 22+ & JavaFX 22
- Apache Maven
- MySQL / MariaDB (XAMPP lokal)

## Cara Menjalankan

1. Jalankan layanan **MySQL** lokal (misalnya melalui XAMPP pada port `3306`).
2. Buat database bernama `hiros_marine` dan sesuaikan tabel (termasuk kolom `profile_image LONGBLOB NULL` pada tabel `user_profiles`).
3. Jalankan aplikasi melalui Maven:
   ```bash
   mvn javafx:run
   ```

## Atribusi

Proyek asli dibuat oleh [seipaa/Hiro-Marine-Application](https://github.com/seipaa/Hiro-Marine-Application). Versi ini (`Hiro-Marine-Application-2.0`) dikembangkan sebagai fork dengan perombakan UI/UX, perbaikan bug *listener* tab, dukungan foto profil pengguna, serta migrasi konfigurasi ke MySQL lokal.
