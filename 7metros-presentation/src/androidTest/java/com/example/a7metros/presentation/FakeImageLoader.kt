package com.example.a7metros.presentation

import coil3.ComponentRegistry
import coil3.ImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.request.Disposable
import coil3.request.ImageRequest
import coil3.request.ImageResult

// Fakes coil3.ImageLoader instead of driving Coil's real network/decode pipeline (which would
// need an actual SVG fetch over the network, flaky and slow in a test). CrestPreloader only
// ever calls execute(), so every other ImageLoader member is unreachable from these tests and
// left failing loudly if that ever changes.
internal class FakeImageLoader(
    private val respond: suspend (ImageRequest) -> ImageResult,
) : ImageLoader {
    override val defaults: ImageRequest.Defaults get() = error("unused by CrestPreloader")
    override val components: ComponentRegistry get() = error("unused by CrestPreloader")
    override val memoryCache: MemoryCache? = null
    override val diskCache: DiskCache? = null
    override fun enqueue(request: ImageRequest): Disposable = error("unused by CrestPreloader")
    override suspend fun execute(request: ImageRequest): ImageResult = respond(request)
    override fun shutdown() = Unit
    override fun newBuilder(): ImageLoader.Builder = error("unused by CrestPreloader")
}
