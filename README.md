<p align="center">
  <img src="docs/logo.svg" alt="Ertiga Connect" width="480" />
</p>

<p align="center">
  <strong>Android Auto Connectivity Companion untuk Head Unit OEM EasyConnection / CarbitLink / QDLink.</strong>
</p>

---

## 1. Tentang Ertiga Connect

**Ertiga Connect** adalah aplikasi Android pendamping (*connectivity companion*) yang membawa pengalaman **Android Auto** ke head unit mobil yang hanya mendukung aplikasi *phone-link* seperti **EasyConnection**, **CarbitLink**, atau **QDLink** melalui koneksi **USB** maupun **Wireless (Wi-Fi Direct)**.

Proyek ini dikembangkan di atas fondasi open-source **AA-Bridge** dengan fokus utama pada pengalaman penggunaan harian untuk **Suzuki All New Ertiga GX 2022 (OEM Head Unit dengan EasyConnection)** menggunakan smartphone **Android 13**, sekaligus tetap mempertahankan mesin protokol asli AA-Bridge agar kompatibilitas perangkat keras dapat diuji secara langsung.

> **Disclaimer:** Ertiga Connect adalah proyek independen berbasis open-source dan **tidak memiliki afiliasi resmi** dengan Suzuki, Google, Android Auto, EasyConnection, maupun CarbitLink. Kompatibilitas penuh dengan unit Suzuki All New Ertiga GX 2022 masih dalam tahap pengujian perangkat keras langsung.

---

## 2. Fitur Utama

- **Dual Transport (USB & Wireless):** Mendukung proyeksi Android Auto melalui kabel USB data (AOA/CarbitLink & QDLink) dan koneksi nirkabel Wi-Fi Direct.
- **Connection Manager:** Lapisan manajemen koneksi terpusat dengan *state machine* eksplisit (`IDLE`, `DISCOVERING`, `CONNECTING`, `CONNECTED_USB`, `CONNECTED_WIRELESS`, `RECONNECTING`, `ERROR`, `PERMISSION_REQUIRED`).
- **Auto Connect:** Otomatis menyambungkan ke *Last Connected Device* saat aplikasi dibuka sesuai *Preferred Connection Mode* (`Automatic`, `USB Preferred`, `Wireless Preferred`).
- **Auto Reconnect:** Pemulihan koneksi otomatis menggunakan *exponential backoff* dengan *jitter* (2s, 4s, 8s, 15s, 30s) dan batas percobaan yang dapat dikonfigurasi.
- **Connection Diagnostics:** Pencatatan transisi status, event USB, Wi-Fi Direct, dan percobaan reconnect lengkap dengan fitur *Copy Diagnostics*, *Hapus Log*, dan ekspor ZIP.
- **Modern Automotive Utility UI:** Antarmuka bersih tanpa elemen dekoratif berlebihan, mendukung tema **Light**, **Dark**, dan **Ikuti Sistem**.

---

## 3. Screenshots

Dokumentasi visual dari pengujian upstream AA-Bridge tersedia di direktori [`docs/screenshots/`](docs/screenshots/):

- `docs/screenshots/home-searching.png`
- `docs/screenshots/nearby-cars.jpg`
- `docs/screenshots/home-connected.jpg`
- `docs/screenshots/car-screen.jpg`

*(Screenshot antarmuka baru Ertiga Connect v0.1.0 akan ditambahkan setelah sesi pengujian fisik pada unit Ertiga GX 2022 selesai.)*

---

## 4. Persyaratan Sistem

- **Smartphone:** Android 10 (API 29) atau lebih baru — target uji utama **Android 13**.
- **Aplikasi Pendukung:** **Android Auto** terpasang di smartphone dengan **Developer Mode** aktif (*Head unit server* berjalan).
- **Head Unit:** Head unit OEM dengan aplikasi **EasyConnection**, **CarbitLink**, atau **QDLink**.
- **Kabel / Jaringan:** Kabel USB data berkualitas baik untuk koneksi USB, atau Wi-Fi aktif untuk *Wireless Connection*.

---

## 5. Panduan Instalasi

1. Unduh file `app-debug.apk` dari halaman **Actions / Releases** atau hasil build lokal (`app/build/outputs/apk/debug/app-debug.apk`).
2. Izinkan instalasi aplikasi dari sumber tidak dikenal (*Install unknown apps*) jika diminta oleh Android.
3. Buka **Ertiga Connect** dan ikuti wizard **Setup** awal:
   - Berikan izin Notifikasi, Lokasi/Perangkat Terdekat, dan Mikrofon.
   - Aktifkan **Developer Mode** di pengaturan Android Auto (ketuk *Version* 10x), lalu pilih **Start head unit server**.

---

## 6. Setup Koneksi USB

