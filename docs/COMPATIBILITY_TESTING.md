# Compatibility Testing — Ertiga Connect

Dokumen ini mencatat status pengujian simulasi/unit serta panduan dan log pengujian fisik pada kendaraan target.

## Target Pengujian Utama

- **Kendaraan:** Suzuki All New Ertiga GX 2022
- **Head Unit:** OEM Head Unit dengan aplikasi **EasyConnection**
- **Smartphone:** Android 13 (API 33)
- **Transport:** USB dan Wireless (Wi-Fi Direct)

## Status Verifikasi Saat Ini

| Jenis Verifikasi | Status | Catatan |
|---|---|---|
| Build Debug (`assembleDebug`) | Terverifikasi | APK debug dihasilkan di `app/build/outputs/apk/debug/app-debug.apk`. |
| Unit Tests (`testDebugUnitTest`) | Terverifikasi | Menguji `ReconnectPolicy`, `ConnectionManager` state mapping, `AppState`, `LinkPolicy`, dan protokol/transport existing. |
| Pengujian Fisik Head Unit | **Belum Diverifikasi** | Memerlukan pengujian langsung pada unit Suzuki All New Ertiga GX 2022. |

## Matriks Skenario Pengujian (Unit & Simulasi)

1. USB connection successful (`CONNECTED_USB`)
2. USB permission denied (`PERMISSION_REQUIRED`, tidak auto-reconnect)
3. USB cable disconnected (`DISCONNECTED` / `RECONNECTING` sesuai pemicu)
4. Wireless device discovered (`DISCOVERING` -> `CONNECTING`)
5. Wireless connection successful (`CONNECTED_WIRELESS`)
6. Wireless discovery timeout (`NOT_FOUND` -> `ERROR`)
7. Connection unexpectedly lost (`RECONNECTING` -> `ERROR` jika gagal)
8. Auto Reconnect disabled (`ReconnectPolicy.shouldReconnect` = `false`)
9. Auto Reconnect enabled (backoff 2s, 4s, 8s, 15s, 30s)
10. User manually disconnects (`USER_DISCONNECT` -> `DISCONNECTED`, tanpa retry)
11. Retry limit reached (`currentAttempt >= maxAttempts` -> `false`)
12. USB inserted while wireless active (handover ke USB)
13. Android Auto server unavailable (`Status Sistem` menampilkan server mati)
14. Required permission revoked (`hasRequiredPermissions = false` -> tanpa retry)

## Template Laporan Uji Perangkat Fisik

Isi tabel ini setelah melakukan uji coba langsung di mobil:

- **Model Smartphone:** _(contoh: Samsung / Xiaomi / Pixel ...)_
- **Versi Android:** Android 13
- **Versi Aplikasi:** Ertiga Connect v0.1.0
- **Transport:** USB / Wireless
- **Status Aplikasi Head Unit:** EasyConnection terbuka / background
- **Hasil Koneksi:** Berhasil / Gagal (sertakan pesan error)
- **Input Sentuh (Touch):** Responsif / Tidak akurat / Tidak merespons
- **Perilaku Audio:** Bluetooth mobil / Speaker HP / Tidak ada suara
- **Hasil Auto Reconnect:** Berhasil menyambung ulang / Gagal
- **Log & Catatan Keterbatasan:** _(salin ringkasan dari Connection Diagnostics)_
