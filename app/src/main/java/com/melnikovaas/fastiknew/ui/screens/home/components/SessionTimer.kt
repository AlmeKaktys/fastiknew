package com.melnikovaas.fastiknew.ui.screens.home.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.melnikovaas.fastiknew.ui.theme.common.Formatters

// Крупный таймер текущей сессии. Стоит отдельно, прямо над блоками IP и пинга.
// Если elapsedSeconds равен null, сессии нет и таймер не показывается.
@Composable
fun SessionTimer(
    elapsedSeconds: Long?,
    modifier: Modifier = Modifier
) {
    if (elapsedSeconds == null) return

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = Formatters.formatDuration(elapsedSeconds),
            // Чуть меньше крупного: таймер заметный, но не перетягивает внимание
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
