package dev.caraalink.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.caraalink.R
import dev.caraalink.connection.AppThemeMode
import dev.caraalink.connection.ConnectionManager
import dev.caraalink.connection.PreferredConnectionMode
import dev.caraalink.settings.SettingsActivity
import dev.caraalink.ui.theme.LocalErtigaColors
import dev.caraalink.update.UpdateChecker

@Composable
fun SubScreen(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ErtigaSubScreen(title = title, onBack = onBack, content = content)
}

@Composable
fun SettingsScreen(
    onHelp: () -> Unit,
    onAbout: () -> Unit,
    onDiagnostics: () -> Unit,
    onLicenses: () -> Unit,
    onWebLauncher: () -> Unit,
    onGallery: () -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalErtigaColors.current
    val uiState by ConnectionManager.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Appearance / Theme
            SectionTitle(stringResource(R.string.settings_appearance))
            ErtigaCard {
                Text(
                    text = stringResource(R.string.settings_theme),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val options = listOf(
                        AppThemeMode.SYSTEM to stringResource(R.string.theme_system),
                        AppThemeMode.LIGHT to stringResource(R.string.theme_light),
                        AppThemeMode.DARK to stringResource(R.string.theme_dark),
                    )
                    options.forEach { (mode, label) ->
                        val selected = uiState.themeMode == mode
                        ChipOption(
                            modifier = Modifier.weight(1f),
                            label = label,
                            selected = selected,
                            onClick = { ConnectionManager.setThemeMode(context, mode) },
                        )
                    }
                }
            }

            // Connection & Reconnect
            SectionTitle(stringResource(R.string.settings_connection_section))
            ErtigaCard {
                SettingToggleRow(
                    title = stringResource(R.string.conn_auto_connect),
                    subtitle = stringResource(R.string.conn_auto_connect_desc),
                    checked = uiState.autoConnect,
                    onCheckedChange = { ConnectionManager.setAutoConnect(context, it) },
                )
                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = colors.border)
                SettingToggleRow(
                    title = stringResource(R.string.conn_auto_reconnect),
                    subtitle = stringResource(R.string.conn_auto_reconnect_desc),
                    checked = uiState.autoReconnect,
                    onCheckedChange = { ConnectionManager.setAutoReconnect(context, it) },
                )
                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = colors.border)

                Text(
                    text = stringResource(R.string.conn_preferred_mode),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val modes = listOf(
                        PreferredConnectionMode.AUTOMATIC to "Auto",
                        PreferredConnectionMode.USB_PREFERRED to "USB",
                        PreferredConnectionMode.WIRELESS_PREFERRED to "Wireless",
                    )
                    modes.forEach { (mode, label) ->
                        ChipOption(
                            modifier = Modifier.weight(1f),
                            label = label,
                            selected = uiState.preferredMode == mode,
                            onClick = { ConnectionManager.setPreferredMode(context, mode) },
                        )
                    }
                }

                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = colors.border)

                Text(
                    text = stringResource(R.string.settings_timeout),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(15, 30, 45, 60).forEach { sec ->
                        ChipOption(
                            modifier = Modifier.weight(1f),
                            label = "${sec}s",
                            selected = uiState.timeoutSeconds == sec,
                            onClick = { ConnectionManager.setTimeoutSeconds(context, sec) },
                        )
                    }
                }

                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = colors.border)

                Text(
                    text = stringResource(R.string.settings_max_retries),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(3, 5, 8).forEach { count ->
                        ChipOption(
                            modifier = Modifier.weight(1f),
                            label = "${count}x",
                            selected = uiState.maxReconnectAttempts == count,
                            onClick = { ConnectionManager.setMaxReconnectAttempts(context, count) },
                        )
                    }
                }
            }

            // Diagnostics & Advanced
            SectionTitle(stringResource(R.string.settings_diagnostics_section))
            ErtigaCard {
                SettingToggleRow(
                    title = stringResource(R.string.settings_diagnostic_logging),
                    subtitle = stringResource(R.string.settings_diagnostic_logging_desc),
                    checked = uiState.diagnosticLogging,
                    onCheckedChange = { ConnectionManager.setDiagnosticLogging(context, it) },
                )
                HorizontalDivider(Modifier.padding(vertical = 10.dp), color = colors.border)
                SettingsNavRow(
                    icon = painterResource(R.drawable.ic_server),
                    title = stringResource(R.string.settings_open_diagnostics),
                    onClick = onDiagnostics,
                )
                HorizontalDivider(Modifier.padding(vertical = 4.dp), color = colors.border)
                SettingsNavRow(
                    icon = painterResource(R.drawable.ic_tune),
                    title = stringResource(R.string.settings_advanced),
                    subtitle = stringResource(R.string.settings_advanced_desc),
                    onClick = { context.startActivity(Intent(context, SettingsActivity::class.java)) },
                )
            }

            // Hiburan di layar mobil (tanpa akun / tanpa langganan)
            SectionTitle("Hiburan di Mobil")
            ErtigaCard {
                SettingsNavRow(
                    icon = painterResource(R.drawable.ic_usb),
                    title = "TV & Web di Mobil",
                    subtitle = "Buka YouTube / TV / web di layar Head Unit",
                    onClick = onWebLauncher,
                )
                HorizontalDivider(Modifier.padding(vertical = 4.dp), color = colors.border)
                SettingsNavRow(
                    icon = painterResource(R.drawable.ic_tune),
                    title = "Galeri di Mobil",
                    subtitle = "Tampilkan foto HP sebagai slideshow di layar mobil",
                    onClick = onGallery,
                )
            }

            // App Info
            ErtigaCard {
                SettingsNavRow(
                    icon = rememberVectorPainter(Icons.Rounded.Refresh),
                    title = stringResource(R.string.settings_updates),
                    onClick = { UpdateChecker.checkNow(context, manual = true) },
                )
                HorizontalDivider(Modifier.padding(vertical = 4.dp), color = colors.border)
                SettingsNavRow(
                    icon = painterResource(R.drawable.ic_help),
                    title = stringResource(R.string.settings_help),
                    onClick = onHelp,
                )
                HorizontalDivider(Modifier.padding(vertical = 4.dp), color = colors.border)
                SettingsNavRow(
                    icon = rememberVectorPainter(Icons.Rounded.Info),
                    title = stringResource(R.string.settings_about),
                    onClick = onAbout,
                )
                HorizontalDivider(Modifier.padding(vertical = 4.dp), color = colors.border)
                SettingsNavRow(
                    icon = painterResource(R.drawable.ic_ertiga_mark),
                    title = stringResource(R.string.settings_licenses),
                    onClick = onLicenses,
                )
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = LocalErtigaColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsNavRow(
    icon: Painter,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
) {
    val colors = LocalErtigaColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            }
        }
    }
}

@Composable
private fun ChipOption(
    modifier: Modifier,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalErtigaColors.current
    val bg = if (selected) colors.primary else colors.surfaceSubtle
    val fg = if (selected) Color.White else colors.textSecondary
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        )
    }
}
