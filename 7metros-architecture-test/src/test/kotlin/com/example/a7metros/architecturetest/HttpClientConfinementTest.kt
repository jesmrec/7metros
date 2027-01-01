package com.example.a7metros.architecturetest

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.verify.assertFalse
import org.junit.Test

private val MODULES_OUTSIDE_NETWORK = listOf(
    "7metros",
    "7metros-domain",
    "7metros-datasource",
    "7metros-data",
    "7metros-presentation",
    "7metros-architecture-test",
)

class HttpClientConfinementTest {
    @Test
    fun `okhttp3 is not imported outside the network module`() {
        Konsist.scopeFromModules(MODULES_OUTSIDE_NETWORK)
            .imports
            .assertFalse(strict = true) { it.name.startsWith("okhttp3.") }
    }
}
