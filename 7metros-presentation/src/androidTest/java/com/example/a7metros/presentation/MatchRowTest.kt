package com.example.a7metros.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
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

    private val homeTeamName = "Barça"
    private val awayTeamName = "Bidasoa"

    private fun testMatch(
        status: MatchUiStatus,
        homeTeamLogoUrl: String? = null,
        awayTeamLogoUrl: String? = null,
        homeScore: Int? = null,
        awayScore: Int? = null,
        minute: Int? = null,
        kickoff: LocalDateTime? = null,
    ) = MatchUiModel(
        homeTeamName = homeTeamName,
        homeTeamLogoUrl = homeTeamLogoUrl,
        awayTeamName = awayTeamName,
        awayTeamLogoUrl = awayTeamLogoUrl,
        homeScore = homeScore,
        awayScore = awayScore,
        status = status,
        minute = minute,
        kickoff = kickoff,
    )

    private fun renderMatch(match: MatchUiModel) {
        composeTestRule.setContent {
            _7metrosTheme {
                MatchRow(match)
            }
        }
    }

    @Test
    fun finishedMatch_showsItsScore() {
        renderMatch(testMatch(status = MatchUiStatus.FINISHED, homeScore = 22, awayScore = 20))

        composeTestRule.onNodeWithText("22 - 20", substring = true).assertIsDisplayed()
    }

    @Test
    fun matchWithTeamCrests_rendersWithoutError() {
        renderMatch(
            testMatch(
                status = MatchUiStatus.FINISHED,
                homeTeamLogoUrl = "https://example.com/barca.svg",
                awayTeamLogoUrl = "https://example.com/bidasoa.svg",
                homeScore = 22,
                awayScore = 20,
            ),
        )

        composeTestRule.onNodeWithText("Barça", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Bidasoa", substring = true).assertIsDisplayed()
    }

    @Test
    fun matchWithoutTeamCrests_rendersWithoutError() {
        renderMatch(testMatch(status = MatchUiStatus.FINISHED, homeScore = 22, awayScore = 20))

        composeTestRule.onNodeWithText("Barça", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Bidasoa", substring = true).assertIsDisplayed()
    }

    @Test
    fun notYetPlayedMatch_notToday_showsDateAndTime() {
        val kickoff = LocalDate.now().plusDays(10).atTime(20, 0)
        renderMatch(testMatch(status = MatchUiStatus.NOT_YET_PLAYED, kickoff = kickoff))

        composeTestRule.onNodeWithText(TEST_DATE_FORMAT.format(kickoff)).assertIsDisplayed()
        composeTestRule.onNodeWithText(TEST_TIME_FORMAT.format(kickoff)).assertIsDisplayed()
    }

    @Test
    fun notYetPlayedMatch_today_showsHoyAndTime() {
        val kickoff: LocalDateTime = LocalDate.now().atTime(20, 0)
        renderMatch(testMatch(status = MatchUiStatus.NOT_YET_PLAYED, kickoff = kickoff))

        composeTestRule.onNodeWithText("Hoy").assertIsDisplayed()
        composeTestRule.onNodeWithText(TEST_TIME_FORMAT.format(kickoff)).assertIsDisplayed()
    }

    @Test
    fun firstHalfMatch_showsScoreMinuteAndFirstHalfIndicator() {
        renderMatch(
            testMatch(status = MatchUiStatus.FIRST_HALF, homeScore = 22, awayScore = 20, minute = 35),
        )

        composeTestRule.onNodeWithText("22 - 20", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("35'").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Primera parte").assertIsDisplayed()
    }

    @Test
    fun secondHalfMatch_showsScoreMinuteAndSecondHalfIndicator() {
        renderMatch(
            testMatch(status = MatchUiStatus.SECOND_HALF, homeScore = 22, awayScore = 20, minute = 12),
        )

        composeTestRule.onNodeWithText("22 - 20", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("12'").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Segunda parte").assertIsDisplayed()
    }

    @Test
    fun liveMatchInExtraTime_showsMinuteMarkedAsExtraTime() {
        renderMatch(
            testMatch(status = MatchUiStatus.EXTRA_TIME, homeScore = 22, awayScore = 20, minute = 35),
        )

        composeTestRule.onNodeWithText("22 - 20", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("ET 35'").assertIsDisplayed()
    }

    @Test
    fun halfTimeMatch_showsHalfTimeLabel() {
        renderMatch(testMatch(status = MatchUiStatus.HALF_TIME, homeScore = 22, awayScore = 20))

        composeTestRule.onNodeWithText("22 - 20", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Descanso").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Primera parte").assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription("Segunda parte").assertDoesNotExist()
    }

    @Test
    fun penaltyShootoutMatch_showsPenaltiesLabel() {
        renderMatch(testMatch(status = MatchUiStatus.PENALTIES, homeScore = 22, awayScore = 22))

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
            testMatch(status = MatchUiStatus.IN_PROGRESS, homeScore = 22, awayScore = 20, minute = 61),
        )

        composeTestRule.onNodeWithText("22 - 20", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("61'").assertIsDisplayed()
    }

    @Test
    fun liveMatchWithNoMinute_showsOnlyScore() {
        renderMatch(testMatch(status = MatchUiStatus.IN_PROGRESS, homeScore = 22, awayScore = 20))

        composeTestRule.onNodeWithText("22 - 20", substring = true).assertIsDisplayed()
    }
}
