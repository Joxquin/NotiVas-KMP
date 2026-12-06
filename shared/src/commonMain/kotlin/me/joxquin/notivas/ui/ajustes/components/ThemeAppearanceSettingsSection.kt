package me.joxquin.notivas.ui.ajustes.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.joxquin.notivas.shared.resources.Res
import me.joxquin.notivas.shared.resources.blur_effect_summary_off
import me.joxquin.notivas.shared.resources.blur_effect_summary_on
import me.joxquin.notivas.shared.resources.blur_effect_title
import me.joxquin.notivas.shared.resources.dynamic_color_summary_on
import me.joxquin.notivas.shared.resources.dynamic_color_title
import me.joxquin.notivas.shared.resources.settings_theme_section_title
import me.joxquin.notivas.ui.theme.isDynamicColorAvailable
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.preference.SwitchPreference

@Composable
fun ThemeAppearanceSettingsSection(
    dynamicColorEnabled: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    blurEnabled: Boolean,
    onBlurEnabledChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val dynamicColorAvailable = isDynamicColorAvailable()
    val blurAvailable = isRuntimeShaderSupported()
    if (!dynamicColorAvailable && !blurAvailable) return

    Column(modifier = modifier.fillMaxWidth()) {
        SmallTitle(text = stringResource(Res.string.settings_theme_section_title))
        MiuixCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            if (dynamicColorAvailable) {
                SwitchPreference(
                    title = stringResource(Res.string.dynamic_color_title),
                    summary = stringResource(Res.string.dynamic_color_summary_on),
                    checked = dynamicColorEnabled,
                    onCheckedChange = onDynamicColorChange
                )
            }
            if (blurAvailable) {
                SwitchPreference(
                    title = stringResource(Res.string.blur_effect_title),
                    summary = stringResource(
                        if (blurEnabled) Res.string.blur_effect_summary_on
                        else Res.string.blur_effect_summary_off
                    ),
                    checked = blurEnabled,
                    onCheckedChange = onBlurEnabledChange
                )
            }
        }
    }
}
