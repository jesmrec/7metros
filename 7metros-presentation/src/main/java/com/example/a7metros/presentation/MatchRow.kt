package com.example.a7metros.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.a7metros.presentation.theme.matchScoreText
import com.example.a7metros.presentation.theme.matchStatusText
import com.example.a7metros.presentation.theme.teamNameText
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val KICKOFF_DATE_FORMAT = DateTimeFormatter.ofPattern("EEE dd/MM", Locale.forLanguageTag("es-ES"))
private val KICKOFF_TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm", Locale.forLanguageTag("es-ES"))

private val MatchInfoWidth = 88.dp
private val LiveDotSize = 6.dp
private val HalfDotSpacing = 2.dp
private const val INACTIVE_HALF_DOT_ALPHA = 0.25f

@Composable
internal fun MatchRow(match: MatchUiModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        // Top, not CenterVertically: the match-info column can be one line (score only) or
        // two (score + status/minute), and centering it against the single-line team name
        // would shift the name down to the midpoint between those lines instead of level
        // with the score on top.
        verticalAlignment = Alignment.Top,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TeamCrest(match.homeTeamLogoUrl)
            Text(
                text = match.homeTeamName,
                style = teamNameText,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
        MatchInfo(match = match, modifier = Modifier.width(MatchInfoWidth))
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = match.awayTeamName,
                style = teamNameText,
                textAlign = TextAlign.Start,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            TeamCrest(match.awayTeamLogoUrl)
        }
    }
}

// Every status except not-yet-played and finished is a live phase - see the `scores` delta's
// "live match's info is visually flagged as in-progress" requirement.
private fun MatchUiStatus.isLive() = this != MatchUiStatus.NOT_YET_PLAYED && this != MatchUiStatus.FINISHED

@Composable
private fun MatchInfo(match: MatchUiModel, modifier: Modifier = Modifier) {
    val infoColor = if (match.status.isLive()) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val scoreText = if (match.homeScore != null && match.awayScore != null) {
        "${match.homeScore} - ${match.awayScore}"
    } else {
        "- : -"
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when {
            match.status == MatchUiStatus.NOT_YET_PLAYED -> NotYetPlayedInfo(kickoff = match.kickoff, color = infoColor)

            // Half-time carries no dot at all, live or otherwise - the game is paused,
            // not in progress, so a "live" indicator here would be misleading.
            match.status == MatchUiStatus.HALF_TIME -> {
                Text(text = scoreText, style = matchScoreText, color = infoColor)
                Text(text = stringResource(R.string.match_info_half_time), style = matchStatusText, color = infoColor)
            }

            match.status == MatchUiStatus.PENALTIES -> {
                Text(text = scoreText, style = matchScoreText, color = infoColor)
                LiveStatusLine(text = stringResource(R.string.match_info_penalties), color = infoColor)
            }

            match.status == MatchUiStatus.FIRST_HALF && match.minute != null -> {
                Text(text = scoreText, style = matchScoreText, color = infoColor)
                HalfStatusLine(firstHalfActive = true, minuteText = "${match.minute}'", color = infoColor)
            }

            match.status == MatchUiStatus.SECOND_HALF && match.minute != null -> {
                Text(text = scoreText, style = matchScoreText, color = infoColor)
                HalfStatusLine(firstHalfActive = false, minuteText = "${match.minute}'", color = infoColor)
            }

            match.minute != null -> {
                Text(text = scoreText, style = matchScoreText, color = infoColor)
                val minuteText = if (match.status == MatchUiStatus.EXTRA_TIME) {
                    "${stringResource(R.string.match_info_extra_time_marker)} ${match.minute}'"
                } else {
                    "${match.minute}'"
                }
                LiveStatusLine(text = minuteText, color = infoColor)
            }

            else -> Text(text = scoreText, style = matchScoreText, color = infoColor)
        }
    }
}

@Composable
private fun NotYetPlayedInfo(kickoff: LocalDateTime?, color: Color) {
    val dateLine = if (kickoff?.toLocalDate() == LocalDate.now()) {
        stringResource(R.string.match_info_today)
    } else {
        kickoff?.let { KICKOFF_DATE_FORMAT.format(it) }.orEmpty()
    }
    Text(text = dateLine, style = matchStatusText, color = color)
    Text(
        text = kickoff?.let { KICKOFF_TIME_FORMAT.format(it) }.orEmpty(),
        style = matchStatusText,
        color = color,
    )
}

@Composable
private fun LiveStatusLine(text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(LiveDotSize)
                .background(color = color, shape = CircleShape),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, style = matchStatusText, color = color)
    }
}

// Two dots instead of one so the active half is visible at a glance, without the minute
// alone (which resets each half) being the only cue to which half is being played.
@Composable
private fun HalfStatusLine(firstHalfActive: Boolean, minuteText: String, color: Color) {
    val description = stringResource(
        if (firstHalfActive) R.string.content_description_first_half else R.string.content_description_second_half,
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        HalfDot(filled = firstHalfActive, color = color)
        Spacer(modifier = Modifier.width(HalfDotSpacing))
        HalfDot(filled = !firstHalfActive, color = color)
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = minuteText, style = matchStatusText, color = color)
    }
}

@Composable
private fun HalfDot(filled: Boolean, color: Color) {
    Box(
        modifier = Modifier
            .size(LiveDotSize)
            .background(
                color = if (filled) color else color.copy(alpha = INACTIVE_HALF_DOT_ALPHA),
                shape = CircleShape,
            ),
    )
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
