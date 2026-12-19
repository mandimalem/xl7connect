package dev.caraalink.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.caraalink.aa.WebLauncherBus
import dev.caraalink.ui.theme.LocalErtigaColors

/**
 * Daftar tujuan web yang tampil di LAYAR MOBIL (bukan di HP).
 *
 * EDIT DI SINI: tambah / hapus / ganti sesuai selera. [url] boleh situs publik
 * mana pun, atau situs yang akunnya sudah kamu login-kan di WebView mobil.
 */
private data class WebDestination(val label: String, val url: String)

private val DESTINATIONS = listOf(
    WebDestination("YouTube", "https://m.youtube.com"),
    WebDestination("YouTube Music", "https://music.youtube.com"),
    WebDestination("Netflix", "https://www.netflix.com"),
    WebDestination("Vidio (SCTV / Indosiar)", "https://www.vidio.com/live"),
    WebDestination("RCTI+ (RCTI / MNCTV / GTV)", "https://www.rctiplus.com"),
    WebDestination("Kompas TV (live)", "https://m.youtube.com/@kompastv/live"),
    WebDestination("CNN Indonesia (live)", "https://m.youtube.com/@CNNIndonesiaOfficial/live"),
    WebDestination("Metro TV (live)", "https://m.youtube.com/@MetroTVNews/live"),
    WebDestination("tvOne (live)", "https://m.youtube.com/@tvOneNews/live"),
)

@Composable
fun WebLauncherScreen(onBack: () -> Unit) {
    val colors = LocalErtigaColors.current
    SubScreen(title = "TV & Web di Mobil", onBack = onBack) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!WebLauncherBus.isActive) {
                Text(
                    text = "Hubungkan ke Head Unit dulu. Tujuan akan terbuka di layar mobil setelah Android Auto aktif.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }

            SectionTitle("Buka di layar mobil")
            DESTINATIONS.forEach { dest ->
                ErtigaCard(
                    modifier = Modifier.clickable { WebLauncherBus.showWeb(dest.url) },
                ) {
                    Text(
                        text = dest.label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = dest.url,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
            }

            SectionTitle("Kontrol")
            ErtigaCard(
                modifier = Modifier.clickable { WebLauncherBus.exitWeb() },
            ) {
                Text(
                    text = "Kembali ke Android Auto",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textPrimary,
                )
            }

            Text(
                text = "Tonton video hanya saat kendaraan parkir. Ini memuat URL publik / akun milikmu, tanpa akun atau langganan apa pun.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        }
    }
}
