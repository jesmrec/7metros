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
class CrestPreloader(
    private val imageLoader: ImageLoader,
    private val context: PlatformContext,
) {
    suspend fun preload(logoUrls: Collection<String>) = coroutineScope {
        logoUrls.distinct()
            .map { url ->
                async {
                    withTimeoutOrNull(CREST_PRELOAD_TIMEOUT_MS) {
                        imageLoader.execute(ImageRequest.Builder(context).data(url).build())
                    }
                }
            }
            .awaitAll()
    }
}
