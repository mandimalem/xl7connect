package dev.caraalink.connection

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.usb.UsbAccessory
import android.hardware.usb.UsbManager
import android.net.wifi.WifiManager
import android.os.Build
import dev.caraalink.aa.AndroidAutoServer
import dev.caraalink.diagnostics.DiagnosticEventStore
import dev.caraalink.service.UsbLinkForegroundService
import dev.caraalink.wireless.RememberedCar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Coordinates connection lifecycle, transport selection, preferences, diagnostics,
 * and Auto Connect / Auto Reconnect state transitions without placing logic inside UI composables.
 */
object ConnectionManager {

    private val initialized = AtomicBoolean(false)
    private lateinit var appContext: Context

    private val _uiState = MutableStateFlow(ConnectionManagerUiState())
    val uiState: StateFlow<ConnectionManagerUiState> = _uiState.asStateFlow()

    @Volatile
    var manualDisconnectRequested: Boolean = false
        private set

    @Volatile
    private var lastSnapshot: ConnectionSnapshot = ConnectionSnapshot()

    fun init(context: Context) {
        if (!initialized.compareAndSet(false, true)) return
        appContext = context.applicationContext
        DiagnosticEventStore.init(appContext)
        reloadPreferences()
        ConnectionStateHolder.addListener { snapshot ->
            onSnapshotChanged(snapshot)
        }
        onSnapshotChanged(ConnectionStateHolder.snapshot)
        refreshSystemStatus()
    }

    fun reloadPreferences() {
        if (!::appContext.isInitialized) return
        _uiState.update { current ->
            current.copy(
                autoConnect = ConnectionRepository.isAutoConnectEnabled(appContext),
                autoReconnect = ConnectionRepository.isAutoReconnectEnabled(appContext),
                preferredMode = ConnectionRepository.getPreferredMode(appContext),
                timeoutSeconds = ConnectionRepository.getTimeoutSeconds(appContext),
                maxReconnectAttempts = ConnectionRepository.getMaxReconnectAttempts(appContext),
                diagnosticLogging = ConnectionRepository.isDiagnosticLoggingEnabled(appContext),
                themeMode = ConnectionRepository.getThemeMode(appContext),
                recentConnection = ConnectionRepository.getRecentConnection(appContext),
                rememberedCar = ConnectionRepository.getRememberedCar(appContext),
            )
        }
    }

    fun refreshSystemStatus(aaServerRunning: Boolean? = null) {
        if (!::appContext.isInitialized) return
        val aaRunning = aaServerRunning ?: AndroidAutoServer.isRunning()
        val btManager = appContext.getSystemService(BluetoothManager::class.java)
        val btAdapter: BluetoothAdapter? = btManager?.adapter
        val btAvailable = btAdapter != null
        val btEnabled = runCatching { btAdapter?.isEnabled == true }.getOrDefault(false)
        val wifiEnabled = runCatching {
            appContext.getSystemService(WifiManager::class.java)?.isWifiEnabled == true
        }.getOrDefault(false)
        val usbManager = appContext.getSystemService(UsbManager::class.java)
        val accessory = runCatching { usbManager?.accessoryList?.firstOrNull() }.getOrNull()

        _uiState.update { current ->
            current.copy(
                systemStatus = SystemStatus(
                    aaServerRunning = aaRunning,
                    bluetoothAvailable = btAvailable,
                    bluetoothEnabled = btEnabled,
                    wifiEnabled = wifiEnabled,
                    usbAttached = accessory != null,
                    usbAccessoryName = accessory?.let { "${it.manufacturer} ${it.model}".trim() },
                ),
            )
        }
    }

