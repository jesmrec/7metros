package com.example.a7metros.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.example.a7metros.domain.Match
import com.example.a7metros.domain.MatchStatus
import com.example.a7metros.domain.Score
import com.example.a7metros.domain.Team
import com.example.a7metros.presentation.theme._7metrosTheme
import org.junit.Rule
import org.junit.Test

class ScoresContentTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val homeTeam = Team(fullName = "FC Barcelona", mediumName = "Barça")
    private val awayTeam = Team(fullName = "CD Bidasoa Irun", mediumName = "Bidasoa")
    private val thirdTeam = Team(fullName = "BM Granollers", mediumName = "Granollers")
    private val fourthTeam = Team(fullName = "Helvetia Anaitasuna", mediumName = "Anaitasuna")

    private fun renderContent(uiState: ScoresUiState) {
        composeTestRule.setContent {
            _7metrosTheme {
                ScoresContent(uiState = uiState)
            }
        }
    }

    @Test
    fun loadingState_showsLoadingText() {
        renderContent(ScoresUiState.Loading)

        composeTestRule.onNodeWithText("Cargando resultados…").assertIsDisplayed()
    }

    @Test
    fun loadingState_showsLogo() {
        renderContent(ScoresUiState.Loading)

        composeTestRule.onNodeWithTag("loading_logo").assertIsDisplayed()
    }

    @Test
    fun matchesState_showsJornadaHeaderAndEachMatch() {
        renderContent(
            ScoresUiState.Matches(
                jornada = 5,
                matches = listOf(
                    Match(
                        homeTeam = homeTeam,
                        awayTeam = awayTeam,
                        score = Score(home = 22, away = 20),
                        status = MatchStatus.FINISHED,
                    ),
                    Match(
                        homeTeam = thirdTeam,
                        awayTeam = fourthTeam,
                        score = Score(home = 10, away = 9),
                        status = MatchStatus.FINISHED,
                    ),
                ),
            ),
        )

        composeTestRule.onNodeWithText("Jornada 5").assertIsDisplayed()
        composeTestRule.onNodeWithText("Barça", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Bidasoa", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Granollers", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Anaitasuna", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("22 - 20", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("10 - 9", substring = true).assertIsDisplayed()
    }

    @Test
    fun emptyState_showsJornadaHeaderAndEmptyText() {
        renderContent(ScoresUiState.Empty(jornada = 5))

        composeTestRule.onNodeWithText("Jornada 5").assertIsDisplayed()
        composeTestRule.onNodeWithText("No hay partidos disponibles").assertIsDisplayed()
    }

    @Test
    fun emptyState_showsLogo() {
        renderContent(ScoresUiState.Empty(jornada = 5))

        composeTestRule.onNodeWithTag("empty_logo").assertIsDisplayed()
    }

    @Test
    fun failureState_showsErrorTextAndNoMatchData() {
        renderContent(ScoresUiState.Failure)

        composeTestRule.onNodeWithText("No se han podido cargar los resultados").assertIsDisplayed()
    }
}
