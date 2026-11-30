package dev.caraalink.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.caraalink.R
import dev.caraalink.ui.theme.LocalErtigaColors

@Composable
fun LicensesScreen(onBack: () -> Unit) {
    val colors = LocalErtigaColors.current
    ErtigaSubScreen(stringResource(R.string.settings_licenses), onBack) {
        ErtigaCard {
            Text(
                text = "GNU General Public License v3.0 (GPL-3.0)",
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Ertiga Connect adalah perangkat lunak bebas (open-source) berbasis AA-Bridge (Ali Morgan) dan CarAALink (JObersi10), didistribusikan di bawah lisensi GPL-3.0.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }
        Spacer(Modifier.height(10.dp))
        ErtigaCard {
            Text(
                text = "AndroidX, Jetpack Compose & Material Components",
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Apache License 2.0 — Google / AOSP",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }
        Spacer(Modifier.height(10.dp))
        ErtigaCard {
            Text(
                text = "Kotlin Standard Library & Coroutines",
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Apache License 2.0 — JetBrains",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}
