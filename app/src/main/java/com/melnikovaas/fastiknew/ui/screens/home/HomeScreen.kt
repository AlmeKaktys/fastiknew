package com.melnikovaas.fastiknew.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.melnikovaas.fastiknew.ui.theme.constans.Dimens
import com.melnikovaas.fastiknew.ui.theme.models.ConnectionState
import com.melnikovaas.fastiknew.ui.screens.home.components.ConnectionStatusText
import com.melnikovaas.fastiknew.ui.screens.home.components.IpInfoRow
import com.melnikovaas.fastiknew.ui.screens.home.components.SessionTimer
import com.melnikovaas.fastiknew.ui.screens.home.components.StatusDetails
import com.melnikovaas.fastiknew.ui.screens.home.components.VpnConnectButton

// Главный экран, версия "с памятью": получает ViewModel и подписывается на её состояние.
// Сам ничего не рисует, а передаёт данные в HomeContent.
// ViewModel привязана к окну приложения, а не к этому экрану, поэтому при переключении
// вкладок состояние не теряется: вернувшись, пользователь увидит ту же включённую кнопку.
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Функция "запросить разрешения и подключиться". Когда все разрешения получены,
    // вызывается viewModel.onConnectClick (включение VPN)
    val requestConnect = rememberVpnPermissionRequest(onReady = viewModel::onConnectClick)

    HomeContent(
        state = state,
        onConnectClick = {
            if (state.connectionState == ConnectionState.DISCONNECTED) {
                // Включение: сначала разрешения. Отключению разрешения не нужны
                requestConnect()
            } else {
                viewModel.onConnectClick()
            }
        },
        onIpCardClick = viewModel::onIpCardClick,
        onPingRefreshClick = viewModel::onPingRefreshClick,
        modifier = modifier
    )
}

// Версия "без памяти": только рисует то, что ей передали.
// Такую функцию легко проверять и показывать в превью, ей не нужна ViewModel.
@Composable
private fun HomeContent(
    state: HomeUiState,
    onConnectClick: () -> Unit,
    onIpCardClick: () -> Unit,
    onPingRefreshClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {

        // Верхняя часть: кнопка и подпись по центру
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            VpnConnectButton(
                connectionState = state.connectionState,
                onClick = onConnectClick,
                enabled = state.isAuthorized
            )

            Spacer(modifier = Modifier.height(Dimens.spacing_l))

            ConnectionStatusText(connectionState = state.connectionState)

            // Общее место под статусом: ошибка или статистика сессии
            StatusDetails(
                error = state.error,
                session = state.session,
                isConnected = state.connectionState == ConnectionState.CONNECTED
            )
        }

        // Таймер сессии: крупный, по центру, прямо над блоками IP и пинга
        SessionTimer(
            elapsedSeconds = if (state.connectionState == ConnectionState.CONNECTED) {
                state.session.elapsedSeconds
            } else {
                null
            },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = Dimens.spacing_l)
        )

        // Нижняя часть: блок IP и пинг.
        // align(CenterHorizontally) ставит его по центру, как и нижнее меню,
        // а так как ширины у них одинаковые, левый и правый края совпадают
        IpInfoRow(
            ipAddress = state.ipAddress,
            isIpLoading = state.isIpLoading,
            pingMs = state.pingMs,
            isPingLoading = state.isPingLoading,
            isPingVisible = state.isPingVisible,
            // Обновлять пинг можно, только когда VPN включён
            canRefreshPing = state.connectionState == ConnectionState.CONNECTED,
            onCardClick = onIpCardClick,
            onRefreshPingClick = onPingRefreshClick,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = Dimens.spacing_m)
        )
    }
}
