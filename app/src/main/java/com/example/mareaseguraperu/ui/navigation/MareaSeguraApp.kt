package com.example.mareaseguraperu.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.ui.graphics.luminance
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import com.example.mareaseguraperu.ui.theme.Ink
import com.example.mareaseguraperu.ui.theme.NavInactive
import com.example.mareaseguraperu.ui.theme.Paper
import com.example.mareaseguraperu.ui.theme.SeaIntensityModerate
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mareaseguraperu.BuildConfig
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.model.AlertEvaluator
import com.example.mareaseguraperu.domain.model.UserAudience
import com.example.mareaseguraperu.ui.account.AccountScreen
import com.example.mareaseguraperu.ui.map.PortMapScreen
import com.example.mareaseguraperu.ui.marine.BeachScreen
import com.example.mareaseguraperu.ui.marine.FavoritesScreen
import com.example.mareaseguraperu.ui.marine.FishingScreen
import com.example.mareaseguraperu.ui.marine.HomeScreen
import com.example.mareaseguraperu.ui.marine.MarineUiState
import com.example.mareaseguraperu.ui.marine.MarineViewModel
import com.example.mareaseguraperu.ui.settings.SettingsScreen
import com.example.mareaseguraperu.ui.theme.MareaSeguraPeruTheme

/**
 * Estructura principal: barra superior, navegación inferior y un único MarineViewModel compartido por las pestañas.
 */
@Composable
fun MareaSeguraApp(viewModel: MarineViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    // El tema sigue el ajuste del usuario: según el sistema, claro u oscuro.
    MareaSeguraPeruTheme(darkTheme = state.settings.themeMode.useDarkTheme(isSystemInDarkTheme())) {
        Box {
            AppScaffold(viewModel = viewModel, state = state)
            // Franja oscura bajo la barra de estado: mantiene legibles la hora y los íconos al desplazar el contenido.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .background(Color.Black.copy(alpha = 0.45f)),
            )
        }
    }
}