    private fun onSnapshotChanged(snapshot: ConnectionSnapshot) {
        val prevState = _uiState.value.state
        val newState = mapSnapshotToState(snapshot, manualDisconnectRequested)
        val now = System.currentTimeMillis()
        val isConnectedNow = newState == ManagedConnectionState.CONNECTED_USB ||
            newState == ManagedConnectionState.CONNECTED_WIRELESS
        val wasConnected = prevState == ManagedConnectionState.CONNECTED_USB ||
            prevState == ManagedConnectionState.CONNECTED_WIRELESS

        val connectedSince = when {
            isConnectedNow && !wasConnected -> now
            isConnectedNow -> _uiState.value.connectedSinceMs ?: now
            else -> null
        }

        val deviceName = dev.caraalink.settings.AppSettings.customCarName(appContext).takeIf { it.isNotBlank() }
            ?: snapshot.carName
            ?: snapshot.target?.name
            ?: snapshot.accessoryModel?.let { "${snapshot.accessoryManufacturer.orEmpty()} $it".trim() }

        if (prevState != newState) {
            DiagnosticEventStore.record(
                context = appContext,
                category = "STATE",
                message = "$prevState -> $newState (phase=${snapshot.phase}, wireless=${snapshot.wireless}, err=${snapshot.lastError ?: "-"})",
                state = newState,
                transport = snapshot.link,
            )
        }

        if (isConnectedNow && !wasConnected && deviceName != null) {
            val recent = RecentConnection(
                deviceName = deviceName,
                deviceAddress = snapshot.target?.address,
                transport = snapshot.link,
                timestampMs = now,
                result = RecentConnectionResult.SUCCESS,
            )
            ConnectionRepository.saveRecentConnection(appContext, recent)
            _uiState.update { it.copy(recentConnection = recent, rememberedCar = ConnectionRepository.getRememberedCar(appContext)) }
        } else if (newState == ManagedConnectionState.ERROR && prevState != ManagedConnectionState.ERROR && deviceName != null) {
            val recent = RecentConnection(
                deviceName = deviceName,
                deviceAddress = snapshot.target?.address,
                transport = snapshot.link,
                timestampMs = now,
                result = RecentConnectionResult.FAILED,
            )
            ConnectionRepository.saveRecentConnection(appContext, recent)
            _uiState.update { it.copy(recentConnection = recent) }
        }

        lastSnapshot = snapshot
        _uiState.update { current ->
            current.copy(
                state = newState,
                transport = snapshot.link,
                deviceName = deviceName,
                connectedSinceMs = connectedSince,
                reconnectAttempt = snapshot.reconnectAttempts,
                errorMessage = snapshot.lastError,
                wifiOff = snapshot.wireless == WirelessPhase.WIFI_OFF,
                suggestion = snapshot.suggestion,
                rememberedCar = ConnectionRepository.getRememberedCar(appContext),
            )
        }
    }

    /**
     * Initiates a connection using attached USB accessory if present and preferred, or wireless.
     * Prevents duplicate simultaneous connection attempts.
     */
    fun connect(context: Context): Boolean {
        val currentState = _uiState.value.state
        if (isBusyOrConnected(currentState)) return false

        manualDisconnectRequested = false
        val usbAccessory = findAttachedAccessory(context)
        val mode = ConnectionRepository.getPreferredMode(context)

        return when (mode) {
            PreferredConnectionMode.USB_PREFERRED -> {
                if (usbAccessory != null) {
                    connectUsb(context, usbAccessory)
                } else {
                    false
                }
            }
            PreferredConnectionMode.WIRELESS_PREFERRED -> {
                val car = ConnectionRepository.getRememberedCar(context)
                if (car != null && hasNearbyWifiPermission(context)) {
                    connectWireless(context, car.address, car.name)
                } else if (usbAccessory != null) {
                    connectUsb(context, usbAccessory)
                } else {
                    false
                }
            }
            PreferredConnectionMode.AUTOMATIC -> {
                if (usbAccessory != null) {
                    connectUsb(context, usbAccessory)
                } else {
                    val car = ConnectionRepository.getRememberedCar(context)
                    if (car != null && hasNearbyWifiPermission(context)) {
                        connectWireless(context, car.address, car.name)
                    } else {
                        false
                    }
                }
            }
        }
    }

