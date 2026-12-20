# XL7 Connect

**Android Auto untuk head unit phone-mirroring (CarbitLink / EasyConnection / QDLink).**

XL7 Connect adalah proyek komunitas open-source (GPL-3.0). Aplikasi ini menjembatani
Android Auto dari HP Android ke head unit mobil yang memakai aplikasi phone-mirroring
seperti CarbitLink, EasyConnection, atau QDLink — lewat kabel USB maupun wireless.

> Fork pribadi berbasis [usmanar-AA-Bridge](https://github.com/usmanargit/usmanar-AA-Bridge),
> yang merupakan turunan dari [AA-Bridge](https://github.com/alimorgaan/AA-Bridge) (Ali Morgan)
> dan [CarAALink](https://github.com/JObersi10/CarAALink) (JObersi10).

---

## Fitur

- **Android Auto bridge** — USB (AOA) & Wireless (Wi-Fi Direct), dengan auto-connect
  dan auto-reconnect.
- **Radio** — stasiun Yogyakarta siap pakai, muncul di daftar media Android Auto.
- **TV & Web di layar mobil** — YouTube, Netflix, Vidio, RCTI+, dan live TV nasional
  (Kompas/CNN/Metro/tvOne) lewat WebView.
- **Galeri** — tampilkan foto dari HP sebagai slideshow di layar mobil.
- **Nama mobil bisa diganti** — timpa nama yang dilaporkan head unit.
- **Tanpa akun, tanpa login, tanpa langganan.** Sepenuhnya offline.

Daftar radio dan tujuan TV/web mudah diedit di source
(`app/src/main/kotlin/dev/caraalink/media/RadioStation.kt` dan
`app/src/main/kotlin/dev/caraalink/ui/WebLauncherScreen.kt`).

---

## Instalasi

1. Buka halaman **[Releases](https://github.com/mandimalem/xl7connect/releases/latest)**.
2. Unduh file `XL7Connect-vX.Y.Z.apk` dari bagian **Assets**.
3. Buka APK-nya. Jika Android menolak, aktifkan **"Install unknown apps"** untuk
   browser/file manager yang kamu pakai.
4. Pasang, lalu buka XL7 Connect.

Minimal **Android 10 (API 29)**. Butuh head unit dengan CarbitLink / EasyConnection /
QDLink atau aplikasi phone-mirroring yang kompatibel, plus kabel USB data atau Wi-Fi.

### Pembaruan otomatis

Setelah terpasang, aplikasi mengecek rilis terbaru di repo ini dan menawarkan
**Download & Install** di dalam app — tidak perlu unduh manual tiap versi.

---

## Pengaturan berguna

- **Nama mobil (tampilan):** Settings → Pengaturan Video & Audio → Connection → *Nama mobil (tampilan)*.
- **Radio:** daftar media Android Auto → XL7 Connect.
- **TV & Web / Galeri:** Settings → *TV & Web di Mobil* / *Galeri di Mobil*.

---

## Lapor bug / masukan

Ketemu bug atau punya saran? Buka **[Issues](https://github.com/mandimalem/xl7connect/issues)**
di repo ini. Sertakan: mobil & head unit, metode koneksi (USB/Wireless), versi aplikasi,
dan langkah yang membuat masalah muncul.

---

## Peringatan

- **Gunakan hanya saat kendaraan parkir.** Jangan berinteraksi dengan aplikasi saat
  berkendara. Memutar video di layar mobil saat menyetir berbahaya dan bisa melanggar aturan.
- Stream radio dan situs TV/web adalah milik pihak ketiga; aplikasi hanya memuat URL-nya
  dan bisa berubah/mati sewaktu-waktu.
- Aplikasi ini **proyek komunitas independen** dan **tidak berafiliasi** dengan Suzuki,
  Google, Android Auto, CarbitLink, EasyConnection, QDLink, maupun produsen mobil mana pun.
  "XL7" merujuk ke kompatibilitas kendaraan, bukan tanda endorsement.
- Disediakan **apa adanya, tanpa garansi** (lihat LICENSE).

---

## Build dari source

Butuh JDK 17+ dan Android SDK (platform 34).

```bash
./gradlew :app:assembleDebug      # Linux/macOS
gradlew.bat :app:assembleDebug    # Windows
```

APK hasil build ada di `app/build/outputs/apk/debug/`.

---

## Lisensi

GNU **GPL-3.0** — lihat [LICENSE](LICENSE). Karena copyleft, setiap distribusi biner
wajib menyertakan ketersediaan source (repo ini) dan mempertahankan atribusi upstream
di atas. Kamu bebas memakai, memodifikasi, dan membagikan ulang di bawah GPL-3.0.
