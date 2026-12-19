package dev.caraalink

import android.content.Intent
import android.hardware.usb.UsbAccessory
import android.hardware.usb.UsbManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.caraalink.aa.AaSessionProbe
import dev.caraalink.aa.AaTlsReceiver
import dev.caraalink.aa.AaVersionProbe
import dev.caraalink.connection.AppThemeMode
import dev.caraalink.connection.ConnectionManager
import dev.caraalink.service.UsbLinkForegroundService
import dev.caraalink.settings.AppSettings
import dev.caraalink.ui.AboutScreen
import dev.caraalink.ui.ConnectionScreen
import dev.caraalink.ui.DiagnosticsScreen
import dev.caraalink.ui.HelpScreen
import dev.caraalink.ui.HomeScreen
import dev.caraalink.ui.LicensesScreen
import dev.caraalink.ui.NearbyCarsScreen
import dev.caraalink.ui.SettingsScreen
import dev.caraalink.ui.SetupScreen
import dev.caraalink.ui.theme.ErtigaConnectTheme
import dev.caraalink.ui.theme.LocalErtigaColors

enum class Screen { SETUP, HOME, CONNECTION, SETTINGS, HELP, ABOUT, NEARBY, DIAGNOSTICS, LICENSES, WEB_LAUNCHER, GALLERY }

