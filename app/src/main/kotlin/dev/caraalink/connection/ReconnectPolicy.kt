package dev.caraalink.connection

import kotlin.math.roundToLong
import kotlin.random.Random

/**
 * Reasons a connection may end or fail; determines whether [ReconnectPolicy] permits auto-reconnect.
 */
enum class ReconnectTrigger {
    UNEXPECTED_USB_DROP,
    WIRELESS_GROUP_LOST,
    SESSION_ENDED_UNEXPECTEDLY,
    TRANSPORT_IO_ERROR,
    CONNECTION_TIMEOUT,
    USER_DISCONNECT,
    AUTO_RECONNECT_DISABLED,
    EXPLICIT_STOP,
    PERMISSION_MISSING,
    UNSUPPORTED_DEVICE,
}

/**
 * Conservative exponential-backoff reconnect policy with jitter and a hard attempt cap.
 *
 * Schedule:
 * - Attempt 1: ~2 s
 * - Attempt 2: ~4 s
 * - Attempt 3: ~8 s
 * - Attempt 4: ~15 s
 * - Attempt 5+: ~30 s
 */
object ReconnectPolicy {

    private val BASE_DELAYS_MS = longArrayOf(2_000L, 4_000L, 8_000L, 15_000L, 30_000L)

    fun shouldReconnect(
        trigger: ReconnectTrigger,
        autoReconnectEnabled: Boolean,
        hasRequiredPermissions: Boolean,
        supportedTransport: Boolean,
        currentAttempt: Int,
        maxAttempts: Int,
    ): Boolean {
        if (!autoReconnectEnabled) return false
        if (!hasRequiredPermissions) return false
        if (!supportedTransport) return false
        if (currentAttempt >= maxAttempts) return false
        return when (trigger) {
            ReconnectTrigger.UNEXPECTED_USB_DROP,
            ReconnectTrigger.WIRELESS_GROUP_LOST,
            ReconnectTrigger.SESSION_ENDED_UNEXPECTEDLY,
            ReconnectTrigger.TRANSPORT_IO_ERROR,
            ReconnectTrigger.CONNECTION_TIMEOUT -> true

            ReconnectTrigger.USER_DISCONNECT,
            ReconnectTrigger.AUTO_RECONNECT_DISABLED,
            ReconnectTrigger.EXPLICIT_STOP,
            ReconnectTrigger.PERMISSION_MISSING,
            ReconnectTrigger.UNSUPPORTED_DEVICE -> false
        }
    }

    /**
     * Computes backoff delay in milliseconds for 1-based [attemptNumber] with ±15% jitter.
     */
    fun delayForAttempt(
        attemptNumber: Int,
        jitterFactor: Double = Random.nextDouble(-0.15, 0.15),
    ): Long {
        val index = (attemptNumber - 1).coerceIn(0, BASE_DELAYS_MS.lastIndex)
        val base = BASE_DELAYS_MS[index]
        val clampedJitter = jitterFactor.coerceIn(-0.15, 0.15)
        return (base * (1.0 + clampedJitter)).roundToLong().coerceAtLeast(1_000L)
    }
}
