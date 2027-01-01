package com.example.a7metros.presentation

import androidx.test.platform.app.InstrumentationRegistry
import com.example.a7metros.domain.GetCurrentJornadaMatchesUseCase
import com.example.a7metros.domain.JornadaMatches
import com.example.a7metros.domain.Match
import com.example.a7metros.domain.MatchStatus
import com.example.a7metros.domain.Score
import com.example.a7metros.domain.ScoresRepository
import com.example.a7metros.domain.Team
import coil3.request.ErrorResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private const val JORNADA = 5
private const val CREST_URL = "https://example.com/barca.svg"

private class FixedScoresRepository(private val result: Result<JornadaMatches>) : ScoresRepository {
    override suspend fun getCurrentJornadaMatches(jornada: Int?): Result<JornadaMatches> = result
}

// Unconfined, not a virtual-time StandardTestDispatcher: ScoresViewModel's init coroutine
// (and CrestPreloader's underneath it) must run eagerly, synchronously up to the gate below,
// so uiState can be asserted mid-preload without any advanceUntilIdle() choreography. The gate
// itself (a CompletableDeferred, not delay()) is what holds the coroutine open - see the
// CrestPreloaderTest for the actual real-time timeout behaviour this ViewModel delegates to.
class ScoresViewModelTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setMainDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    fun resetMainDispatcher() {
        Dispatchers.resetMain()
    }

    private fun matchWithCrest() = Match(
        homeTeam = Team(fullName = "FC Barcelona", mediumName = "Barça", logoUrl = CREST_URL),
        awayTeam = Team(fullName = "CD Bidasoa Irun", mediumName = "Bidasoa"),
        score = Score(home = 22, away = 20),
        status = MatchStatus.FINISHED,
    )

    // Regression guard for the whole point of CrestPreloader: without it, ScoresViewModel
    // used to flip to Matches as soon as the scrape result arrived, before any crest had
    // actually loaded - which is exactly the "crests pop in after results" bug being fixed.
    @Test
    fun uiState_staysLoading_whileACrestHasNotResolved_thenShowsMatchesOnceItDoes() {
        val crestGate = CompletableDeferred<Unit>()
        val imageLoader = FakeImageLoader { request ->
            crestGate.await()
            ErrorResult(image = null, request = request, throwable = IllegalStateException("fake"))
        }
        val repository = FixedScoresRepository(
            Result.success(JornadaMatches(jornada = JORNADA, matches = listOf(matchWithCrest()))),
        )
        val viewModel = ScoresViewModel(
            GetCurrentJornadaMatchesUseCase(repository),
            CrestPreloader(imageLoader, context, timeoutMillis = 10_000),
        )

        assertEquals(ScoresUiState.Loading, viewModel.uiState.value)

        crestGate.complete(Unit)

        val state = viewModel.uiState.value
        assertTrue("expected Matches once the crest resolved, was $state", state is ScoresUiState.Matches)
        assertEquals(JORNADA, (state as ScoresUiState.Matches).jornada)
    }

    // Guards the other half of the contract: preloading must not run (and so must not be able
    // to stall the screen) when there is nothing to show in the first place.
    @Test
    fun uiState_showsEmptyImmediately_withoutWaitingOnThePreloader() {
        val imageLoader = FakeImageLoader { error("preload must not run when there are no matches") }
        val repository = FixedScoresRepository(
            Result.success(JornadaMatches(jornada = JORNADA, matches = emptyList())),
        )
        val viewModel = ScoresViewModel(
            GetCurrentJornadaMatchesUseCase(repository),
            CrestPreloader(imageLoader, context, timeoutMillis = 10_000),
        )

        assertEquals(ScoresUiState.Empty(jornada = JORNADA), viewModel.uiState.value)
    }
}
