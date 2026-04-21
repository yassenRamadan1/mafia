package com.example.mafia.ui.components

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.core.os.LocaleListCompat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.mafia.R
import com.example.mafia.ui.theme.MafiaTheme

@Composable
fun LanguageToggle(
    modifier: Modifier = Modifier
) {
    val currentLocale = AppCompatDelegate.getApplicationLocales()
    val isArabic = currentLocale.toLanguageTags().contains("ar")

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        shape = RoundedCornerShape(MafiaTheme.shapes.medium),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.lang_toggle_label),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.lang_en),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (!isArabic) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (!isArabic) FontWeight.Black else FontWeight.Bold
                )
                
                Switch(
                    checked = isArabic,
                    onCheckedChange = { checked ->
                        val locale = if (checked) "ar" else "en"
                        val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(locale)
                        AppCompatDelegate.setApplicationLocales(appLocale)
                    },
                    modifier = Modifier.padding(horizontal = 8.dp).scale(0.8f),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    )
                )
                
                Text(
                    text = stringResource(R.string.lang_ar),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isArabic) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isArabic) FontWeight.Black else FontWeight.Bold
                )
            }
        }
    }
}
