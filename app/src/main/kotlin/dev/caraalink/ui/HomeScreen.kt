package dev.caraalink.ui

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import dev.caraalink.BuildConfig
import dev.caraalink.R
import dev.caraalink.aa.AndroidAutoServer
import dev.caraalink.connection.CarLink
import dev.caraalink.connection.ConnectionManager
import dev.caraalink.connection.ConnectionManagerUiState
import dev.caraalink.connection.ManagedConnectionState
import dev.caraalink.connection.RecentConnectionResult
import dev.caraalink.service.UsbLinkForegroundService
import dev.caraalink.ui.theme.LocalErtigaColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val SERVER_POLL_MS = 2_000L

@Composable
fun rememberServerRunning(): Boolean {
    var running by remember { mutableStateOf(false) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                running = withContext(Dispatchers.IO) { AndroidAutoServer.isRunning() }
                ConnectionManager.refreshSystemStatus(running)
                delay(SERVER_POLL_MS)
            }
        }
    }
    return running
}

fun startWireless(context: Context, address: String? = null, name: String? = null) {
    val intent = Intent(context, UsbLinkForegroundService::class.java)
        .setAction(UsbLinkForegroundService.ACTION_START_WIRELESS)
    if (address != null) {
        intent.putExtra(UsbLinkForegroundService.EXTRA_CAR_ADDRESS, address)
            .putExtra(UsbLinkForegroundService.EXTRA_CAR_NAME, name)
    }
    context.startForegroundService(intent)
}

