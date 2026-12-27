package com.example.a7metros.presentation

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.request.ImageRequest
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeoutOrNull

private const val CREST_PRELOAD_TIMEOUT_MS = 3_000L

// Warms Coil's cache with every crest before matches reach the UI, so MatchRow's AsyncImage
// resolves from cache instead of popping logos in one by one after the results are already
// visible. Requests run in parallel, each under its own timeout, so one slow or missing
// crest can't hold up the whole screen.
//
// timeoutMillis defaults to production's value but is overridable so CrestPreloaderTest and
// ScoresViewModelTest can use a short one - keeps those tests fast and deterministic instead
// of actually sleeping for CREST_PRELOAD_TIMEOUT_MS.
class CrestPreloader(
    private val imageLoader: ImageLoader,
    private val context: PlatformContext,
    private val timeoutMillis: Long = CREST_PRELOAD_TIMEOUT_MS,
) {
    suspend fun preload(logoUrls: Collection<String>) = coroutineScope {
        logoUrls.distinct()
            .map { url ->
                async {
                    withTimeoutOrNull(timeoutMillis) {
                        imageLoader.execute(ImageRequest.Builder(context).data(url).build())
                    }
                }
            }
            .awaitAll()
    }
}
