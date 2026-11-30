# Arsitektur Ertiga Connect

Ertiga Connect mempertahankan mesin protokol dan transport asli dari **AA-Bridge** (`CarSession`, `AdbTransport`, `QdTransport`, `SocketTransport`, `AndroidAutoServer`, `WirelessLink`) sambil menambahkan lapisan manajemen koneksi terpusat dan antarmuka Jetpack Compose modern.

## Modul & Paket Utama

| Paket / Modul | Peran |
|---|---|
| `:protocol` (`dev.caraalink.protocol`) | Definisi protokol wire CarbitLink / EasyConnection. |
| `dev.caraalink.aa` | Siklus hidup server Android Auto lokal, TLS channel, video/audio, dan probe. |
| `dev.caraalink.link` | Sesi proyeksi (`CarSession`), transport (`AdbTransport`, `QdTransport`, `SocketTransport`), dan channel kontrol/data. |
| `dev.caraalink.wireless` | Penemuan perangkat Wi-Fi Direct (`WirelessLink`, `NearbyDevices`, `CarHello`). |
| `dev.caraalink.connection` | `ConnectionManager`, `ConnectionRepository`, `ReconnectPolicy`, dan `ConnectionState` (`ManagedConnectionState`). |
| `dev.caraalink.diagnostics` | `DiagnosticEventStore`, `DiagnosticLogger`, dan log crash lokal. |
| `dev.caraalink.service` | `UsbLinkForegroundService` untuk menjaga sesi USB & Wireless tetap hidup di background. |
| `dev.caraalink.ui` | Antarmuka Jetpack Compose: `HomeScreen`, `ConnectionScreen`, `SettingsScreen`, `DiagnosticsScreen`, `AboutScreen`, `LicensesScreen`. |

## Alur Data

```text
UI (Home / Connection / Settings)
   │  collectAsState(ConnectionManager.uiState)
   ▼
ConnectionManager ──► ConnectionRepository (SharedPreferences)
   │  startForegroundService / ACTION_STOP / ACTION_RETRY
   ▼
UsbLinkForegroundService
   ├── USB: UsbAccessoryConnection ─► AdbTransport / QdTransport ─► CarSession
   └── Wireless: WirelessLink (Wi-Fi Direct) ─► CarHello ─► SocketTransport ─► CarSession
   │
   ▼
ConnectionStateHolder.snapshot ──► ConnectionManager ──► DiagnosticEventStore
```
