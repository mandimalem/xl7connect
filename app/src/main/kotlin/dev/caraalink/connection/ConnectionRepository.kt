package dev.caraalink.connection

import android.content.Context
import androidx.preference.PreferenceManager
import dev.caraalink.settings.AppSettings
import dev.caraalink.wireless.RememberedCar

/**
 * Persists Connection Manager preferences, theme selection, and recent connection metadata.
 */
object ConnectionRepository {

    private const val KEY_AUTO_CONNECT = "auto_connect_enabled"
    private const val KEY_AUTO_RECONNECT = "auto_reconnect_usb"
    private const val KEY_PREFERRED_MODE = "preferred_connection_mode"
    private const val KEY_TIMEOUT_SECONDS = "connection_timeout_sec"
    private const val KEY_MAX_RECONNECT_ATTEMPTS = "max_reconnect_attempts"
    private const val KEY_DIAGNOSTIC_LOGGING = "diagnostic_logging_enabled"
    private const val KEY_THEME_MODE = "app_theme_mode"

    private const val KEY_RECENT_NAME = "recent_conn_name"
    private const val KEY_RECENT_ADDRESS = "recent_conn_address"
    private const val KEY_RECENT_TRANSPORT = "recent_conn_transport"
    private const val KEY_RECENT_TIME = "recent_conn_time"
    private const val KEY_RECENT_RESULT = "recent_conn_result"

    private fun prefs(context: Context) =
        PreferenceManager.getDefaultSharedPreferences(context)

    fun isAutoConnectEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_AUTO_CONNECT, true)

    fun setAutoConnectEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_AUTO_CONNECT, enabled).apply()
    }

    fun isAutoReconnectEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_AUTO_RECONNECT, true)

    fun setAutoReconnectEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_AUTO_RECONNECT, enabled).apply()
    }

    fun getPreferredMode(context: Context): PreferredConnectionMode =
        when (prefs(context).getString(KEY_PREFERRED_MODE, "automatic")) {
            "usb" -> PreferredConnectionMode.USB_PREFERRED
            "wireless" -> PreferredConnectionMode.WIRELESS_PREFERRED
            else -> PreferredConnectionMode.AUTOMATIC
        }

    fun setPreferredMode(context: Context, mode: PreferredConnectionMode) {
        val value = when (mode) {
            PreferredConnectionMode.AUTOMATIC -> "automatic"
            PreferredConnectionMode.USB_PREFERRED -> "usb"
            PreferredConnectionMode.WIRELESS_PREFERRED -> "wireless"
        }
        prefs(context).edit().putString(KEY_PREFERRED_MODE, value).apply()
    }

    fun getTimeoutSeconds(context: Context): Int =
        prefs(context).getInt(KEY_TIMEOUT_SECONDS, 30).coerceIn(10, 120)

    fun setTimeoutSeconds(context: Context, seconds: Int) {
        prefs(context).edit().putInt(KEY_TIMEOUT_SECONDS, seconds.coerceIn(10, 120)).apply()
    }

    fun getMaxReconnectAttempts(context: Context): Int =
        prefs(context).getInt(KEY_MAX_RECONNECT_ATTEMPTS, 5).coerceIn(1, 10)

    fun setMaxReconnectAttempts(context: Context, attempts: Int) {
        prefs(context).edit().putInt(KEY_MAX_RECONNECT_ATTEMPTS, attempts.coerceIn(1, 10)).apply()
    }

    fun isDiagnosticLoggingEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_DIAGNOSTIC_LOGGING, true)

    fun setDiagnosticLoggingEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_DIAGNOSTIC_LOGGING, enabled).apply()
    }

    fun getThemeMode(context: Context): AppThemeMode =
        when (prefs(context).getString(KEY_THEME_MODE, "system")) {
            "light" -> AppThemeMode.LIGHT
            "dark" -> AppThemeMode.DARK
            else -> AppThemeMode.SYSTEM
        }

    fun setThemeMode(context: Context, mode: AppThemeMode) {
        val value = when (mode) {
            AppThemeMode.SYSTEM -> "system"
            AppThemeMode.LIGHT -> "light"
            AppThemeMode.DARK -> "dark"
        }
        prefs(context).edit().putString(KEY_THEME_MODE, value).apply()
    }

    fun getRememberedCar(context: Context): RememberedCar? =
        AppSettings.wirelessCar(context)

    fun setRememberedCar(context: Context, car: RememberedCar?) {
        AppSettings.setWirelessCar(context, car)
    }

    fun getRecentConnection(context: Context): RecentConnection? {
        val p = prefs(context)
        val name = p.getString(KEY_RECENT_NAME, null) ?: return null
        val time = p.getLong(KEY_RECENT_TIME, 0L)
        if (time <= 0L) return null
        val transport = when (p.getString(KEY_RECENT_TRANSPORT, null)) {
            "CABLE" -> CarLink.CABLE
            "WIRELESS" -> CarLink.WIRELESS
            else -> CarLink.NONE
        }
        val result = when (p.getString(KEY_RECENT_RESULT, null)) {
            "SUCCESS" -> RecentConnectionResult.SUCCESS
            "FAILED" -> RecentConnectionResult.FAILED
            else -> RecentConnectionResult.DISCONNECTED
        }
        return RecentConnection(
            deviceName = name,
            deviceAddress = p.getString(KEY_RECENT_ADDRESS, null),
            transport = transport,
            timestampMs = time,
            result = result,
        )
    }

    fun saveRecentConnection(context: Context, recent: RecentConnection) {
        prefs(context).edit()
            .putString(KEY_RECENT_NAME, recent.deviceName)
            .putString(KEY_RECENT_ADDRESS, recent.deviceAddress)
            .putString(KEY_RECENT_TRANSPORT, recent.transport.name)
            .putLong(KEY_RECENT_TIME, recent.timestampMs)
            .putString(KEY_RECENT_RESULT, recent.result.name)
            .apply()
    }
}
