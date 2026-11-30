package dev.caraalink.connection

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReconnectPolicyTest {

    @Test
    fun reconnectsForUnexpectedDropsWhenEnabledAndWithinLimit() {
        val eligibleTriggers = listOf(
            ReconnectTrigger.UNEXPECTED_USB_DROP,
            ReconnectTrigger.WIRELESS_GROUP_LOST,
            ReconnectTrigger.SESSION_ENDED_UNEXPECTEDLY,
            ReconnectTrigger.TRANSPORT_IO_ERROR,
            ReconnectTrigger.CONNECTION_TIMEOUT,
        )
        for (trigger in eligibleTriggers) {
            assertTrue(
                "Expected reconnect for $trigger",
                ReconnectPolicy.shouldReconnect(
                    trigger = trigger,
                    autoReconnectEnabled = true,
                    hasRequiredPermissions = true,
                    supportedTransport = true,
                    currentAttempt = 0,
                    maxAttempts = 5,
                ),
            )
        }
    }

    @Test
    fun neverReconnectsOnUserDisconnectOrMissingPermissionsOrDisabled() {
        assertFalse(
            ReconnectPolicy.shouldReconnect(
                trigger = ReconnectTrigger.USER_DISCONNECT,
                autoReconnectEnabled = true,
                hasRequiredPermissions = true,
                supportedTransport = true,
                currentAttempt = 0,
                maxAttempts = 5,
            ),
        )
        assertFalse(
            ReconnectPolicy.shouldReconnect(
                trigger = ReconnectTrigger.EXPLICIT_STOP,
                autoReconnectEnabled = true,
                hasRequiredPermissions = true,
                supportedTransport = true,
                currentAttempt = 0,
                maxAttempts = 5,
            ),
        )
        assertFalse(
            ReconnectPolicy.shouldReconnect(
                trigger = ReconnectTrigger.UNEXPECTED_USB_DROP,
                autoReconnectEnabled = false,
                hasRequiredPermissions = true,
                supportedTransport = true,
                currentAttempt = 0,
                maxAttempts = 5,
            ),
        )
        assertFalse(
            ReconnectPolicy.shouldReconnect(
                trigger = ReconnectTrigger.WIRELESS_GROUP_LOST,
                autoReconnectEnabled = true,
                hasRequiredPermissions = false,
                supportedTransport = true,
                currentAttempt = 0,
                maxAttempts = 5,
            ),
        )
        assertFalse(
            ReconnectPolicy.shouldReconnect(
                trigger = ReconnectTrigger.TRANSPORT_IO_ERROR,
                autoReconnectEnabled = true,
                hasRequiredPermissions = true,
                supportedTransport = false,
                currentAttempt = 0,
                maxAttempts = 5,
            ),
        )
    }

    @Test
    fun stopsWhenMaxAttemptsReached() {
        assertFalse(
            ReconnectPolicy.shouldReconnect(
                trigger = ReconnectTrigger.TRANSPORT_IO_ERROR,
                autoReconnectEnabled = true,
                hasRequiredPermissions = true,
                supportedTransport = true,
                currentAttempt = 5,
                maxAttempts = 5,
            ),
        )
    }

    @Test
    fun exponentialBackoffScheduleMatchesSpec() {
        assertEquals(2_000L, ReconnectPolicy.delayForAttempt(1, jitterFactor = 0.0))
        assertEquals(4_000L, ReconnectPolicy.delayForAttempt(2, jitterFactor = 0.0))
        assertEquals(8_000L, ReconnectPolicy.delayForAttempt(3, jitterFactor = 0.0))
        assertEquals(15_000L, ReconnectPolicy.delayForAttempt(4, jitterFactor = 0.0))
        assertEquals(30_000L, ReconnectPolicy.delayForAttempt(5, jitterFactor = 0.0))
        assertEquals(30_000L, ReconnectPolicy.delayForAttempt(6, jitterFactor = 0.0))

        // Verify jitter bounds stay within +/- 15%
        val minAttempt2 = ReconnectPolicy.delayForAttempt(2, jitterFactor = -0.15)
        val maxAttempt2 = ReconnectPolicy.delayForAttempt(2, jitterFactor = 0.15)
        assertEquals(3_400L, minAttempt2)
        assertEquals(4_600L, maxAttempt2)
    }
}
