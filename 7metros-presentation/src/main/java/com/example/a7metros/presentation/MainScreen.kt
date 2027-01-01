package com.example.a7metros.presentation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private enum class BottomBarTab(val labelRes: Int) {
    Resultados(R.string.tab_resultados),
    Clasificacion(R.string.tab_clasificacion),
}

@Composable
fun MainScreen(scoresViewModel: ScoresViewModel) {
    val uiState by scoresViewModel.uiState.collectAsState()
    val isRefreshing by scoresViewModel.isRefreshing.collectAsState()
    MainScreen(
        uiState = uiState,
        isRefreshing = isRefreshing,
        onRefresh = scoresViewModel::refresh,
        onPreviousJornada = scoresViewModel::showPreviousJornada,
        onNextJornada = scoresViewModel::showNextJornada,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    uiState: ScoresUiState,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    onPreviousJornada: () -> Unit = {},
    onNextJornada: () -> Unit = {},
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedTab by rememberSaveable { mutableStateOf(BottomBarTab.Resultados) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = { MainScreenDrawerContent() },
    ) {
        Scaffold(
            topBar = { MainScreenTopBar(drawerState = drawerState, scope = scope) },
            bottomBar = {
                MainScreenBottomBar(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                )
            },
        ) { innerPadding ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    ScoresContent(
                        uiState = uiState,
                        onPreviousJornada = onPreviousJornada,
                        onNextJornada = onNextJornada,
                    )
                }
            }
        }
    }
}

@Composable
internal fun ScoresContent(
    uiState: ScoresUiState,
    onPreviousJornada: () -> Unit = {},
    onNextJornada: () -> Unit = {},
) {
    when (uiState) {
        is ScoresUiState.Loading -> LoadingContent()
        is ScoresUiState.Matches -> MatchesContent(uiState, onPreviousJornada, onNextJornada)
        is ScoresUiState.Empty -> EmptyContent(uiState, onPreviousJornada, onNextJornada)
        is ScoresUiState.Failure -> Text(
            text = stringResource(R.string.error_loading_matches),
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Composable
private fun LoadingContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val pulseTransition = rememberInfiniteTransition(label = "loading_logo_pulse")
        val logoAlpha by pulseTransition.animateFloat(
            initialValue = 0.4f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "loading_logo_alpha",
        )
        Image(
            painter = painterResource(R.drawable.ic_app_logo),
            contentDescription = null,
            alpha = logoAlpha,
            modifier = Modifier
                .size(96.dp)
                .testTag("loading_logo"),
        )
        Text(
            text = stringResource(R.string.loading_matches),
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}

@Composable
private fun MatchesContent(
    uiState: ScoresUiState.Matches,
    onPreviousJornada: () -> Unit,
    onNextJornada: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        JornadaHeader(uiState.jornada, onPreviousJornada, onNextJornada)
        uiState.matches.forEachIndexed { index, match ->
            if (index > 0) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            }
            MatchRow(match)
        }
    }
}

@Composable
private fun EmptyContent(
    uiState: ScoresUiState.Empty,
    onPreviousJornada: () -> Unit,
    onNextJornada: () -> Unit,
) {
    Column(modifier = Modifier.padding(16.dp)) {
        JornadaHeader(uiState.jornada, onPreviousJornada, onNextJornada)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_app_logo),
                contentDescription = null,
                alpha = 0.4f,
                modifier = Modifier
                    .padding(top = 24.dp)
                    .size(96.dp)
                    .testTag("empty_logo"),
            )
            Text(
                text = stringResource(R.string.empty_matches),
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}

@Composable
private fun JornadaHeader(jornada: Int, onPreviousJornada: () -> Unit, onNextJornada: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onPreviousJornada) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.content_description_previous_jornada),
            )
        }
        Text(
            text = stringResource(R.string.jornada_header, jornada),
            style = MaterialTheme.typography.titleMedium,
        )
        IconButton(onClick = onNextJornada) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = stringResource(R.string.content_description_next_jornada),
            )
        }
    }
}

@Composable
internal fun MainScreenDrawerContent() {
    ModalDrawerSheet {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_app_logo),
                contentDescription = null,
                modifier = Modifier
                    .size(56.dp)
                    .testTag("app_logo"),
            )
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
        HorizontalDivider()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainScreenTopBar(drawerState: DrawerState, scope: CoroutineScope) {
    CenterAlignedTopAppBar(
        title = { Text(stringResource(R.string.app_name)) },
        navigationIcon = {
            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                Icon(
                    Icons.Default.Menu,
                    contentDescription = stringResource(R.string.content_description_open_drawer),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}

@Composable
private fun MainScreenBottomBar(selectedTab: BottomBarTab, onTabSelected: (BottomBarTab) -> Unit) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.primary,
    ) {
        BottomBarTab.entries.forEach { tab ->
            val label = stringResource(tab.labelRes)
            NavigationBarItem(
                selected = tab == selectedTab,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = when (tab) {
                            BottomBarTab.Resultados -> Icons.AutoMirrored.Filled.List
                            BottomBarTab.Clasificacion -> Icons.Filled.Star
                        },
                        contentDescription = label,
                    )
                },
                label = { Text(label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                    selectedTextColor = MaterialTheme.colorScheme.onPrimary,
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    unselectedIconColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                    unselectedTextColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                ),
            )
        }
    }
}
