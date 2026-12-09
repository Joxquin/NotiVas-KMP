package me.joxquin.notivas.ui.ajustes.components

import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Translate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.joxquin.notivas.data.local.AppLanguage
import org.jetbrains.compose.resources.stringResource
import me.joxquin.notivas.shared.resources.Res
import me.joxquin.notivas.shared.resources.settings_language_section_title
import me.joxquin.notivas.shared.resources.settings_language_title
import me.joxquin.notivas.shared.resources.settings_language_dialog_title
import me.joxquin.notivas.shared.resources.settings_language_dialog_desc
import me.joxquin.notivas.shared.resources.language_system
import me.joxquin.notivas.shared.resources.language_system_summary
import me.joxquin.notivas.shared.resources.language_spanish
import me.joxquin.notivas.shared.resources.language_spanish_summary
import me.joxquin.notivas.shared.resources.language_english
import me.joxquin.notivas.shared.resources.language_english_summary
import me.joxquin.notivas.shared.resources.close
import me.joxquin.notivas.shared.resources.change
import top.yukonga.miuix.kmp.basic.Card as Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import me.joxquin.notivas.shared.resources.*
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton

@Composable
fun LanguageSettingsSection(
    appLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    backdrop: Backdrop? = null,
    modifier: Modifier = Modifier
) {
    val languageOptions = remember {
        listOf(
            AppLanguage.SYSTEM,
            AppLanguage.SPANISH,
            AppLanguage.ENGLISH
        )
    }

    val selectedLanguageIndex = languageOptions.indexOf(appLanguage).coerceAtLeast(0)

    val languageLabels = mapOf(
        AppLanguage.SYSTEM to stringResource(Res.string.language_system),
        AppLanguage.SPANISH to stringResource(Res.string.language_spanish),
        AppLanguage.ENGLISH to stringResource(Res.string.language_english)
    )

    val languageSummaries = mapOf(
        AppLanguage.SYSTEM to stringResource(Res.string.language_system_summary),
        AppLanguage.SPANISH to stringResource(Res.string.language_spanish_summary),
        AppLanguage.ENGLISH to stringResource(Res.string.language_english_summary)
    )

    val currentLanguageLabel = languageLabels[appLanguage] ?: stringResource(Res.string.language_system)
    var showMaterialLanguageDialog by remember { mutableStateOf(false) }

    OverlayDialog(
        show = showMaterialLanguageDialog,
        title = stringResource(Res.string.settings_language_dialog_title),
        onDismissRequest = { showMaterialLanguageDialog = false },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(Res.string.settings_language_dialog_desc),
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            languageOptions.forEach { lang ->
                val isSelected = lang == appLanguage
                val label = languageLabels[lang] ?: lang.displayName
                val summary = languageSummaries[lang] ?: ""

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) {
                        MiuixTheme.colorScheme.surfaceContainerHigh
                    } else {
                        MiuixTheme.colorScheme.surfaceContainer
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onLanguageChange(lang)
                            showMaterialLanguageDialog = false
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label,
                                style = MiuixTheme.textStyles.body2.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = MiuixTheme.colorScheme.onSurface
                            )
                            Text(
                                text = summary,
                                style = MiuixTheme.textStyles.footnote1,
                                color = if (isSelected) {
                                    MiuixTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                } else {
                                    MiuixTheme.colorScheme.onSurfaceVariantSummary
                                }
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = stringResource(Res.string.selected),
                                tint = MiuixTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
            TextButton(
                text = stringResource(Res.string.close),
                onClick = { showMaterialLanguageDialog = false },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        SmallTitle(text = stringResource(Res.string.settings_language_section_title))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            GlassDropdownPreference(
                title = stringResource(Res.string.settings_language_title),
                summary = currentLanguageLabel,
                items = languageOptions.map { languageLabels[it] ?: it.displayName },
                selectedIndex = selectedLanguageIndex,
                onSelectedIndexChange = { index ->
                    val newLang = languageOptions[index]
                    onLanguageChange(newLang)
                },
                backdrop = backdrop
            )
        }
    }
}