@Composable
fun HomeScreen(
    onOpenSettings: () -> Unit,
    onOpenNearby: () -> Unit,
    onOpenConnection: () -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalErtigaColors.current
    val uiState by ConnectionManager.uiState.collectAsState()
    val serverRunning = rememberServerRunning()

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val isConnected = uiState.state == ManagedConnectionState.CONNECTED_USB ||
        uiState.state == ManagedConnectionState.CONNECTED_WIRELESS
    LaunchedEffect(isConnected, uiState.connectedSinceMs) {
        while (isConnected) {
            nowMs = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        ErtigaBrandHeader(
            versionName = BuildConfig.VERSION_NAME,
            trailing = {
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.settings),
                        tint = colors.textSecondary,
                    )
                }
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ConnectionOverviewCard(
                uiState = uiState,
                serverRunning = serverRunning,
                nowMs = nowMs,
            )

            HomePrimaryActions(
                uiState = uiState,
                serverRunning = serverRunning,
                onOpenNearby = onOpenNearby,
                onOpenConnection = onOpenConnection,
            )

            uiState.suggestion?.let { found ->
                ErtigaCard(
                    borderColor = colors.accent.copy(alpha = 0.6f),
                    modifier = Modifier.clickable {
                        ConnectionManager.connectWireless(context, found.address, found.name)
                    },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painterResource(R.drawable.ic_car),
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.home_found_nearby, found.name),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary,
                        )
                    }
                }
            }

            SectionTitle(stringResource(R.string.home_quick_info))
            QuickInfoGrid(uiState)

            SectionTitle(stringResource(R.string.home_recent_connection))
            RecentConnectionCard(uiState)

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ConnectionOverviewCard(
    uiState: ConnectionManagerUiState,
    serverRunning: Boolean,
    nowMs: Long,
) {
    val colors = LocalErtigaColors.current
    val (statusLabel, dotColor) = when {
        !serverRunning && uiState.state == ManagedConnectionState.IDLE ->
            stringResource(R.string.home_needs_tap_title) to colors.warning
        uiState.state == ManagedConnectionState.CONNECTED_USB ->
            stringResource(R.string.state_connected_usb) to colors.success
        uiState.state == ManagedConnectionState.CONNECTED_WIRELESS ->
            stringResource(R.string.state_connected_wireless) to colors.success
        uiState.state == ManagedConnectionState.DISCOVERING ->
            stringResource(R.string.state_discovering) to colors.accent
        uiState.state == ManagedConnectionState.CONNECTING || uiState.state == ManagedConnectionState.INITIALIZING ->
            stringResource(R.string.state_connecting) to colors.primary
        uiState.state == ManagedConnectionState.RECONNECTING ->
            stringResource(R.string.state_reconnecting) to colors.warning
        uiState.state == ManagedConnectionState.ERROR ->
            stringResource(R.string.state_error) to colors.error
        uiState.state == ManagedConnectionState.PERMISSION_REQUIRED ->
            stringResource(R.string.state_permission_required) to colors.warning
        uiState.state == ManagedConnectionState.DISCONNECTED ->
            stringResource(R.string.state_disconnected) to colors.textSecondary
        else -> stringResource(R.string.state_idle) to colors.textSecondary
    }

    val transportLabel = when (uiState.transport) {
        CarLink.CABLE -> stringResource(R.string.home_transport_usb)
        CarLink.WIRELESS -> stringResource(R.string.home_transport_wireless)
        CarLink.NONE -> stringResource(R.string.home_transport_none)
    }

    val bodyText = when {
        !serverRunning -> stringResource(R.string.home_needs_tap_body)
        uiState.wifiOff -> stringResource(R.string.home_wifi_off_body)
        uiState.state == ManagedConnectionState.CONNECTED_USB ||
            uiState.state == ManagedConnectionState.CONNECTED_WIRELESS ->
            stringResource(R.string.home_connected_body)
        uiState.state == ManagedConnectionState.DISCOVERING ->
            stringResource(R.string.home_searching_body)
        uiState.state == ManagedConnectionState.CONNECTING ->
            stringResource(R.string.home_connecting_body)
        uiState.state == ManagedConnectionState.RECONNECTING ->
            stringResource(
                R.string.home_reconnecting_body,
                uiState.reconnectAttempt.coerceAtLeast(1),
                uiState.maxReconnectAttempts,
            )
        uiState.state == ManagedConnectionState.ERROR ->
            uiState.errorMessage ?: stringResource(R.string.home_error_body)
        else -> stringResource(R.string.home_ready_body)
    }

    ErtigaCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.home_connection_overview),
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
            )
            StatusPill(label = statusLabel, dotColor = dotColor)
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = uiState.deviceName ?: uiState.rememberedCar?.name ?: stringResource(R.string.nearby_your_car),
            style = MaterialTheme.typography.headlineMedium,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = bodyText,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(colors.surfaceSubtle)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = stringResource(R.string.tile_link),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                )
                Text(
                    text = transportLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
            }
            val since = uiState.connectedSinceMs
            if (since != null) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "DURASI",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                    )
                    Text(
                        text = formatDuration(nowMs - since),
                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomePrimaryActions(
    uiState: ConnectionManagerUiState,
    serverRunning: Boolean,
    onOpenNearby: () -> Unit,
    onOpenConnection: () -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalErtigaColors.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when {
            !serverRunning -> {
                PrimaryActionButton(
                    text = stringResource(R.string.open_aa),
                    onClick = { AndroidAutoServer.openSettings(context) },
                    containerColor = colors.warning,
                )
            }
            uiState.wifiOff -> {
                PrimaryActionButton(
                    text = stringResource(R.string.home_wifi_settings),
                    onClick = { context.startActivity(Intent(Settings.Panel.ACTION_WIFI)) },
                    containerColor = colors.warning,
                )
                SecondaryActionButton(
                    text = stringResource(R.string.home_retry_connection),
                    onClick = { ConnectionManager.retry(context) },
                )
            }
            uiState.state == ManagedConnectionState.CONNECTED_USB ||
                uiState.state == ManagedConnectionState.CONNECTED_WIRELESS -> {
                SecondaryActionButton(
                    text = stringResource(R.string.home_disconnect),
                    onClick = { ConnectionManager.disconnect(context) },
                    contentColor = colors.error,
                    borderColor = colors.error.copy(alpha = 0.4f),
                )
            }
            uiState.state == ManagedConnectionState.DISCOVERING ||
                uiState.state == ManagedConnectionState.CONNECTING ||
                uiState.state == ManagedConnectionState.RECONNECTING -> {
                SecondaryActionButton(
                    text = stringResource(R.string.home_disconnect),
                    onClick = { ConnectionManager.disconnect(context) },
                )
            }
            uiState.state == ManagedConnectionState.ERROR ||
                uiState.state == ManagedConnectionState.DISCONNECTED -> {
                PrimaryActionButton(
                    text = stringResource(R.string.home_retry_connection),
                    onClick = {
                        if (!ConnectionManager.retry(context)) onOpenNearby()
                    },
                )
                SecondaryActionButton(
                    text = stringResource(R.string.home_choose_car),
                    onClick = onOpenNearby,
                )
            }
            else -> {
                PrimaryActionButton(
                    text = stringResource(R.string.home_connect),
                    onClick = {
                        if (!ConnectionManager.connect(context)) {
                            onOpenConnection()
                        }
                    },
                )
                SecondaryActionButton(
                    text = stringResource(R.string.home_connect_wireless),
                    onClick = onOpenNearby,
                )
            }
        }
    }
}

