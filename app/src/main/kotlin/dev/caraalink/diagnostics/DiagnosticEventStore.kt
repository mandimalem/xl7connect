package dev.caraalink.diagnostics

import android.content.Context
import android.os.Build
import dev.caraalink.BuildConfig
import dev.caraalink.connection.CarLink
import dev.caraalink.connection.ConnectionRepository
import dev.caraalink.connection.ManagedConnectionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DiagnosticEvent(
    val timestampMs: Long,
    val category: String,
    val message: String,
    val state: ManagedConnectionState,
    val transport: CarLink,
)

/**
 * In-memory ring buffer + file logger for structured connection diagnostics.
 * Never logs credentials, tokens, or raw stack traces.
 */
object DiagnosticEventStore {

    private const val MAX_EVENTS = 300
    private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    private val lock = Any()
    private val buffer = ArrayDeque<DiagnosticEvent>(MAX_EVENTS)
    private val _events = MutableStateFlow<List<DiagnosticEvent>>(emptyList())
    val events: StateFlow<List<DiagnosticEvent>> = _events.asStateFlow()

    @Volatile
    private var fileLogger: DiagnosticLogger? = null

    fun init(context: Context) {
        if (fileLogger == null) {
            fileLogger = DiagnosticLogger(context.applicationContext, "conn-mgr")
        }
    }

    fun record(
        context: Context,
        category: String,
        message: String,
        state: ManagedConnectionState,
        transport: CarLink,
    ) {
        if (!ConnectionRepository.isDiagnosticLoggingEnabled(context)) return
        init(context)
        val event = DiagnosticEvent(
            timestampMs = System.currentTimeMillis(),
            category = category,
            message = message,
            state = state,
            transport = transport,
        )
        synchronized(lock) {
            if (buffer.size >= MAX_EVENTS) buffer.removeFirst()
            buffer.addLast(event)
            _events.value = buffer.toList()
        }
        fileLogger?.log("[$category] state=$state transport=$transport | $message")
    }

    fun clear(context: Context) {
        synchronized(lock) {
            buffer.clear()
            _events.value = emptyList()
        }
        runCatching {
            val latest = fileLogger?.latestLogFile()
            latest?.parentFile?.listFiles()?.forEach { file ->
                if (file != latest) {
                    file.delete()
                }
            }
        }
    }

    fun formatReport(
        currentState: ManagedConnectionState,
        transport: CarLink,
        deviceName: String?,
    ): String = buildString {
        appendLine("=== Ertiga Connect Diagnostics ===")
        appendLine("App Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) [${BuildConfig.GIT_SHA}]")
        appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE}, SDK ${Build.VERSION.SDK_INT})")
        appendLine("State: $currentState | Transport: $transport | Target: ${deviceName ?: "-"}")
        appendLine("Events (${_events.value.size}):")
        synchronized(lock) {
            for (e in buffer) {
                val ts = timeFormat.format(Date(e.timestampMs))
                appendLine("$ts [${e.category}] (${e.state}/${e.transport}) ${e.message}")
            }
        }
    }
}