    fun connectUsb(context: Context, accessory: UsbAccessory? = findAttachedAccessory(context)): Boolean {
        if (accessory == null) {
            DiagnosticEventStore.record(
                context, "USB", "Tidak ada USB accessory terdeteksi",
                _uiState.value.state, CarLink.NONE,
            )
            return false
        }
        val usbManager = context.getSystemService(UsbManager::class.java)
        if (usbManager != null && !usbManager.hasPermission(accessory)) {
            _uiState.update { it.copy(state = ManagedConnectionState.PERMISSION_REQUIRED, errorMessage = "Izin USB accessory diperlukan") }
            DiagnosticEventStore.record(
                context, "USB", "Izin USB accessory belum diberikan",
                ManagedConnectionState.PERMISSION_REQUIRED, CarLink.CABLE,
            )
            return false
        }
        manualDisconnectRequested = false
        DiagnosticEventStore.record(
            context, "USB", "Memulai sesi USB: ${accessory.manufacturer}/${accessory.model}",
            ManagedConnectionState.INITIALIZING, CarLink.CABLE,
        )
        val intent = Intent(context, UsbLinkForegroundService::class.java)
            .setAction(UsbLinkForegroundService.ACTION_START_SESSION)
            .putExtra(UsbManager.EXTRA_ACCESSORY, accessory)
        context.startForegroundService(intent)
        return true
    }

    fun connectWireless(context: Context, address: String? = null, name: String? = null): Boolean {
        val currentState = _uiState.value.state
        if (currentState == ManagedConnectionState.CONNECTED_USB) return false
        if (!hasNearbyWifiPermission(context)) {
            _uiState.update { it.copy(state = ManagedConnectionState.PERMISSION_REQUIRED) }
            DiagnosticEventStore.record(
                context, "WIRELESS", "Izin Nearby Wi-Fi / Lokasi belum diberikan",
                ManagedConnectionState.PERMISSION_REQUIRED, CarLink.WIRELESS,
            )
            return false
        }
        manualDisconnectRequested = false
        DiagnosticEventStore.record(
            context, "WIRELESS", "Memulai pencarian/koneksi wireless ke ${name ?: address ?: "remembered"}",
            ManagedConnectionState.DISCOVERING, CarLink.WIRELESS,
        )
        val intent = Intent(context, UsbLinkForegroundService::class.java)
            .setAction(UsbLinkForegroundService.ACTION_START_WIRELESS)
        if (address != null) {
            intent.putExtra(UsbLinkForegroundService.EXTRA_CAR_ADDRESS, address)
            intent.putExtra(UsbLinkForegroundService.EXTRA_CAR_NAME, name)
        }
        context.startForegroundService(intent)
        return true
    }

    fun disconnect(context: Context) {
        manualDisconnectRequested = true
        _uiState.update { it.copy(state = ManagedConnectionState.DISCONNECTING) }
        DiagnosticEventStore.record(
            context, "USER", "Koneksi diputuskan oleh pengguna",
            ManagedConnectionState.DISCONNECTING, _uiState.value.transport,
        )
        context.startService(
            Intent(context, UsbLinkForegroundService::class.java).setAction(UsbLinkForegroundService.ACTION_STOP),
        )
    }

    fun retry(context: Context): Boolean {
        manualDisconnectRequested = false
        val usbAccessory = findAttachedAccessory(context)
        if (usbAccessory != null && _uiState.value.transport != CarLink.WIRELESS) {
            return connectUsb(context, usbAccessory)
        }
        val target = lastSnapshot.target ?: ConnectionRepository.getRememberedCar(context)
        if (target != null) {
            return connectWireless(context, target.address, target.name)
        }
        return false
    }

    fun maybeAutoConnect(context: Context) {
        if (!ConnectionRepository.isAutoConnectEnabled(context)) return
        val snapshot = ConnectionStateHolder.snapshot
        if (snapshot.link != CarLink.NONE || snapshot.phase == ConnectionPhase.STREAMING) return
        val mode = ConnectionRepository.getPreferredMode(context)
        if (mode == PreferredConnectionMode.USB_PREFERRED) return

        val car = ConnectionRepository.getRememberedCar(context) ?: return
        if (!hasNearbyWifiPermission(context)) return
        if (snapshot.wireless in setOf(WirelessPhase.IDLE, WirelessPhase.NOT_FOUND, WirelessPhase.FAILED, WirelessPhase.WIFI_OFF)) {
            connectWireless(context, car.address, car.name)
        }
    }

    fun setAutoConnect(context: Context, enabled: Boolean) {
        ConnectionRepository.setAutoConnectEnabled(context, enabled)
        _uiState.update { it.copy(autoConnect = enabled) }
    }

