package com.example.a7metros.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.example.a7metros.domain.Match
import com.example.a7metros.domain.MatchStatus
import com.example.a7metros.domain.Score
import com.example.a7metros.domain.Team
import com.example.a7metros.presentation.theme._7metrosTheme
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val TEST_DATE_FORMAT = DateTimeFormatter.ofPattern("EEE dd/MM", Locale.forLanguageTag("es-ES"))
private val TEST_TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm", Locale.forLanguageTag("es-ES"))

class MatchRowTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val homeTeam = Team(fullName = "FC Barcelona", mediumName = "Barça")
    private val awayTeam = Team(fullName = "CD Bidasoa Irun", mediumName = "Bidasoa")

    private fun renderMatch(match: Match) {
        composeTestRule.setContent {
            _7metrosTheme {
                MatchRow(match)
            }
        }
    }

    @Test
    fun finishedMatch_showsItsScore() {
        renderMatch(
            Match(
                homeTeam = homeTeam,
                awayTeam = awayTeam,
                score = Score(home = 22, away = 20),
                status = MatchStatus.FINISHED,
            ),
        )

        composeTestRule.onNodeWithText("22 - 20", substring = true).assertIsDisplayed()
    }

    @Test
    fun matchWithTeamCrests_rendersWithoutError() {
        renderMatch(
            Match(
                homeTeam = homeTeam.copy(logoUrl = "https://example.com/barca.svg"),
                awayTeam = awayTeam.copy(logoUrl = "https://example.com/bidasoa.svg"),
                score = Score(home = 22, away = 20),
                status = MatchStatus.FINISHED,
            ),
        )

        composeTestRule.onNodeWithText("Barça", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Bidasoa", substring = true).assertIsDisplayed()
    }

    @Test
    fun matchWithoutTeamCrests_rendersWithoutError() {
        renderMatch(
            Match(
                homeTeam = homeTeam.copy(logoUrl = null),
                awayTeam = awayTeam.copy(logoUrl = null),
                score = Score(home = 22, away = 20),
                status = MatchStatus.FINISHED,
            ),
        )

        composeTestRule.onNodeWithText("Barça", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Bidasoa", substring = true).assertIsDisplayed()
    }

    @Test
    fun notYetPlayedMatch_notToday_showsDateAndTime() {
        val kickoff = LocalDate.now().plusDays(10).atTime(20, 0)
        renderMatch(
            Match(
                homeTeam = homeTeam,
                awayTeam = awayTeam,
                score = null,
                status = MatchStatus.NOT_YET_PLAYED,
                kickoff = kickoff,
            ),
        )

        composeTestRule.onNodeWithText(TEST_DATE_FORMAT.format(kickoff)).assertIsDisplayed()
        composeTestRule.onNodeWithText(TEST_TIME_FORMAT.format(kickoff)).assertIsDisplayed()
    }

    @Test
    fun notYetPlayedMatch_today_showsHoyAndTime() {
        val kickoff: LocalDateTime = LocalDate.now().atTime(20, 0)
        renderMatch(
            Match(
                homeTeam = homeTeam,
                awayTeam = awayTeam,
                score = null,
                status = MatchStatus.NOT_YET_PLAYED,
                kickoff = kickoff,
            ),
        )

        composeTestRule.onNodeWithText("Hoy").assertIsDisplayed()
        composeTestRule.onNodeWithText(TEST_TIME_FORMAT.format(kickoff)).assertIsDisplayed()
    }

    @Test
    fun firstHalfMatch_showsScoreMinuteAndFirstHalfIndicator() {
        renderMatch(
            Match(
                homeTeam = homeTeam,
                awayTeam = awayTeam,
                score = Score(home = 22, away = 20),
                status = MatchStatus.FIRST_HALF,
                minute = 35,
            ),
        )

        composeTestRule.onNodeWithText("22 - 20", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("35'").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Primera parte").assertIsDisplayed()
    }

    @Test
    fun secondHalfMatch_showsScoreMinuteAndSecondHalfIndicator() {
        renderMatch(
            Match(
                homeTeam = homeTeam,
                awayTeam = awayTeam,
                score = Score(home = 22, away = 20),
                status = MatchStatus.SECOND_HALF,
                minute = 12,
            ),
        )

        composeTestRule.onNodeWithText("22 - 20", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("12'").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Segunda parte").assertIsDisplayed()
    }

    @Test
    fun liveMatchInExtraTime_showsMinuteMarkedAsExtraTime() {
        renderMatch(
            Match(
                homeTeam = homeTeam,
                awayTeam = awayTeam,
                score = Score(home = 22, away = 20),
                status = MatchStatus.EXTRA_TIME,
                minute = 35,
            ),
        )

        composeTestRule.onNodeWithText("22 - 20", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("ET 35'").assertIsDisplayed()
    }

    @Test
    fun halfTimeMatch_showsHalfTimeLabel() {
        renderMatch(
            Match(
                homeTeam = homeTeam,
                awayTeam = awayTeam,
                score = Score(home = 22, away = 20),
                status = MatchStatus.HALF_TIME,
            ),
        )

        composeTestRule.onNodeWithText("22 - 20", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Descanso").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Primera parte").assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription("Segunda parte").assertDoesNotExist()
    }

    @Test
    fun penaltyShootoutMatch_showsPenaltiesLabel() {
        renderMatch(
            Match(
                homeTeam = homeTeam,
                awayTeam = awayTeam,
                score = Score(home = 22, away = 22),
                status = MatchStatus.PENALTIES,
            ),
        )

        composeTestRule.onNodeWithText("22 - 22", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Penaltis").assertIsDisplayed()
    }

    // Reachable in practice: AsobalResultsParser attaches a minute to any status text it
    // doesn't recognize, which maps to IN_PROGRESS (see AsobalResultsParserTest's
    // "treats an unrecognized status label as in progress"). Exercises the generic
    // minute branch's plain-text path, as opposed to EXTRA_TIME's "ET"-prefixed one.
    @Test
    fun liveMatchInUnrecognizedPhaseWithMinute_showsScoreAndPlainMinute() {
        renderMatch(
            Match(
                homeTeam = homeTeam,
                awayTeam = awayTeam,
                score = Score(home = 22, away = 20),
                status = MatchStatus.IN_PROGRESS,
                minute = 61,
            ),
        )

        composeTestRule.onNodeWithText("22 - 20", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("61'").assertIsDisplayed()
    }

    @Test
    fun liveMatchWithNoMinute_showsOnlyScore() {
        renderMatch(
            Match(
                homeTeam = homeTeam,
                awayTeam = awayTeam,
                score = Score(home = 22, away = 20),
                status = MatchStatus.IN_PROGRESS,
            ),
        )

        composeTestRule.onNodeWithText("22 - 20", substring = true).assertIsDisplayed()
    }
}
