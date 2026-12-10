package com.example.a7metros.data

import com.example.a7metros.datasource.DataSource
import com.example.a7metros.datasource.asobal.AsobalJornadaMatches
import com.example.a7metros.datasource.asobal.AsobalMatch
import com.example.a7metros.datasource.asobal.AsobalMatchStatus
import com.example.a7metros.datasource.asobal.AsobalScore
import com.example.a7metros.datasource.asobal.AsobalTeam
import com.example.a7metros.domain.JornadaMatches
import com.example.a7metros.domain.Match
import com.example.a7metros.domain.MatchStatus
import com.example.a7metros.domain.Score
import com.example.a7metros.domain.Team
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import java.time.LocalDateTime

private const val JORNADA = 5
private val KICKOFF = LocalDateTime.parse("2026-11-15T12:00")

private class RecordingFakeDataSource(
    private val result: Result<AsobalJornadaMatches>,
) : DataSource {
    var requestedJornada: Int? = null
        private set

    override suspend fun fetchResults(jornada: Int?): Result<AsobalJornadaMatches> {
        requestedJornada = jornada
        return result
    }
}

class AsobalScoresRepositoryTest {

    @Test
    fun `getCurrentJornadaMatches maps match states, minute and kickoff to the domain model`() = runTest {
        val asobalMatches = listOf(
            AsobalMatch(
                homeTeam = AsobalTeam(fullName = "Fraikin BM. Granollers", mediumName = "Granollers"),
                awayTeam = AsobalTeam(fullName = "Barça", mediumName = "Barça"),
                score = AsobalScore(home = 25, away = 36),
                status = AsobalMatchStatus.FINISHED,
            ),
            AsobalMatch(
                homeTeam = AsobalTeam(fullName = "BM Caserío Ciudad Real", mediumName = "Ciudad Real"),
                awayTeam = AsobalTeam(fullName = "Bathco BM. Torrelavega", mediumName = "Torrelavega"),
                score = AsobalScore(home = 10, away = 8),
                status = AsobalMatchStatus.SECOND_HALF,
                minute = 52,
            ),
            AsobalMatch(
                homeTeam = AsobalTeam(fullName = "Dicorpebal Logroño La Rioja", mediumName = "Logroño"),
                awayTeam = AsobalTeam(fullName = "IRUDEK Bidasoa Irun", mediumName = "Bidasoa"),
                score = null,
                status = AsobalMatchStatus.NOT_YET_PLAYED,
                kickoff = KICKOFF,
            ),
        )
        val repository = AsobalScoresRepository(
            RecordingFakeDataSource(Result.success(AsobalJornadaMatches(JORNADA, asobalMatches))),
        )

        val result = repository.getCurrentJornadaMatches()

        assertEquals(
            JornadaMatches(
                jornada = JORNADA,
                matches = listOf(
                    Match(
                        homeTeam = Team(fullName = "Fraikin BM. Granollers", mediumName = "Granollers"),
                        awayTeam = Team(fullName = "Barça", mediumName = "Barça"),
                        score = Score(home = 25, away = 36),
                        status = MatchStatus.FINISHED,
                    ),
                    Match(
                        homeTeam = Team(fullName = "BM Caserío Ciudad Real", mediumName = "Ciudad Real"),
                        awayTeam = Team(fullName = "Bathco BM. Torrelavega", mediumName = "Torrelavega"),
                        score = Score(home = 10, away = 8),
                        status = MatchStatus.SECOND_HALF,
                        minute = 52,
                    ),
                    Match(
                        homeTeam = Team(fullName = "Dicorpebal Logroño La Rioja", mediumName = "Logroño"),
                        awayTeam = Team(fullName = "IRUDEK Bidasoa Irun", mediumName = "Bidasoa"),
                        score = null,
                        status = MatchStatus.NOT_YET_PLAYED,
                        kickoff = KICKOFF,
                    ),
                ),
            ),
            result.getOrThrow(),
        )
    }

    @Test
    fun `getCurrentJornadaMatches forwards an explicit jornada to the datasource unchanged`() = runTest {
        val dataSource = RecordingFakeDataSource(Result.success(AsobalJornadaMatches(JORNADA, emptyList())))
        val repository = AsobalScoresRepository(dataSource)

        repository.getCurrentJornadaMatches(jornada = JORNADA)

        assertEquals(JORNADA, dataSource.requestedJornada)
    }

    @Test
    fun `getCurrentJornadaMatches surfaces a datasource failure as a Result failure`() = runTest {
        val failure = IllegalStateException("boom")
        val repository = AsobalScoresRepository(RecordingFakeDataSource(Result.failure(failure)))

        val result = repository.getCurrentJornadaMatches()

        assertSame(failure, result.exceptionOrNull())
    }
}