    fun setAutoReconnect(context: Context, enabled: Boolean) {
        ConnectionRepository.setAutoReconnectEnabled(context, enabled)
        _uiState.update { it.copy(autoReconnect = enabled) }
    }

    fun setPreferredMode(context: Context, mode: PreferredConnectionMode) {
        ConnectionRepository.setPreferredMode(context, mode)
        _uiState.update { it.copy(preferredMode = mode) }
    }

    fun setTimeoutSeconds(context: Context, seconds: Int) {
        ConnectionRepository.setTimeoutSeconds(context, seconds)
        _uiState.update { it.copy(timeoutSeconds = ConnectionRepository.getTimeoutSeconds(context)) }
    }

    fun setMaxReconnectAttempts(context: Context, attempts: Int) {
        ConnectionRepository.setMaxReconnectAttempts(context, attempts)
        _uiState.update { it.copy(maxReconnectAttempts = ConnectionRepository.getMaxReconnectAttempts(context)) }
    }

    fun setDiagnosticLogging(context: Context, enabled: Boolean) {
        ConnectionRepository.setDiagnosticLoggingEnabled(context, enabled)
        _uiState.update { it.copy(diagnosticLogging = enabled) }
    }

    fun setThemeMode(context: Context, mode: AppThemeMode) {
        ConnectionRepository.setThemeMode(context, mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun forgetRememberedCar(context: Context) {
        ConnectionRepository.setRememberedCar(context, null)
        _uiState.update { it.copy(rememberedCar = null) }
    }

    fun findAttachedAccessory(context: Context): UsbAccessory? =
        runCatching { context.getSystemService(UsbManager::class.java)?.accessoryList?.firstOrNull() }.getOrNull()

    fun hasNearbyWifiPermission(context: Context): Boolean {
        val perm = if (Build.VERSION.SDK_INT >= 33) {
            Manifest.permission.NEARBY_WIFI_DEVICES
        } else {
            Manifest.permission.ACCESS_FINE_LOCATION
        }
        return context.checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED
    }

    internal fun isBusyOrConnected(state: ManagedConnectionState): Boolean =
        state in setOf(
            ManagedConnectionState.INITIALIZING,
            ManagedConnectionState.DISCOVERING,
            ManagedConnectionState.DEVICE_FOUND,
            ManagedConnectionState.CONNECTING,
            ManagedConnectionState.CONNECTED_USB,
            ManagedConnectionState.CONNECTED_WIRELESS,
            ManagedConnectionState.RECONNECTING,
        )

    internal fun mapSnapshotToState(
        snapshot: ConnectionSnapshot,
        manualDisconnect: Boolean,
    ): ManagedConnectionState = when {
        snapshot.phase == ConnectionPhase.STREAMING && snapshot.link == CarLink.CABLE ->
            ManagedConnectionState.CONNECTED_USB
        snapshot.phase == ConnectionPhase.STREAMING && snapshot.link == CarLink.WIRELESS ->
            ManagedConnectionState.CONNECTED_WIRELESS
        snapshot.phase == ConnectionPhase.RECONNECTING || snapshot.wireless == WirelessPhase.RECONNECTING ->
            ManagedConnectionState.RECONNECTING
        snapshot.wireless == WirelessPhase.SEARCHING ->
            ManagedConnectionState.DISCOVERING
        snapshot.wireless == WirelessPhase.CONNECTING ->
            ManagedConnectionState.CONNECTING
        snapshot.phase == ConnectionPhase.ATTACHED ->
            ManagedConnectionState.CONNECTING
        snapshot.wireless == WirelessPhase.NOT_FOUND || snapshot.wireless == WirelessPhase.FAILED ||
            snapshot.wireless == WirelessPhase.WIFI_OFF ->
            ManagedConnectionState.ERROR
        snapshot.phase == ConnectionPhase.ERROR ->
            if (manualDisconnect) ManagedConnectionState.DISCONNECTED else ManagedConnectionState.ERROR
        snapshot.link == CarLink.NONE && snapshot.phase == ConnectionPhase.DISCONNECTED ->
            if (manualDisconnect) ManagedConnectionState.DISCONNECTED else ManagedConnectionState.IDLE
        else -> ManagedConnectionState.IDLE
    }
}
