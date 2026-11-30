package dev.caraalink.connection

import dev.caraalink.wireless.NearbyDevice
import dev.caraalink.wireless.RememberedCar

/**
 * Lifecycle state of the USB/wireless link to the head unit. Shared between
 * the foreground service, diagnostics, and transports.
 */
enum class ConnectionPhase {
    DISCONNECTED,
    ATTACHED,
    SNIFFING,
    STREAMING,
    RECONNECTING,
    ERROR,
}

enum class CarLink { NONE, CABLE, WIRELESS }

/** Wireless progress for Home; IDLE once connected or when nothing is happening. */
enum class WirelessPhase { IDLE, SEARCHING, CONNECTING, NOT_FOUND, FAILED, RECONNECTING, WIFI_OFF }

/** Explicit high-level state machine for ConnectionManager and the UI. */
enum class ManagedConnectionState {
    IDLE,
    INITIALIZING,
    DISCOVERING,
    DEVICE_FOUND,
    CONNECTING,
    CONNECTED_USB,
    CONNECTED_WIRELESS,
    DISCONNECTING,
    DISCONNECTED,
    RECONNECTING,
    ERROR,
    PERMISSION_REQUIRED,
}

enum class PreferredConnectionMode {
    AUTOMATIC,
    USB_PREFERRED,
    WIRELESS_PREFERRED,
}

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class RecentConnectionResult {
    SUCCESS,
    FAILED,
    DISCONNECTED,
}

data class RecentConnection(
    val deviceName: String,
    val deviceAddress: String?,
    val transport: CarLink,
    val timestampMs: Long,
    val result: RecentConnectionResult,
)

data class SystemStatus(
    val aaServerRunning: Boolean = false,
    val bluetoothAvailable: Boolean = false,
    val bluetoothEnabled: Boolean = false,
    val wifiEnabled: Boolean = false,
    val usbAttached: Boolean = false,
    val usbAccessoryName: String? = null,
)

data class ConnectionManagerUiState(
    val state: ManagedConnectionState = ManagedConnectionState.IDLE,
    val transport: CarLink = CarLink.NONE,
    val deviceName: String? = null,
    val connectedSinceMs: Long? = null,
    val reconnectAttempt: Int = 0,
    val maxReconnectAttempts: Int = 5,
    val nextRetryDelayMs: Long? = null,
    val errorMessage: String? = null,
    val wifiOff: Boolean = false,
    val suggestion: NearbyDevice? = null,
    val recentConnection: RecentConnection? = null,
    val rememberedCar: RememberedCar? = null,
    val systemStatus: SystemStatus = SystemStatus(),
    val autoConnect: Boolean = true,
    val autoReconnect: Boolean = true,
    val preferredMode: PreferredConnectionMode = PreferredConnectionMode.AUTOMATIC,
    val timeoutSeconds: Int = 30,
    val diagnosticLogging: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
)

data class ConnectionSnapshot(
    val phase: ConnectionPhase = ConnectionPhase.DISCONNECTED,
    val accessoryManufacturer: String? = null,
    val accessoryModel: String? = null,
    val bytesRead: Long = 0,
    val bytesWritten: Long = 0,
    val lastError: String? = null,
    val reconnectAttempts: Int = 0,
    val carName: String? = null,
    val link: CarLink = CarLink.NONE,
    val wireless: WirelessPhase = WirelessPhase.IDLE,
    /** A device with the remembered car's name but another address, offered as a one-tap choice. */
    val suggestion: NearbyDevice? = null,
    /** The car the wireless search is for; kept after NOT_FOUND or FAILED so Try again retries it. */
    val target: RememberedCar? = null,
)

/**
 * Process-wide holder for [ConnectionSnapshot].
 */
object ConnectionStateHolder {
    @Volatile
    var snapshot: ConnectionSnapshot = ConnectionSnapshot()
        private set

    private val listeners = mutableListOf<(ConnectionSnapshot) -> Unit>()

    @Synchronized
    fun update(transform: (ConnectionSnapshot) -> ConnectionSnapshot) {
        snapshot = transform(snapshot)
        listeners.toList().forEach { it(snapshot) }
    }

    @Synchronized
    fun addListener(listener: (ConnectionSnapshot) -> Unit) {
        listeners.add(listener)
    }

    @Synchronized
    fun removeListener(listener: (ConnectionSnapshot) -> Unit) {
        listeners.remove(listener)
    }
}
