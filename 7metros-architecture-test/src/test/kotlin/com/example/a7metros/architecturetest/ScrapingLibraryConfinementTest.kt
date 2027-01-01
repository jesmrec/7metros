package com.example.a7metros.architecturetest

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.verify.assertFalse
import org.junit.Test

private val MODULES_OUTSIDE_DATASOURCE = listOf(
    "7metros",
    "7metros-domain",
    "7metros-network",
    "7metros-data",
    "7metros-presentation",
    "7metros-architecture-test",
)

class ScrapingLibraryConfinementTest {
    @Test
    fun `jsoup is not imported outside the datasource module`() {
        Konsist.scopeFromModules(MODULES_OUTSIDE_DATASOURCE)
            .imports
            .assertFalse(strict = true) { it.name.startsWith("org.jsoup.") }
    }
}