/** Main phone activity for Ertiga Connect; also receives Android's USB accessory attach intents. */
class MainActivity : ComponentActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Log.i(TAG, "onCreate: launch intent action=${intent?.action} extras=${intent?.extras}")
        dev.caraalink.diagnostics.CrashMarker.consumeLastCrash(this)?.let { summary ->
            Toast.makeText(this, "Restarted after a crash: $summary", Toast.LENGTH_LONG).show()
        }
        dev.caraalink.update.UpdateChecker.checkIfDue(this)
        maybeAutoStartOnAttach(intent, recreated = savedInstanceState != null)
        maybeStartAaTls(intent)
        val firstScreen = if (AppSettings.setupComplete(this)) Screen.HOME else Screen.SETUP

        setContent {
            val uiState by ConnectionManager.uiState.collectAsState()
            val isDark = when (uiState.themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            enableEdgeToEdge(
                statusBarStyle = if (isDark) {
                    androidx.activity.SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    androidx.activity.SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    )
                },
                navigationBarStyle = if (isDark) {
                    androidx.activity.SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    androidx.activity.SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    )
                },
            )

            ErtigaConnectTheme(themeMode = uiState.themeMode) {
                val colors = LocalErtigaColors.current
                var screen by rememberSaveable { mutableStateOf(firstScreen) }
                var previousTab by rememberSaveable { mutableStateOf(Screen.HOME) }
                var nearbyFrom by rememberSaveable { mutableStateOf(Screen.HOME) }

                val back = {
                    screen = when (screen) {
                        Screen.NEARBY -> nearbyFrom
                        Screen.DIAGNOSTICS -> previousTab
                        Screen.HELP, Screen.ABOUT, Screen.LICENSES, Screen.WEB_LAUNCHER, Screen.GALLERY -> Screen.SETTINGS
                        else -> Screen.HOME
                    }
                }
                val openNearby = { from: Screen ->
                    nearbyFrom = from
                    screen = Screen.NEARBY
                }
                BackHandler(enabled = screen != Screen.HOME && screen != Screen.SETUP) { back() }

                val showBottomBar = screen in setOf(Screen.HOME, Screen.CONNECTION, Screen.SETTINGS)

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = colors.background,
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = colors.surface,
                                tonalElevation = 0.dp,
                            ) {
                                val navColors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = colors.primary,
                                    selectedTextColor = colors.primary,
                                    unselectedIconColor = colors.textSecondary,
                                    unselectedTextColor = colors.textSecondary,
                                    indicatorColor = colors.primary.copy(alpha = 0.12f),
                                )
                                NavigationBarItem(
                                    selected = screen == Screen.HOME,
                                    onClick = { screen = Screen.HOME },
                                    icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                                    label = { Text(stringResource(R.string.nav_home)) },
                                    colors = navColors,
                                )
                                NavigationBarItem(
                                    selected = screen == Screen.CONNECTION,
                                    onClick = { screen = Screen.CONNECTION },
                                    icon = {
                                        Icon(
                                            painterResource(R.drawable.ic_usb),
                                            contentDescription = null,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    },
                                    label = { Text(stringResource(R.string.nav_connection)) },
                                    colors = navColors,
                                )
                                NavigationBarItem(
                                    selected = screen == Screen.SETTINGS,
                                    onClick = { screen = Screen.SETTINGS },
                                    icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                                    label = { Text(stringResource(R.string.nav_settings)) },
                                    colors = navColors,
                                )
                            }
                        }
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .let { if (!showBottomBar) it else it.systemBarsPadding() },
                    ) {
                        when (screen) {
                            Screen.SETUP -> SetupScreen(
                                onDone = { screen = Screen.HOME },
                                onOpenNearby = { openNearby(Screen.SETUP) },
                            )
                            Screen.HOME -> HomeScreen(
                                onOpenSettings = { screen = Screen.SETTINGS },
                                onOpenNearby = { openNearby(Screen.HOME) },
                                onOpenConnection = { screen = Screen.CONNECTION },
                            )
                            Screen.CONNECTION -> ConnectionScreen(
                                onOpenNearby = { openNearby(Screen.CONNECTION) },
                                onOpenDiagnostics = {
                                    previousTab = Screen.CONNECTION
                                    screen = Screen.DIAGNOSTICS
                                },
                            )
                            Screen.SETTINGS -> SettingsScreen(
                                onHelp = { screen = Screen.HELP },
                                onAbout = { screen = Screen.ABOUT },
                                onDiagnostics = {
                                    previousTab = Screen.SETTINGS
                                    screen = Screen.DIAGNOSTICS
                                },
                                onLicenses = { screen = Screen.LICENSES },
                                onWebLauncher = { screen = Screen.WEB_LAUNCHER },
                                onGallery = { screen = Screen.GALLERY },
                            )
                            Screen.DIAGNOSTICS -> DiagnosticsScreen(onBack = back)
                            Screen.HELP -> HelpScreen(
                                onBack = back,
                                onRunSetup = { screen = Screen.SETUP },
                            )
                            Screen.ABOUT -> AboutScreen(onBack = back)
                            Screen.LICENSES -> LicensesScreen(onBack = back)
                            Screen.WEB_LAUNCHER -> dev.caraalink.ui.WebLauncherScreen(onBack = back)
                            Screen.GALLERY -> dev.caraalink.ui.GalleryScreen(onBack = back)
                            Screen.NEARBY -> NearbyCarsScreen(
                                onBack = back,
                                onConnecting = { screen = Screen.HOME },
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        ConnectionManager.refreshSystemStatus()
        ConnectionManager.maybeAutoConnect(this)
    }

    override fun onResume() {
        super.onResume()
        ConnectionManager.refreshSystemStatus()
    }

    private fun maybeStartAaTls(intent: Intent?) {
        val probe = intent?.getStringExtra("aa_probe")
        if (probe != null) {
            if ((applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
                when (probe) {
                    "stop" -> { AaVersionProbe.active?.stop(); AaSessionProbe.active?.stop() }
                    "session" -> if (AaSessionProbe.active == null) {
                        val cfg = AaSessionProbe.Config(
                            versionMajor = intent.getIntExtra("aa_vmajor", -1).takeIf { it >= 0 },
                            versionMinor = intent.getIntExtra("aa_vminor", -1).takeIf { it >= 0 },
                        )
                        AaSessionProbe(this, cfg).start()
                    }
                    else -> if (AaVersionProbe.active == null) AaVersionProbe(this).start()
                }
            }
            return
        }

        val op = intent?.getStringExtra("aa_tls") ?: return
        val debuggable = (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (!debuggable) {
            Log.w(TAG, "aa_tls='$op' ignored: not a debuggable build")
            return
        }

        if (op == "stop") {
            Log.i(TAG, "aa_tls: stopping receiver")
            AaTlsReceiver.active?.stop()
            Toast.makeText(this, "AA TLS receiver stopped", Toast.LENGTH_SHORT).show()
            return
        }

        if (AaTlsReceiver.active != null) {
            Log.w(TAG, "aa_tls: receiver already running, ignoring '$op'")
            Toast.makeText(this, "AA TLS receiver already running", Toast.LENGTH_SHORT).show()
            return
        }

        val mode = when (intent.getStringExtra("aa_mode")?.lowercase()) {
            "listen" -> AaTlsReceiver.Mode.LISTEN
            else -> AaTlsReceiver.Mode.DIAL
        }
        val role = when (intent.getStringExtra("aa_role")?.lowercase()) {
            "server" -> AaTlsReceiver.TlsRole.SERVER
            "client" -> AaTlsReceiver.TlsRole.CLIENT
            else -> AaTlsReceiver.TlsRole.AUTO
        }
        val config = AaTlsReceiver.Config(
            mode = mode,
            host = intent.getStringExtra("aa_host") ?: "127.0.0.1",
            port = intent.getIntExtra("aa_port", 5277),
            tlsRole = role,
        )
        Log.i(TAG, "aa_tls: starting receiver $config")
        AaTlsReceiver(this, config).start()
        Toast.makeText(this, "AA TLS receiver: ${mode.name}/${role.name}", Toast.LENGTH_SHORT).show()
    }

    private fun maybeAutoStartOnAttach(intent: Intent?, recreated: Boolean = false) {
        if (intent?.action != UsbManager.ACTION_USB_ACCESSORY_ATTACHED) return
        val fromRecents = intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
        if (dev.caraalink.ui.isRepeatedAttach(recreated || fromRecents, dev.caraalink.connection.ConnectionStateHolder.snapshot)) return
        @Suppress("DEPRECATION")
        val accessory = intent.getParcelableExtra<UsbAccessory>(UsbManager.EXTRA_ACCESSORY) ?: return
        Log.i(TAG, "maybeAutoStartOnAttach: launched via attach intent, starting car session")
        ConnectionManager.connectUsb(this, accessory)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        Log.i(TAG, "onNewIntent: action=${intent.action}")
        maybeAutoStartOnAttach(intent)
        maybeStartAaTls(intent)
    }
}
