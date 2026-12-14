package com.example.a7metros

import coil3.svg.SvgDecoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppImageLoaderTest {

    @Test
    fun `svgComponentRegistry registers the SVG decoder factory`() {
        val registry = svgComponentRegistry()

        assertTrue(registry.decoderFactories.any { it is SvgDecoder.Factory })
    }

    // Without this, a remote crest URL fails at fetch time before ever reaching the SVG
    // decoder - the actual bug this test guards against, found only by running the app.
    // OkHttpNetworkFetcherFactory() is a top-level Kotlin function, not a public class, so
    // its result can't be type-checked with `is`; asserting the registry gained exactly one
    // fetcher factory is the closest available proof it was registered.
    @Test
    fun `svgComponentRegistry registers a network fetcher for remote crest URLs`() {
        val registry = svgComponentRegistry()

        assertEquals(1, registry.fetcherFactories.size)
    }
}
