# WashFlow: Aplikasi Manajemen dan Pemesanan Layanan Laundry

**Proyek:** WashFlow (`0103_WashFlow`)  
**Pengembang:** Azizah Aulia R Hamid (NIM: 20240140103, Kelas B)  
**Tech Stack:** Kotlin, Jetpack Compose, Material Design 3, Retrofit, OkHttp, Gson, Navigation Compose, Coil, MVVM  
**Backend API:** `0103_API_WashFlow` (Node.js, Express.js, Sequelize, PostgreSQL, Local File Storage)  
**Repositori:** `https://github.com/Azizahaul/0103_WashFlow.git`

**Navigasi:** [Setup Lokal](#setup-lokal) | [Week 9](#week-9-8-14-november-2026) | [Week 10](#week-10-15-21-november-2026) | [Week 11](#week-11-22-28-november-2026) | [Week 12](#week-12-29-november--5-desember-2026) | [Week 13](#week-13-6-12-desember-2026) | [Week 14 / Week 6](#week-14--week-6-14-20-desember-2026)

---

## Setup Lokal

1. Pastikan server backend (`0103_API_WashFlow`) sudah berjalan di `http://localhost:3000` (`npm run dev`) dan terhubung ke database PostgreSQL.
2. Buka proyek ini di Android Studio dan lakukan **Gradle Sync**.
3. Konfigurasi koneksi host/emulator pada `RetrofitClient.kt` (misalnya `http://10.0.2.2:3000/` atau `http://127.0.0.1:3000/` dengan `adb reverse tcp:3000 tcp:3000` pada port `3000`).
4. Jalankan aplikasi pada Emulator atau perangkat Android (Android API 24+).

---

## Week 9 (8-14 November 2026)

### Ringkasan Eksekutif Week 9
Pada Week 9, pengerjaan berfokus pada tahap inisiasi dan perancangan awal proyek **WashFlow**, mencakup perumusan konsep sistem manajemen dan pemesanan layanan laundry UMKM, pemetaan dua peran pengguna (`Admin` dan `Pelanggan`), perancangan awal struktur entitas basis data (5 entitas dengan kunci `INT`), serta persiapan draf awal dokumen SRS.

### Progres SRS & Perancangan — Week 9

| Tanggal | Versi | Deskripsi Progres | Penulis |
| :--- | :--- | :--- | :--- |
| 08/11/2026 | 0.0.1 | Perumusan konsep aplikasi WashFlow (manajemen & pemesanan layanan laundry) dan pemetaan aktor (`Admin` & `Pelanggan`) | Azizah Aulia R Hamid |
| 10/11/2026 | 0.0.2 | Perancangan awal 5 entitas basis data ber-kunci `INT` dan relasinya sesuai kebutuhan layanan laundry | Azizah Aulia R Hamid |
| 12/11/2026 | 0.0.3 | Pemetaan daftar fitur utama (CRUDS, JWT Auth, upload bukti bayar ≤ 50 MB, & Struk Online) serta alur Role-Based UI | Azizah Aulia R Hamid |
| 14/11/2026 | 0.0.4 | Persiapan template dokumen SRS dan lingkungan pengembangan (Android Studio, Node.js, PostgreSQL) | Azizah Aulia R Hamid |

---

## Week 10 (15-21 November 2026)

### Ringkasan Eksekutif Week 10
Pada Week 10, pengerjaan berfokus pada inisialisasi repositori proyek dan penyusunan draf dokumen *Software Requirements Specification* (SRS) Bab 1 hingga Bab 3, mencakup ruang lingkup sistem, arsitektur, rancangan awal ERD & RAT, serta rincian kebutuhan fungsional fitur WashFlow.

### Progres SRS — Week 10

| Tanggal | Versi | Deskripsi Progres | Penulis |
| :--- | :--- | :--- | :--- |
| 18/11/2026 | 0.1 | Draft Version — penyusunan Bab 1 (*Introduction*) dokumen SRS WashFlow | Azizah Aulia R Hamid |
| 19/11/2026 | 0.2 | Penyusunan Bab 2 (*Overall Description*), diagram arsitektur sistem, serta rancangan awal ERD & RAT | Azizah Aulia R Hamid |
| 21/11/2026 | 0.3 | Penyusunan Bab 3 (*System Features*) — rincian kebutuhan fungsional fitur utama (5 CRUDS), skenario *use case*, *Flowchart*, dan *Activity Diagram* | Azizah Aulia R Hamid |

### Daftar Riwayat Commit (Code) — Week 10

| No | Hash Commit | Pesan Commit |
| :--- | :--- | :--- |
| 1 | `<hash_w10_1>` | Initial commit / setup proyek WashFlow |
| 2 | `<hash_w10_2>` | docs: add initial SRS draft and diagrams |

---

## Week 11 (22-28 November 2026)

### Ringkasan Eksekutif Week 11
Pada Week 11, pengerjaan mencakup penyelesaian bagian lanjutan dokumen SRS serta persiapan fondasi proyek Android WashFlow, konfigurasi jaringan, pembuatan model data sesuai skema backend, dan penyiapan layer koneksi API Retrofit:

1. **Konfigurasi Gradle, Manifest, & Resources:** Penambahan dependensi Retrofit, Gson Converter, OkHttp, Navigation Compose, ViewModel Compose, DataStore, dan Coil pada `app/build.gradle.kts`; penambahan izin `INTERNET` dan `usesCleartextTraffic="true"` di `AndroidManifest.xml`.
2. **Pembuatan Data Model & DTO:** Implementasi model data (`UserDto`, `PackageDto`, `AddressDto`, `OrderDto`, `ReceiptDto`, `ReviewDto`, serta request/response DTO) pada paket `data/model` yang selaras dengan skema PostgreSQL dan SRS.
3. **Konfigurasi Retrofit & Endpoint API:** Implementasi `RetrofitClient.kt` dan `ApiService.kt` beserta *interceptor* autentikasi pada paket `data/remote`.

### Progres SRS — Week 11

| Tanggal | Versi | Deskripsi Progres | Penulis |
| :--- | :--- | :--- | :--- |
| 22/11/2026 | 0.4 | Penyusunan bagian *External Interface Requirements*, *Nonfunctional Requirements*, *Other Requirements*, dan glosarium | Azizah Aulia R Hamid |
| 24/11/2026 | 0.5 | Penyesuaian struktur dokumen SRS, format tabel kebutuhan fungsional, dan kelengkapan daftar singkatan | Azizah Aulia R Hamid |
| 25/11/2026 | 0.6 | Penambahan *Use Case Diagram*, *Flow Diagram*, dan *Activity Diagram* sesuai spesifikasi fitur | Azizah Aulia R Hamid |

### Daftar Riwayat Commit (Code) — Week 11

| No | Hash Commit | Pesan Commit |
| :--- | :--- | :--- |
| 1 | `<hash_w11_1>` | build: configure dependencies and internet permission |
| 2 | `<hash_w11_2>` | feat: add data models and DTOs per SRS |
| 3 | `<hash_w11_3>` | feat: add RetrofitClient and ApiService endpoints |

---

## Week 12 (29 November - 5 Desember 2026)

### Ringkasan Eksekutif Week 12
Pada Week 12, pengerjaan mencakup revisi dokumen SRS sesuai arahan asdos (penghapusan fitur promo dan fitur *offline*, Struk Online via REST API, sinkronisasi diagram, *Performance Requirements*, ERD Notasi Chen 5 entitas ber-kunci `INT`, Kamus Data, DFD, *Interface Requirements*, dan *Traceability Matrix*) serta implementasi modul Autentikasi, RBAC, dan *Role-Based Navigation*:

1. **Autentikasi & RBAC:** Implementasi alur registrasi, login, refresh token, dan pemisahan akses peran `Pelanggan` dan `Admin`.
2. **Manajemen Sesi & Routing:** Penyimpanan sesi/token pengguna serta navigasi otomatis ke halaman `Pelanggan` atau `Admin` sesuai peran aktif.
3. **Integrasi Backend REST API:** Pengujian komunikasi Android ke server backend Express (`0103_API_WashFlow`) pada port `3000` dan basis data PostgreSQL.

### Progres SRS — Week 12

| Tanggal | Versi | Deskripsi Progres | Penulis |
| :--- | :--- | :--- | :--- |
| 01/12/2026 | 0.7 | Revisi SRS sesuai masukan asdos: hapus promo & *offline* (Struk Online via API), sinkronisasi *Use Case*, *Flowchart*, & *Activity Diagram*, *Performance Requirements*, ERD Notasi Chen (5 entitas, kunci `INT`), Kamus Data, DFD, *Interface Requirements*, dan *Traceability Matrix* | Azizah Aulia R Hamid |

### Daftar Riwayat Commit (Code) — Week 12

| No | Hash Commit | Pesan Commit |
| :--- | :--- | :--- |
| 1 | `<hash_w12_1>` | feat(auth): implement login, register, and token management |
| 2 | `<hash_w12_2>` | feat(nav): add role-based routing for Pelanggan and Admin |

---

## Week 13 (6-12 Desember 2026)

### Ringkasan Eksekutif Week 13
Pada Week 13, pengerjaan berfokus pada penyiapan lapisan utilitas, *repository*, serta fitur awal Modul Pelanggan (Katalog Paket dan Buku Alamat CRUDS) sesuai SRS:

1. **Utilitas & Layer Repository (MVVM):** Persiapan utilitas format Rupiah/tanggal (kompatibel API 24+), validasi unggah bukti transfer ≤ 50 MB dengan konversi otomatis JPG/PNG di `cacheDir`, `ApiErrorParser`, serta *repository* untuk paket, alamat, pesanan, ulasan, dan profil.
2. **Katalog Paket & Buku Alamat (CRUDS):** Implementasi `KatalogViewModel` dan `KatalogScreen` (daftar & pencarian paket aktif), `AlamatViewModel` dan `AlamatScreen` (CRUDS alamat, set Alamat Utama, pencarian, dan dialog konfirmasi hapus), serta `PelangganMainScreen` dan integrasi rute di `AppNavGraph`.

### Daftar Riwayat Commit (Code) — Week 13

| No | Hash Commit | Pesan Commit |
| :--- | :--- | :--- |
| 1 | `<hash_3a_1>` | feat(utils): add Rupiah, API-24 date formatter, and 7 SRS order statuses |
| 2 | `<hash_3a_2>` | feat(utils): add 50MB validator and automatic JPG/PNG converter per FR-ORD-01 |
| 3 | `<hash_3a_3>` | feat(repo): add centralized API error parser helper |
| 4 | `<hash_3a_4>` | feat(repo): add PackageRepository for laundry service catalog CRUDS |
| 5 | [`c027123`](https://github.com/Azizahaul/0103_WashFlow/commit/c027123) | feat(repo): add AddressRepository for customer address book CRUDS |
| 6 | [`469e4dc`](https://github.com/Azizahaul/0103_WashFlow/commit/469e4dc) | feat(repo): add OrderRepository for orders, multipart proof upload, and online receipt |
| 7 | [`5a873da`](https://github.com/Azizahaul/0103_WashFlow/commit/5a873da) | feat(repo): add ReviewRepository for service ratings and reviews CRUDS |
| 8 | [`478a494`](https://github.com/Azizahaul/0103_WashFlow/commit/478a494) | feat(repo): add ProfileRepository with personal profile and Admin read-only customer access |
| 9 | [`c1fcbf0`](https://github.com/Azizahaul/0103_WashFlow/commit/c1fcbf0) | feat(pelanggan): add KatalogViewModel for active package listing and search |
| 10 | [`15e2ba0`](https://github.com/Azizahaul/0103_WashFlow/commit/15e2ba0) | feat(pelanggan): add KatalogScreen with Material 3 cards and search per FR-PKG-02/05 |
| 11 | [`0a6a238`](https://github.com/Azizahaul/0103_WashFlow/commit/0a6a238) | feat(pelanggan): add AlamatViewModel for customer address book CRUDS |
| 12 | [`ce31587`](https://github.com/Azizahaul/0103_WashFlow/commit/ce31587) | feat(pelanggan): add AlamatScreen with full CRUDS and delete confirmation per FR-ADR-01..05 |
| 13 | [`289d490`](https://github.com/Azizahaul/0103_WashFlow/commit/289d490) | feat(pelanggan): add PelangganMainScreen with Navigation Compose bottom bar |
| 14 | [`b9ae6f1`](https://github.com/Azizahaul/0103_WashFlow/commit/b9ae6f1) | feat(nav): wire PelangganMainScreen into PELANGGAN_HOME route |

---

## Week 14 / Week 6 (14-20 Desember 2026)

### Ringkasan Eksekutif Week 14 / Week 6
Pada periode **Week 14 / Week 6** (14–20 Desember 2026), pengerjaan berfokus pada penyelesaian Modul Pelanggan (Pesanan & Struk Online, Ulasan & Rating CRUDS, Edit Profil), dokumentasi `README.md`, serta kelanjutan ke Modul Admin:

1. **Pesanan, Bukti Transfer & Struk Online (CRUDS):** Implementasi `PesananViewModel`, `BuatPesananScreen` (kalkulasi otomatis total bayar dan unggah bukti transfer *multipart*), `PesananScreen` (pencarian, filter 7 status pengerjaan, edit catatan & batal dengan konfirmasi saat `Menunggu Konfirmasi`, serta Struk Online via REST API), dan navigasi pesanan.
2. **Ulasan & Rating (CRUDS) + Profil Pribadi:** Implementasi `UlasanViewModel` dan `UlasanScreen` (rata-rata rating, pencarian, filter bintang 1–5, tambah/edit/hapus ulasan milik sendiri pada pesanan berstatus `Selesai`), serta `ProfilPelangganScreen` (edit nama & no. HP, navigasi ke ulasan, dan konfirmasi logout).
3. **Dokumentasi & Modul Admin:** Pembaruan `README.md` hingga perkembangan **Week 6** (14–20 Desember 2026) serta persiapan/implementasi **Tahap 4 — Modul Admin**.

### Daftar Riwayat Commit (Code) — Week 14 / Week 6

| No | Hash Commit | Pesan Commit |
| :--- | :--- | :--- |
| 1 | [`7cea7bb`](https://github.com/Azizahaul/0103_WashFlow/commit/7cea7bb) | feat(pelanggan): add PesananViewModel for order CRUDS, multipart upload, and online receipt |
| 2 | [`0a0ded2`](https://github.com/Azizahaul/0103_WashFlow/commit/0a0ded2) | feat(pelanggan): add BuatPesananScreen with auto-calculation and 50MB payment proof upload per FR-ORD-01 |
| 3 | [`997595a`](https://github.com/Azizahaul/0103_WashFlow/commit/997595a) | feat(pelanggan): wire PesananScreen and BuatPesananScreen into customer navigation |
| 4 | [`5599695`](https://github.com/Azizahaul/0103_WashFlow/commit/5599695) | feat(pelanggan): add UlasanViewModel for review CRUDS and completed order eligibility |
| 5 | [`c8ddc0e`](https://github.com/Azizahaul/0103_WashFlow/commit/c8ddc0e) | feat(pelanggan): add UlasanScreen with average rating, star filter, and own-review CRUDS |
| 6 | [`589425e`](https://github.com/Azizahaul/0103_WashFlow/commit/589425e) | feat(pelanggan): add ProfilPelangganScreen for profile editing, review navigation, and logout |
| 7 | [`3d176ab`](https://github.com/Azizahaul/0103_WashFlow/commit/3d176ab) | feat(pelanggan): wire ProfilPelangganScreen and UlasanScreen into customer navigation |
| 8 | [`5316c91`](https://github.com/Azizahaul/0103_WashFlow/commit/5316c91) | docs(readme): add weekly progress through week 6 |

## Week 15 / Week 7 (21–27 Desember 2026)

### Ringkasan Eksekutif Week 15 / Week 7
Pada periode **Week 15 / Week 7**, pengerjaan berfokus pada penyelesaian penuh **Tahap 4 — Modul Admin** sesuai spesifikasi SRS serta integrasi navigasi utama Admin:

1. **Kelola Paket Layanan (CRUDS):** Implementasi `AdminPaketViewModel` dan `AdminPaketScreen` (tambah, ubah, hapus dengan konfirmasi, pencarian, serta filter paket nonaktif).
2. **Manajemen Pesanan & Struk Online:** Implementasi `AdminPesananViewModel` dan `AdminPesananScreen` (daftar seluruh pesanan, filter 7 status pengerjaan, ubah status, pratinjau Struk Online & bukti transfer, serta hapus arsip pesanan berstatus `Dibatalkan`).
3. **Moderasi Ulasan & Data Pelanggan (*Strict Read-Only*):** Implementasi `AdminUlasanViewModel` & `AdminUlasanScreen` (rata-rata rating, filter bintang 1–5, hapus ulasan tidak pantas) serta `AdminPelangganViewModel` & `AdminPelangganScreen` (daftar dan detail pelanggan mode baca saja).
4. **Navigasi Utama Modul Admin:** Implementasi `AdminMainScreen` (*Bottom Navigation Bar* & dialog konfirmasi logout) dan menghubungkannya ke rute `ADMIN_HOME` pada `AppNavGraph`.

### Daftar Riwayat Commit (Code) — Week 15 / Week 7

| No | Hash Commit | Pesan Commit |
| :--- | :--- | :--- |
| 1 | [`4263eac`](https://github.com/Azizahaul/0103_WashFlow/commit/4263eac) | feat(admin): add AdminPaketViewModel for laundry package CRUDS |
| 2 | [`02aadfd`](https://github.com/Azizahaul/0103_WashFlow/commit/02aadfd) | feat(admin): add AdminPaketScreen with Material 3 CRUDS and delete confirmation |
| 3 | [`ea736de`](https://github.com/Azizahaul/0103_WashFlow/commit/ea736de) | feat(admin): add AdminPesananViewModel for 7-status order management and online receipt |
| 4 | [`e852084`](https://github.com/Azizahaul/0103_WashFlow/commit/e852084) | feat(admin): add AdminPesananScreen with 7-status filter, status update, receipt, and archive delete |
| 5 | [`9346798`](https://github.com/Azizahaul/0103_WashFlow/commit/9346798) | feat(admin): add AdminUlasanViewModel for review moderation |
| 6 | [`ec4629d`](https://github.com/Azizahaul/0103_WashFlow/commit/ec4629d) | feat(admin): add AdminUlasanScreen with star filter and delete moderation |
| 7 | [`5993a5a`](https://github.com/Azizahaul/0103_WashFlow/commit/5993a5a) | feat(admin): add AdminPelangganViewModel for strict read-only customer list |
| 8 | [`81c5bbc`](https://github.com/Azizahaul/0103_WashFlow/commit/81c5bbc) | feat(admin): add AdminPelangganScreen with strict read-only customer view |
| 9 | [`6459039`](https://github.com/Azizahaul/0103_WashFlow/commit/6459039) | feat(admin): add AdminMainScreen with bottom navigation and logout confirmation |
| 10 | [`4cd2531`](https://github.com/Azizahaul/0103_WashFlow/commit/4cd2531) | feat(navigation): connect AdminMainScreen to ADMIN_HOME route |


---

## Week 16 / Week 8 (28 Desember 2026 – 3 Januari 2027)

### Ringkasan Eksekutif Week 16 / Week 8
Pada periode **Week 16 / Week 8**, pengerjaan berfokus pada penyatuan sistem desain Toska (`#3FA3B4`) di seluruh layar Admin & Pelanggan, penambahan *splash screen* & aset visual, penguatan validasi input, serta sinkronisasi *repository*:

1. **Splash Screen & Aset Visual:** Penambahan `SplashScreen.kt` (animasi *ripple* & integrasi `MainActivity.kt`) serta aset `bg_laundry_pelanggan.png`, `paket_reguler.jpeg`, `paket_express.jpeg`, `paket_bedcover.jpeg`, dan `paket_dryclean.jpeg`.
2. **Penyatuan UI Modul Pelanggan:** Penyamaan header toska melengkung, kartu putih ber-border, dan aksen warna pada `AlamatScreen.kt`, `ProfilPelangganScreen.kt`, `UlasanScreen.kt`, `KatalogScreen.kt`, dan `PelangganMainScreen.kt` / `PelangganScreen.kt`.
3. **Validasi & Keselarasan Aturan SRS:** Validasi anti-angka-saja pada email registrasi (`RegisterScreen.kt`), form & ViewModel alamat (`AlamatScreen.kt`, `AlamatViewModel.kt`), serta catatan *exception* penghapusan alamat utama sesuai `FR-ADR-04` & `BR-04`[cite: 60, 114].
4. **Penyelarasan Tema Admin & Repositori:** Pemusatan gaya di `AdminTheme.kt`, pembaruan layar Admin (`AdminMainScreen.kt`, `AdminPaketScreen.kt`, `AdminPelangganScreen.kt`, `AdminPesananScreen.kt`, `AdminUlasanScreen.kt`), serta *commit* ke *branch* `master`.

### Daftar Riwayat Commit (Code) — Week 16 / Week 8

| No | Hash Commit | Pesan Commit |
| :--- | :--- | :--- |
| 1 | [`22c158f`](https://github.com/Azizahaul/0103_WashFlow/commit/22c158f) | `style(ui): unify WashFlow admin & customer screens with tosca theme and validations` |
