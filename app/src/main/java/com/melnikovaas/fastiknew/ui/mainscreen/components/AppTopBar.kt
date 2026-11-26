package com.melnikovaas.fastiknew.ui.mainscreen.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.melnikovaas.fastiknew.R
import com.melnikovaas.fastiknew.ui.theme.constans.Dimens
import com.melnikovaas.fastiknew.ui.theme.models.FastikTheme

// Верхняя шапка приложения: слева название FastikVPN.
@Composable
fun AppTopBar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.screen_padding, vertical = Dimens.spacing_m),
        // Прижимаем содержимое к левому краю по центру высоты
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = stringResource(R.string.app_name),
            // Стиль (размер и жирность) берём из темы, цвет - из наших дополнительных цветов
            style = MaterialTheme.typography.headlineMedium,
            color = FastikTheme.colors.title
        )
    }
}