@Composable
private fun QuickInfoGrid(uiState: ConnectionManagerUiState) {
    val colors = LocalErtigaColors.current
    val status = uiState.systemStatus
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickInfoTile(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_server,
                label = stringResource(R.string.status_aa_server),
                value = if (status.aaServerRunning) stringResource(R.string.status_running) else stringResource(R.string.status_stopped),
                dotColor = if (status.aaServerRunning) colors.success else colors.warning,
            )
            QuickInfoTile(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_usb,
                label = stringResource(R.string.status_usb),
                value = if (status.usbAttached) {
                    status.usbAccessoryName ?: stringResource(R.string.status_attached)
                } else {
                    stringResource(R.string.status_not_attached)
                },
                dotColor = if (status.usbAttached) colors.success else colors.textSecondary,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickInfoTile(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_wifi,
                label = stringResource(R.string.status_wifi),
                value = if (status.wifiEnabled) stringResource(R.string.status_on) else stringResource(R.string.status_off),
                dotColor = if (status.wifiEnabled) colors.success else colors.warning,
            )
            QuickInfoTile(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_devices,
                label = stringResource(R.string.status_bluetooth),
                value = when {
                    !status.bluetoothAvailable -> stringResource(R.string.status_unavailable)
                    status.bluetoothEnabled -> stringResource(R.string.status_on)
                    else -> stringResource(R.string.status_off)
                },
                dotColor = if (status.bluetoothEnabled) colors.success else colors.textSecondary,
            )
        }
    }
}

@Composable
private fun QuickInfoTile(
    modifier: Modifier,
    iconRes: Int,
    label: String,
    value: String,
    dotColor: Color,
) {
    val colors = LocalErtigaColors.current
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.border, shape)
            .padding(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(18.dp),
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(dotColor),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RecentConnectionCard(uiState: ConnectionManagerUiState) {
    val colors = LocalErtigaColors.current
    val recent = uiState.recentConnection
    ErtigaCard {
        if (recent == null) {
            Text(
                text = stringResource(R.string.home_no_recent_title),
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.home_no_recent_body),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        } else {
            val formattedTime = remember(recent.timestampMs) {
                SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(recent.timestampMs))
            }
            val transportName = when (recent.transport) {
                CarLink.CABLE -> stringResource(R.string.home_transport_usb)
                CarLink.WIRELESS -> stringResource(R.string.home_transport_wireless)
                CarLink.NONE -> "-"
            }
            val (resultText, resultColor) = when (recent.result) {
                RecentConnectionResult.SUCCESS -> stringResource(R.string.state_connected) to colors.success
                RecentConnectionResult.FAILED -> stringResource(R.string.state_error) to colors.error
                RecentConnectionResult.DISCONNECTED -> stringResource(R.string.state_disconnected) to colors.textSecondary
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recent.deviceName,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "$transportName • $formattedTime",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
                Spacer(Modifier.width(8.dp))
                StatusPill(label = resultText, dotColor = resultColor)
            }
        }
    }
}

private fun formatDuration(millis: Long): String {
    val totalSec = (millis / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0) {
        String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    } else {
        String.format(Locale.US, "%02d:%02d", m, s)
    }
}
