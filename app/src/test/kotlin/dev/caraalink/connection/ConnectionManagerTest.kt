package dev.caraalink.connection

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectionManagerTest {

    @Test
    fun mapsUsbAndWirelessStatesAccurately() {
        assertEquals(
            ManagedConnectionState.IDLE,
            ConnectionManager.mapSnapshotToState(ConnectionSnapshot(), manualDisconnect = false),
        )
        assertEquals(
            ManagedConnectionState.CONNECTED_USB,
            ConnectionManager.mapSnapshotToState(
                ConnectionSnapshot(phase = ConnectionPhase.STREAMING, link = CarLink.CABLE),
                manualDisconnect = false,
            ),
        )
        assertEquals(
            ManagedConnectionState.CONNECTED_WIRELESS,
            ConnectionManager.mapSnapshotToState(
                ConnectionSnapshot(phase = ConnectionPhase.STREAMING, link = CarLink.WIRELESS),
                manualDisconnect = false,
            ),
        )
        assertEquals(
            ManagedConnectionState.DISCOVERING,
            ConnectionManager.mapSnapshotToState(
                ConnectionSnapshot(link = CarLink.WIRELESS, wireless = WirelessPhase.SEARCHING),
                manualDisconnect = false,
            ),
        )
        assertEquals(
            ManagedConnectionState.CONNECTING,
            ConnectionManager.mapSnapshotToState(
                ConnectionSnapshot(link = CarLink.WIRELESS, wireless = WirelessPhase.CONNECTING),
                manualDisconnect = false,
            ),
        )
        assertEquals(
            ManagedConnectionState.RECONNECTING,
            ConnectionManager.mapSnapshotToState(
                ConnectionSnapshot(phase = ConnectionPhase.RECONNECTING, link = CarLink.CABLE, reconnectAttempts = 2),
                manualDisconnect = false,
            ),
        )
        assertEquals(
            ManagedConnectionState.ERROR,
            ConnectionManager.mapSnapshotToState(
                ConnectionSnapshot(link = CarLink.WIRELESS, wireless = WirelessPhase.NOT_FOUND),
                manualDisconnect = false,
            ),
        )
    }

    @Test
    fun manualDisconnectMapsErrorOrIdleToDisconnected() {
        assertEquals(
            ManagedConnectionState.DISCONNECTED,
            ConnectionManager.mapSnapshotToState(
                ConnectionSnapshot(phase = ConnectionPhase.ERROR, lastError = "stopped by user"),
                manualDisconnect = true,
            ),
        )
        assertEquals(
            ManagedConnectionState.DISCONNECTED,
            ConnectionManager.mapSnapshotToState(
                ConnectionSnapshot(phase = ConnectionPhase.DISCONNECTED, link = CarLink.NONE),
                manualDisconnect = true,
            ),
        )
    }

    @Test
    fun preventsDuplicateSimultaneousConnectionAttempts() {
        assertTrue(ConnectionManager.isBusyOrConnected(ManagedConnectionState.INITIALIZING))
        assertTrue(ConnectionManager.isBusyOrConnected(ManagedConnectionState.DISCOVERING))
        assertTrue(ConnectionManager.isBusyOrConnected(ManagedConnectionState.CONNECTING))
        assertTrue(ConnectionManager.isBusyOrConnected(ManagedConnectionState.CONNECTED_USB))
        assertTrue(ConnectionManager.isBusyOrConnected(ManagedConnectionState.CONNECTED_WIRELESS))
        assertTrue(ConnectionManager.isBusyOrConnected(ManagedConnectionState.RECONNECTING))

        assertFalse(ConnectionManager.isBusyOrConnected(ManagedConnectionState.IDLE))
        assertFalse(ConnectionManager.isBusyOrConnected(ManagedConnectionState.DISCONNECTED))
        assertFalse(ConnectionManager.isBusyOrConnected(ManagedConnectionState.ERROR))
    }
}
