package com.example.a7metros.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a7metros.domain.GetCurrentJornadaMatchesUseCase
import com.example.a7metros.domain.Match
import com.example.a7metros.domain.MatchStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ScoresUiState {
    data object Loading : ScoresUiState
    data class Matches(val jornada: Int, val matches: List<MatchUiModel>) : ScoresUiState
    data class Empty(val jornada: Int) : ScoresUiState
    data object Failure : ScoresUiState
}

private fun Match.toUiModel() = MatchUiModel(
    homeTeamName = homeTeam.mediumName,
    homeTeamLogoUrl = homeTeam.logoUrl,
    awayTeamName = awayTeam.mediumName,
    awayTeamLogoUrl = awayTeam.logoUrl,
    homeScore = score?.home,
    awayScore = score?.away,
    status = status.toUiStatus(),
    minute = minute,
    kickoff = kickoff,
)

private fun MatchStatus.toUiStatus() = when (this) {
    MatchStatus.NOT_YET_PLAYED -> MatchUiStatus.NOT_YET_PLAYED
    MatchStatus.FIRST_HALF -> MatchUiStatus.FIRST_HALF
    MatchStatus.HALF_TIME -> MatchUiStatus.HALF_TIME
    MatchStatus.SECOND_HALF -> MatchUiStatus.SECOND_HALF
    MatchStatus.EXTRA_TIME -> MatchUiStatus.EXTRA_TIME
    MatchStatus.PENALTIES -> MatchUiStatus.PENALTIES
    MatchStatus.IN_PROGRESS -> MatchUiStatus.IN_PROGRESS
    MatchStatus.FINISHED -> MatchUiStatus.FINISHED
}

class ScoresViewModel(
    private val getCurrentJornadaMatches: GetCurrentJornadaMatchesUseCase,
    private val crestPreloader: CrestPreloader,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ScoresUiState>(ScoresUiState.Loading)
    val uiState: StateFlow<ScoresUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // The jornada currently on screen, once known - null only before the first load
    // resolves. A match postponed out of its round's normal window (e.g. played weeks
    // after the round it belongs to) never comes back once the app moves on to later
    // rounds unless the user can navigate back to that exact jornada, so previous/next
    // re-request an explicit jornada number instead of always asking for "current".
    private var viewedJornada: Int? = null

    init {
        viewModelScope.launch { loadMatches(jornada = null) }
    }

    // Keeps the currently displayed list up while a pull-to-refresh is in flight, rather
    // than flipping uiState back to Loading and hiding it - isRefreshing drives the
    // indicator instead. Refreshes whichever jornada is on screen, not necessarily
    // "current", so checking back on a postponed match keeps you where you were.
    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            loadMatches(viewedJornada)
            _isRefreshing.value = false
        }
    }

    fun showPreviousJornada() {
        viewedJornada?.let { jornada -> viewModelScope.launch { loadMatches(jornada - 1) } }
    }

    fun showNextJornada() {
        viewedJornada?.let { jornada -> viewModelScope.launch { loadMatches(jornada + 1) } }
    }

    private suspend fun loadMatches(jornada: Int?) {
        _uiState.value = getCurrentJornadaMatches(jornada).fold(
            onSuccess = { jornadaMatches ->
                viewedJornada = jornadaMatches.jornada
                if (jornadaMatches.matches.isEmpty()) {
                    ScoresUiState.Empty(jornada = jornadaMatches.jornada)
                } else {
                    preloadCrests(jornadaMatches.matches)
                    ScoresUiState.Matches(
                        jornada = jornadaMatches.jornada,
                        matches = jornadaMatches.matches.map { it.toUiModel() },
                    )
                }
            },
            // Leaves viewedJornada untouched on failure, e.g. navigating past the last
            // played jornada, so the user can navigate back without losing their place.
            onFailure = { ScoresUiState.Failure },
        )
    }

    // Runs before the state switches to Matches, so the Loading screen stays up until
    // every crest is cached (or its own timeout gives up) - see CrestPreloader.
    private suspend fun preloadCrests(matches: List<Match>) {
        val logoUrls = matches.flatMap { listOfNotNull(it.homeTeam.logoUrl, it.awayTeam.logoUrl) }
        crestPreloader.preload(logoUrls)
    }
}
