package dev.caraalink.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import dev.caraalink.BuildConfig
import dev.caraalink.R
import dev.caraalink.ui.theme.LocalErtigaColors

private const val REPO_URL = "https://github.com/usmanargit/usmanar-AA-Bridge"
private const val UPSTREAM_URL = "https://github.com/alimorgaan/AA-Bridge"
private const val CREDIT_URL = "https://github.com/JObersi10/CarAALink"
private const val LICENSE_URL = "https://github.com/usmanargit/usmanar-AA-Bridge/blob/main/LICENSE"

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val colors = LocalErtigaColors.current
    ErtigaSubScreen(stringResource(R.string.settings_about), onBack) {
        Spacer(Modifier.height(12.dp))
        ErtigaCard {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(R.drawable.ic_ertiga_mark),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
            )
            Text(
                text = "${stringResource(R.string.app_tagline)} • v${BuildConfig.VERSION_NAME} (${BuildConfig.GIT_SHA})",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.about_target_vehicle),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.about_disclaimer),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }

        Spacer(Modifier.height(12.dp))

        ErtigaCard {
            Column {
                AboutLink(stringResource(R.string.made_by), REPO_URL)
                AboutLink(stringResource(R.string.about_credit), UPSTREAM_URL)
                AboutLink("CarAALink (JObersi10)", CREDIT_URL)
                AboutLink(stringResource(R.string.about_license), LICENSE_URL)
                AboutLink(stringResource(R.string.about_source), REPO_URL)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun AboutLink(label: String, url: String) {
    val uriHandler = LocalUriHandler.current
    val colors = LocalErtigaColors.current
    Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge,
        color = colors.primary,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier
            .clickable { runCatching { uriHandler.openUri(url) } }
            .padding(vertical = 8.dp),
    )
}
