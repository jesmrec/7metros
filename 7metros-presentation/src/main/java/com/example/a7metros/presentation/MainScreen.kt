package com.example.a7metros.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.a7metros.domain.Match
import com.example.a7metros.domain.MatchStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import java.util.Locale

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
private fun ScoresContent(
    uiState: ScoresUiState,
    onPreviousJornada: () -> Unit = {},
    onNextJornada: () -> Unit = {},
) {
    when (uiState) {
        is ScoresUiState.Loading -> Text(
            text = stringResource(R.string.loading_matches),
            modifier = Modifier.padding(16.dp),
        )
        is ScoresUiState.Matches -> Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            JornadaHeader(uiState.jornada, onPreviousJornada, onNextJornada)
            uiState.matches.forEach { match -> MatchRow(match) }
        }
        is ScoresUiState.Empty -> Column(modifier = Modifier.padding(16.dp)) {
            JornadaHeader(uiState.jornada, onPreviousJornada, onNextJornada)
            Text(text = stringResource(R.string.empty_matches))
        }
        is ScoresUiState.Failure -> Text(
            text = stringResource(R.string.error_loading_matches),
            modifier = Modifier.padding(16.dp),
        )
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

private val KICKOFF_FORMAT = DateTimeFormatter.ofPattern("EEE dd/MM HH:mm", Locale.forLanguageTag("es-ES"))

// "FINISHED" left no room for the crest next to it in the match row - "F" fits instead.
private fun MatchStatus.shortLabel(): String = if (this == MatchStatus.FINISHED) "F" else name

@Composable
internal fun MatchRow(match: Match) {
    val scoreText = match.score?.let { "${it.home} - ${it.away}" } ?: "- : -"
    val statusLabel = match.status.shortLabel()
    val statusText = when {
        match.minute != null -> "$statusLabel (${match.minute}')"
        match.kickoff != null -> "$statusLabel (${KICKOFF_FORMAT.format(match.kickoff)})"
        else -> statusLabel
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TeamCrest(match.homeTeam.logoUrl)
            Text(text = "${match.homeTeam.mediumName} $scoreText ${match.awayTeam.mediumName} ($statusText)")
        }
        TeamCrest(
            logoUrl = match.awayTeam.logoUrl,
            modifier = Modifier.align(Alignment.TopEnd),
        )
    }
}

// No reserved space or placeholder when a team has no crest - the row renders using only
// its medium name, same as before this feature existed.
@Composable
private fun TeamCrest(logoUrl: String?, modifier: Modifier = Modifier) {
    if (logoUrl != null) {
        AsyncImage(
            model = logoUrl,
            contentDescription = null,
            modifier = modifier
                .padding(horizontal = 4.dp)
                .size(24.dp),
        )
    }
}

@Composable
private fun MainScreenDrawerContent() {
    ModalDrawerSheet {
        Text(
            text = stringResource(R.string.drawer_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(16.dp),
        )
        HorizontalDivider()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreenTopBar(drawerState: DrawerState, scope: CoroutineScope) {
    CenterAlignedTopAppBar(
        title = { Text(stringResource(R.string.app_bar_title)) },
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
