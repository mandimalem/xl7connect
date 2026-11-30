# Connection Manager & Auto Reconnect

## State Machine (`ManagedConnectionState`)

`ConnectionManager` mengekspos `StateFlow<ConnectionManagerUiState>` dengan state eksplisit:

- `IDLE`: Tidak ada sesi aktif, siap menerima koneksi.
- `INITIALIZING`: Memulai sesi USB atau menyiapkan transport.
- `DISCOVERING`: Memindai Head Unit melalui Wi-Fi Direct.
- `DEVICE_FOUND`: Perangkat target ditemukan.
- `CONNECTING`: Proses handshake / pembukaan sesi berlangsung.
- `CONNECTED_USB`: Proyeksi aktif melalui kabel USB.
- `CONNECTED_WIRELESS`: Proyeksi aktif melalui Wi-Fi Direct.
- `DISCONNECTING`: Pengguna meminta pemutusan koneksi.
- `DISCONNECTED`: Koneksi terputus secara bersih oleh pengguna.
- `RECONNECTING`: Pemulihan otomatis sedang berjalan.
- `ERROR`: Koneksi gagal atau batas percobaan reconnect tercapai.
- `PERMISSION_REQUIRED`: Izin USB atau Nearby Wi-Fi/Lokasi belum tersedia.

## Pencegahan Konflik & Duplikasi

- `ConnectionManager.connect()` memeriksa `isBusyOrConnected(state)` agar tidak memicu dua sesi bersamaan.
- Jika kabel USB terpasang saat sesi Wireless aktif, `UsbLinkForegroundService.beginSession()` mengambil alih tanpa mematikan server Android Auto secara tidak perlu.

## Kebijakan Auto Reconnect (`ReconnectPolicy`)

- **Pemicu yang diizinkan:** `UNEXPECTED_USB_DROP`, `WIRELESS_GROUP_LOST`, `SESSION_ENDED_UNEXPECTEDLY`, `TRANSPORT_IO_ERROR`, `CONNECTION_TIMEOUT`.
- **Pemicu yang dilarang:** `USER_DISCONNECT`, `AUTO_RECONNECT_DISABLED`, `EXPLICIT_STOP`, `PERMISSION_MISSING`, `UNSUPPORTED_DEVICE`.
- **Jadwal Exponential Backoff (+ ±15% jitter):**
  1. Percobaan 1: ~2 detik
  2. Percobaan 2: ~4 detik
  3. Percobaan 3: ~8 detik
  4. Percobaan 4: ~15 detik
  5. Percobaan 5+: ~30 detik
- Jumlah percobaan maksimum dapat dikonfigurasi di **Settings** (default: 5x). Untuk perangkat `QdTransport`, jeda minimum 6 detik tetap dijaga sesuai perilaku firmware QDLink.