@Composable
private fun AppScaffold(viewModel: MarineViewModel, state: MarineUiState) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val current = AppDestination.fromRoute(backStackEntry?.destination?.route)
    val onAccountScreen = backStackEntry?.destination?.route == ACCOUNT_ROUTE
    val hasAlertHits = state.forecast?.let { forecast ->
        state.alerts[forecast.zone.id]?.let { AlertEvaluator.check(it, forecast).isNotEmpty() }
    } == true

    // La primera vez que se abre la app se ofrece crear una cuenta; siempre se puede seguir sin ella.
    LaunchedEffect(state.settingsLoaded) {
        if (state.settingsLoaded && !state.settings.accountPromptSeen && state.account == null) {
            navController.navigate(ACCOUNT_ROUTE)
        }
    }

    Scaffold(
        // Sin barra superior: cada pestaña tiene su encabezado con foto que llega hasta la barra de estado.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (!onAccountScreen) NavigationBar(
                // De día barra tinta; de noche un tono más claro que el fondo para que no se pierda.
                containerColor = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) MaterialTheme.colorScheme.surfaceContainerHighest else Ink,
                contentColor = Paper,
            ) {
                AppDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = current == destination,
                        // Barra tinta con la sección activa en una píldora ámbar, como la banderola.
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Ink,
                            selectedTextColor = Paper,
                            indicatorColor = SeaIntensityModerate,
                            unselectedIconColor = NavInactive,
                            unselectedTextColor = NavInactive,
                        ),
                        onClick = { navController.navigateTo(destination) },
                        icon = {
                            if (destination == AppDestination.HOME && hasAlertHits) {
                                // Punto de aviso cuando el pronóstico del puerto supera la alerta personal.
                                BadgedBox(badge = { Badge() }) { AnimatedNavIcon(destination, current == destination, stringResource(R.string.nav_alert_active)) }
                            } else {
                                // Relleno cuando está activa, contorno cuando no, con un gesto al tocar.
                                AnimatedNavIcon(destination, current == destination, contentDescription = null)
                            }
                        },
                        label = {
                            val label = if (destination == AppDestination.FAVORITES) {
                                stringResource(R.string.nav_favorites_count, state.favoriteZoneIds.size)
                            } else {
                                stringResource(destination.labelRes)
                            }
                            Text(label)
                        },
                    )
                }
            }
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        NavHost(
            navController = navController,
            startDestination = AppDestination.start.route,
            // Cambio de pestaña con un fundido breve en lugar del deslizamiento por defecto.
            enterTransition = { fadeIn(animationSpec = tween(TAB_FADE_MS)) },
            exitTransition = { fadeOut(animationSpec = tween(TAB_FADE_MS)) },
        ) {
            composable(AppDestination.HOME.route) {
                HomeScreen(
                    state = state,
                    onZoneSelected = viewModel::selectZone,
                    onToggleFavorite = viewModel::toggleSelectedFavorite,
                    onRetry = viewModel::retry,
                    onRefresh = viewModel::refresh,
                    onOpenFishing = { navController.navigateTo(AppDestination.FISHING) },
                    onOpenBeach = { navController.navigateTo(AppDestination.BEACH) },
                    onOpenFavorites = { navController.navigateTo(AppDestination.FAVORITES) },
                    onSaveAlert = viewModel::saveAlert,
                    onRemoveAlert = viewModel::removeAlert,
                    onRetryNotices = viewModel::retryNotices,
                    onOpenMap = { navController.navigate(MAP_ROUTE) },
                    modifier = contentModifier,
                )
            }
            composable(AppDestination.FISHING.route) {
                LaunchedEffect(Unit) { viewModel.selectAudience(UserAudience.FISHER) }
                FishingScreen(
                    state = state,
                    onZoneSelected = viewModel::selectZone,
                    onRetry = viewModel::retry,
                    onRefresh = viewModel::refresh,
                    onExplainWithAi = viewModel::explainConditions,
                    onAskPort = viewModel::askPort,
                    onSuggestWindows = viewModel::suggestFishingWindows,
                    modifier = contentModifier,
                )
            }
            composable(AppDestination.BEACH.route) {
                LaunchedEffect(Unit) { viewModel.selectAudience(UserAudience.BEACH_VISITOR) }
                BeachScreen(
                    state = state,
                    onZoneSelected = viewModel::selectZone,
                    onRetry = viewModel::retry,
                    onRefresh = viewModel::refresh,
                    onExplainWithAi = viewModel::explainConditions,
                    onAskPort = viewModel::askPort,
                    modifier = contentModifier,
                )
            }
            composable(AppDestination.FAVORITES.route) {
                FavoritesScreen(
                    favoriteZoneIds = state.favoriteZoneIds,
                    cloudSync = state.cloudSync,
                    signedIn = state.account != null,
                    alertZoneIds = state.alerts.keys,
                    conditions = state.favoriteConditions,
                    waveUnit = state.settings.waveUnit,
                    onZoneSelected = { zone ->
                        viewModel.selectZone(zone)
                        navController.navigateTo(AppDestination.HOME)
                    },
                    onRetryCloudSync = viewModel::retryCloud,
                    onRemoveFavorite = viewModel::removeFavorite,
                    modifier = contentModifier,
                )
            }
            composable(MAP_ROUTE) {
                PortMapScreen(
                    selectedZone = state.selectedZone,
                    onZoneSelected = { zone ->
                        viewModel.selectZone(zone)
                        navController.popBackStack()
                    },
                    modifier = contentModifier,
                )
            }
            composable(ACCOUNT_ROUTE) {
                LaunchedEffect(Unit) { viewModel.markAccountPromptSeen() }
                AccountScreen(
                    onDone = { navController.popBackStack() },
                    onContinueWithoutAccount = { navController.popBackStack() },
                    modifier = contentModifier,
                )
            }
            composable(AppDestination.SETTINGS.route) {
                SettingsScreen(
                    settings = state.settings,
                    onWindUnitSelected = viewModel::setWindUnit,
                    onWaveUnitSelected = viewModel::setWaveUnit,
                    onDefaultZoneSelected = viewModel::setDefaultZone,
                    onDefaultAudienceSelected = viewModel::setDefaultAudience,
                    onThemeModeSelected = viewModel::setThemeMode,
                    account = state.account,
                    onOpenAccount = { navController.navigate(ACCOUNT_ROUTE) },
                    onSignOut = viewModel::signOut,
                    // Solo en depuración: carga los avisos de prueba para la demostración.
                    onSeedTestNotices = if (BuildConfig.DEBUG) viewModel::seedTestNotices else null,
                    modifier = contentModifier,
                )
            }
        }
    }
}

private fun NavHostController.navigateTo(destination: AppDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private const val TAB_FADE_MS = 220

/** Pantalla de cuenta: fuera de la barra inferior para no competir con las pestañas. */
private const val ACCOUNT_ROUTE = "cuenta"

/** Mapa interno de puertos, abierto desde Inicio. */
private const val MAP_ROUTE = "mapa"
