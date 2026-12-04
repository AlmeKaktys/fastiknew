package com.melnikovaas.fastiknew.ui.screens.home

import com.melnikovaas.fastiknew.ui.theme.models.ConnectionState
import com.melnikovaas.fastiknew.ui.theme.models.SessionStats
import com.melnikovaas.fastiknew.ui.theme.models.VpnError

// Всё, что нужно главному экрану, чтобы нарисоваться, собрано в одном объекте.
// Экран ничего не хранит сам, он просто показывает этот объект.
// data class - класс для хранения данных, Kotlin сам создаёт для него функцию copy.
data class HomeUiState(
    // Текущее состояние подключения
    val connectionState: ConnectionState = ConnectionState.DISCONNECTED,

    // IP-адрес. null означает, что адрес ещё не получен: он может быть ещё не загружен
    // или запрос не удался
    val ipAddress: String? = null,

    // Идёт ли загрузка адреса IP. В начале true, чтобы экран не показывал пустоту
    val isIpLoading: Boolean = true,

    // Пинг в миллисекундах. null, пока VPN выключен или пинг не измерялся
    val pingMs: Int? = null,

    // Идёт ли загрузка измерения пинга (нужно для анимации или блокировки кнопки обновления)
    val isPingLoading: Boolean = false,

    // Показывать ли строку с пингом. По умолчанию true, чтобы пинг был виден сразу
    val isPingVisible: Boolean = true,

    // Вошёл ли пользователь. Пока всегда true, позже подставим настоящую проверку.
    // Без входа кнопка подключения будет серой и неактивной
    val isAuthorized: Boolean = true,

    // Текущая ошибка для показа пользователю. null, если ошибок нет
    val error: VpnError? = null,

    // Статистика текущей сессии: объём, скорость, время
    val session: SessionStats = SessionStats.EMPTY
)
