package com.example.a7metros.presentation

import java.time.LocalDateTime

// Presentation-layer mirror of domain.Match/MatchStatus: Composables must not import domain
// types directly (architecture-conformance rule), so ScoresViewModel maps into this instead.
data class MatchUiModel(
    val homeTeamName: String,
    val homeTeamLogoUrl: String?,
    val awayTeamName: String,
    val awayTeamLogoUrl: String?,
    val homeScore: Int?,
    val awayScore: Int?,
    val status: MatchUiStatus,
    val minute: Int? = null,
    val kickoff: LocalDateTime? = null,
)

enum class MatchUiStatus {
    NOT_YET_PLAYED,
    FIRST_HALF,
    HALF_TIME,
    SECOND_HALF,
    EXTRA_TIME,
    PENALTIES,
    IN_PROGRESS,
    FINISHED,
}