1. Pastikan **Android Auto Server** berstatus **Berjalan** di halaman Home Ertiga Connect.
2. Sambungkan kabel USB data dari HP ke port USB data Head Unit.
3. Jika muncul dialog pilihan aplikasi USB di HP, pilih **Ertiga Connect** lalu ketuk **Always**.
4. Sesi Android Auto akan otomatis diproyeksikan ke layar Head Unit.

---

## 7. Setup Wireless Connection

1. Aktifkan **Wi-Fi** di smartphone (tidak perlu tersambung ke hotspot mana pun).
2. Buka aplikasi **EasyConnection / Phone-Link** di layar Head Unit dan biarkan layar tetap menyala.
3. Di **Ertiga Connect**, buka tab **Connection** → ketuk **Cari Head Unit** (*Nearby Cars*).
4. Pilih nama Head Unit Anda dari daftar. Perangkat akan disimpan sebagai *Last Connected Device*.

---

## 8. Pengaturan Auto Connect

1. Buka tab **Connection** atau **Settings**.
2. Aktifkan toggle **Auto Connect**.
3. Pilih **Preferred Connection Mode**:
   - **Automatic:** Prioritaskan USB jika kabel terpasang, atau lanjutkan ke Wireless ke perangkat tersimpan.
   - **USB Preferred:** Tidak memulai pencarian Wireless otomatis saat aplikasi dibuka.
   - **Wireless Preferred:** Otomatis mencari perangkat Wireless tersimpan saat aplikasi dibuka.

---

## 9. Perilaku Auto Reconnect

- Jika koneksi terputus secara tidak terduga (*unexpected USB drop*, *Wi-Fi Direct group lost*, atau *transport I/O error*), **Auto Reconnect** akan mencoba menyambung ulang dengan jeda bertahap: **2s → 4s → 8s → 15s → 30s** (+ *jitter* ±15%).
- Setelah mencapai **Maximum Reconnect Attempts** (default 5x), proses berhenti dan status berubah ke **Error** dengan tombol **Retry Connection**.
- **Auto Reconnect tidak akan berjalan** jika Anda menekan tombol **Putuskan Koneksi**, menonaktifkan Auto Reconnect, atau mencabut izin yang diperlukan.

---

## 10. Izin Android 13

Pada Android 13 (API 33+), Ertiga Connect hanya meminta izin saat fitur terkait digunakan:

- `POST_NOTIFICATIONS`: Menampilkan status koneksi dan aksi *Putuskan* / *Coba Lagi* di notifikasi.
- `NEARBY_WIFI_DEVICES`: Menemukan Head Unit melalui Wi-Fi Direct tanpa memerlukan izin lokasi penuh.
- `RECORD_AUDIO`: Menyalurkan input mikrofon untuk perintah suara Android Auto.
- `BLUETOOTH_CONNECT`: Membaca status aktif Bluetooth pada panel Status Sistem.

---

## 11. Troubleshooting

- **Status "Android Auto Server: Mati":** Buka Android Auto → ketuk ikon `⋮` → **Start head unit server**. Server berhenti setiap kali HP di-restart.
- **Head Unit tidak muncul di pencarian Wireless:** Pastikan aplikasi EasyConnection terbuka di layar mobil, Wi-Fi HP aktif, dan izin *Perangkat Terdekat* sudah diberikan.
- **Aplikasi bawaan CarbitLink/QDLink terbuka otomatis saat colok USB:** Buka *Settings → Apps → CarbitLink/QDLink → Open by default → Clear defaults*, lalu colokkan ulang kabel USB.
- **Bagikan Log untuk Debugging:** Buka tab **Settings → Connection Diagnostics** → ketuk **Copy Diagnostics** atau **Ekspor ZIP**.

---

## 12. Build dari Source Code

Membutuhkan **JDK 17** dan **Android SDK (API 34 / Build-Tools 34.0.0)**.

```bash
# Windows
gradlew.bat assembleDebug
gradlew.bat testDebugUnitTest

# Linux / macOS
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Output APK debug: `app/build/outputs/apk/debug/app-debug.apk`.

---

## 13. Pengujian Kompatibilitas

Lihat [`docs/COMPATIBILITY_TESTING.md`](docs/COMPATIBILITY_TESTING.md) untuk matriks pengujian skenario koneksi dan template laporan uji perangkat fisik **Suzuki All New Ertiga GX 2022**.

---

## 14. Lisensi

Proyek ini dilisensikan di bawah **GNU General Public License v3.0 (GPL-3.0)**. Lihat file [`LICENSE`](LICENSE).

---

## 15. Upstream Acknowledgements

Ertiga Connect merupakan evolusi personalisasi dari proyek open-source:

- **[AA-Bridge](https://github.com/alimorgaan/AA-Bridge)** oleh Ali Morgan — protokol bridge USB & Wi-Fi Direct, manajemen sesi Android Auto, dan penanganan video/audio.
- **[CarAALink](https://github.com/JObersi10/CarAALink)** oleh JObersi10 — proyek dasar awal CarbitLink-to-Android Auto.
