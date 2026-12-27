package com.example.a7metros.presentation

import androidx.test.platform.app.InstrumentationRegistry
import coil3.request.ErrorResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val TEST_TIMEOUT_MS = 200L
private const val FAST_RESPONSE_MS = 20L
private const val SLOW_URL = "https://example.com/never-resolves.svg"
private const val FAST_URL = "https://example.com/resolves-quickly.svg"

// CrestPreloader exists to trade a known cost (holding the loading screen up a little longer)
// for a UX fix (team crests no longer pop in one by one after the results are already on
// screen - see ScoresViewModel.preloadCrests). These tests pin down that trade's two halves:
// every crest preloads in parallel, so the wait is bounded by the slowest one rather than
// their sum, and one crest that never responds is capped by its own timeout instead of
// hanging the whole screen or the other crests alongside it.
//
// Runs on real coroutine time (runBlocking), not a virtual-time TestDispatcher: the whole
// point is to observe actual elapsed time racing against the timeout, which a virtual clock
// would auto-advance through instantly and make meaningless. A short timeoutMillis is
// injected (production's CrestPreloader default is much larger) so that race still only
// costs this test a couple hundred real milliseconds.
class CrestPreloaderTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun preload_resolvesAsSoonAsCrestsRespond_insteadOfAlwaysWaitingForTheTimeout() = runBlocking {
        val imageLoader = FakeImageLoader { request ->
            delay(FAST_RESPONSE_MS)
            ErrorResult(image = null, request = request, throwable = IllegalStateException("fake"))
        }
        val preloader = CrestPreloader(imageLoader, context, timeoutMillis = TEST_TIMEOUT_MS)

        val elapsedMillis = withTimeout(TEST_TIMEOUT_MS) {
            val start = System.nanoTime()
            preloader.preload(listOf(FAST_URL, "https://example.com/another.svg"))
            (System.nanoTime() - start) / 1_000_000
        }

        assertTrue(
            "expected preload to return close to the ${FAST_RESPONSE_MS}ms response time, " +
                "not the full ${TEST_TIMEOUT_MS}ms timeout, but took ${elapsedMillis}ms",
            elapsedMillis < TEST_TIMEOUT_MS,
        )
    }

    @Test
    fun preload_boundsAHangingCrestByItsOwnTimeout_withoutBlockingTheOthers() = runBlocking {
        val respondedUrls = mutableListOf<String>()
        val imageLoader = FakeImageLoader { request ->
            val url = request.data as String
            if (url == SLOW_URL) {
                delay(Long.MAX_VALUE)
            } else {
                delay(FAST_RESPONSE_MS)
            }
            respondedUrls += url
            ErrorResult(image = null, request = request, throwable = IllegalStateException("fake"))
        }
        val preloader = CrestPreloader(imageLoader, context, timeoutMillis = TEST_TIMEOUT_MS)

        // Generous outer bound: only guards against preload() hanging forever if the
        // per-crest timeout were broken; the real assertion is respondedUrls below.
        withTimeout(TEST_TIMEOUT_MS * 10) {
            preloader.preload(listOf(SLOW_URL, FAST_URL))
        }

        assertEquals(listOf(FAST_URL), respondedUrls)
    }
}
