# Changelog

## v0.1.0 (2026-11-29)

Evolusi awal **Ertiga Connect** berbasis **AA-Bridge**:

- **Rebranding:** Identitas aplikasi baru (`Ertiga Connect`, `com.usmanar.ertigaconnect`, `versionCode 8`, `versionName 0.1.0`), ikon adaptif & mark geometris orisinal, splash screen Android 12/13, dan lokalisasi hybrid Indonesia-Inggris.
- **UI/UX Modern:** Desain Modern Automotive Utility UI dengan tema Light, Dark, dan Ikuti Sistem; navigasi 3 tab (`Home`, `Connection`, `Settings`) serta layar `Connection Diagnostics` dan `Lisensi Open-Source`.
- **Connection Manager:** State machine eksplisit (`ManagedConnectionState`), `ConnectionRepository` untuk persistensi preferensi dan riwayat koneksi terakhir, serta pemantauan status nyata Android Auto Server, USB, Wi-Fi, dan Bluetooth.
- **Auto Connect & Auto Reconnect:** Kebijakan `ReconnectPolicy` dengan exponential backoff + jitter (2s, 4s, 8s, 15s, 30s), batas percobaan yang dapat dikonfigurasi, dan pembatalan otomatis saat pengguna memutus koneksi atau izin dicabut.
- **CI/CD & Dokumentasi:** Pembaruan workflow GitHub Actions dengan caching Gradle dan summary build/test, serta dokumentasi arsitektur, connection manager, dan compatibility testing.
