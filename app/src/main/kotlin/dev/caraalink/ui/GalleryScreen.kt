package dev.caraalink.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.caraalink.aa.WebLauncherBus
import dev.caraalink.ui.theme.LocalErtigaColors

/**
 * Pilih foto dari HP, lalu tampilkan sebagai slideshow di LAYAR MOBIL.
 * Tidak mengunggah ke mana pun; foto dibaca langsung dari penyimpanan HP.
 */
@Composable
fun GalleryScreen(onBack: () -> Unit) {
    val colors = LocalErtigaColors.current
    val context = LocalContext.current
    var picked by remember { mutableStateOf<List<Uri>>(emptyList()) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        uris.forEach { uri ->
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        if (uris.isNotEmpty()) picked = uris
    }

    SubScreen(title = "Galeri di Mobil", onBack = onBack) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!WebLauncherBus.isActive) {
                Text(
                    text = "Hubungkan ke Head Unit dulu. Foto akan tampil di layar mobil setelah Android Auto aktif.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }

            SectionTitle("Foto")
            ErtigaCard(modifier = Modifier.clickable { picker.launch(arrayOf("image/*")) }) {
                Text("Pilih foto…", style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
                Text(
                    text = if (picked.isEmpty()) "Belum ada foto dipilih" else "${picked.size} foto dipilih",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
            ErtigaCard(
                modifier = Modifier.clickable(enabled = picked.isNotEmpty()) {
                    WebLauncherBus.showGallery(picked.map { it.toString() })
                },
            ) {
                Text(
                    text = "Tampilkan di layar mobil",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (picked.isEmpty()) colors.textSecondary else colors.textPrimary,
                )
            }

            SectionTitle("Kontrol")
            ErtigaCard(modifier = Modifier.clickable { WebLauncherBus.exitWeb() }) {
                Text("Kembali ke Android Auto", style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
            }

            Text(
                text = "Slideshow ganti otomatis; ketuk layar mobil untuk foto berikutnya. Gunakan saat parkir.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        }
    }
}
