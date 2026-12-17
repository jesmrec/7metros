package com.example.a7metros.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.a7metros.domain.Match
import com.example.a7metros.domain.MatchStatus
import com.example.a7metros.domain.Score
import com.example.a7metros.domain.Team
import com.example.a7metros.presentation.theme._7metrosTheme
import org.junit.Rule
import org.junit.Test

class MatchRowTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun finishedMatch_showsItsScore() {
        val match = Match(
            homeTeam = Team(fullName = "FC Barcelona", mediumName = "Barça"),
            awayTeam = Team(fullName = "CD Bidasoa Irun", mediumName = "Bidasoa"),
            score = Score(home = 22, away = 20),
            status = MatchStatus.FINISHED,
        )

        composeTestRule.setContent {
            _7metrosTheme {
                MatchRow(match)
            }
        }

        composeTestRule.onNodeWithText("22 - 20", substring = true).assertIsDisplayed()
    }
}
