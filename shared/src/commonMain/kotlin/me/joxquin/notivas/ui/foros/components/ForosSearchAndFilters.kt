package me.joxquin.notivas.ui.foros.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.theme.MiuixTheme

import org.jetbrains.compose.resources.stringResource
import me.joxquin.notivas.shared.resources.Res
import me.joxquin.notivas.shared.resources.foros_search_placeholder
import me.joxquin.notivas.shared.resources.foros_clear_search

@Composable
fun ForosSearchAndFilters(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val searchPlaceholder = stringResource(Res.string.foros_search_placeholder)

    val horizontalMargin = 12.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalMargin)
    ) {
        // Buscador nativo Miuix o Material 3 (Siempre visible y anclado debajo del TopAppBar)
        InputField(
            query = searchQuery,
            onQueryChange = onSearchQueryChange,
            onSearch = { onSearchQueryChange(it) },
            expanded = false,
            onExpandedChange = {},
            label = searchPlaceholder,
            modifier = Modifier.fillMaxWidth(),
            color = MiuixTheme.colorScheme.surfaceContainerHigh
        )
    }
}
