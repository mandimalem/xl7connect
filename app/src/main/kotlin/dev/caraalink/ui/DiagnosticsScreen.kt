package dev.caraalink.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.caraalink.R
import dev.caraalink.connection.ConnectionManager
import dev.caraalink.diagnostics.DiagnosticEventStore
import dev.caraalink.diagnostics.DiagnosticLogger
import dev.caraalink.ui.theme.LocalErtigaColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DiagnosticsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalErtigaColors.current
    val uiState by ConnectionManager.uiState.collectAsState()
    val events by DiagnosticEventStore.events.collectAsState()
    val scope = rememberCoroutineScope()
    val timeFmt = remember { SimpleDateFormat("HH:mm:ss.SSS", Locale.US) }

    ErtigaSubScreen(
        title = stringResource(R.string.diag_title),
        onBack = onBack,
    ) {
        ErtigaCard {
            Text(
                text = "State: ${uiState.state} | Transport: ${uiState.transport}",
                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Reconnect attempts: ${uiState.reconnectAttempt}/${uiState.maxReconnectAttempts} | Timeout: ${uiState.timeoutSeconds}s",
                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                color = colors.textSecondary,
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PrimaryActionButton(
                modifier = Modifier.weight(1f),
                text = stringResource(R.string.diag_copy),
                onClick = {
                    val report = DiagnosticEventStore.formatReport(
                        uiState.state,
                        uiState.transport,
                        uiState.deviceName,
                    )
                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                    clipboard?.setPrimaryClip(ClipData.newPlainText("Ertiga Connect Diagnostics", report))
                    Toast.makeText(context, R.string.diag_copied, Toast.LENGTH_SHORT).show()
                },
            )
            SecondaryActionButton(
                modifier = Modifier.weight(1f),
                text = stringResource(R.string.diag_clear),
                onClick = {
                    DiagnosticEventStore.clear(context)
                    Toast.makeText(context, R.string.diag_cleared, Toast.LENGTH_SHORT).show()
                },
            )
        }

        Spacer(Modifier.height(8.dp))

        SecondaryActionButton(
            text = stringResource(R.string.diag_share),
            onClick = {
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) { DiagnosticLogger(context, "app").shareAllLogsIntent() }
                    }.onSuccess {
                        context.startActivity(Intent.createChooser(it, null))
                    }.onFailure {
                        Toast.makeText(context, it.message ?: "Export failed", Toast.LENGTH_SHORT).show()
                    }
                }
            },
        )

        Spacer(Modifier.height(14.dp))

        ErtigaCard {
            if (events.isEmpty()) {
                Text(
                    text = stringResource(R.string.diag_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            } else {
                events.asReversed().forEachIndexed { idx, event ->
                    if (idx > 0) HorizontalDivider(Modifier.padding(vertical = 8.dp), color = colors.border)
                    Column {
                        Text(
                            text = "${timeFmt.format(Date(event.timestampMs))}  [${event.category}]",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = colors.primary,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = event.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}
