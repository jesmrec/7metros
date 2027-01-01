package com.example.a7metros.architecturetest

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.Test

private val MODULE_PACKAGE_ROOTS = mapOf(
    "7metros" to "com.example.a7metros",
    "7metros-domain" to "com.example.a7metros.domain",
    "7metros-network" to "com.example.a7metros.network",
    "7metros-datasource" to "com.example.a7metros.datasource",
    "7metros-data" to "com.example.a7metros.data",
    "7metros-presentation" to "com.example.a7metros.presentation",
    "7metros-architecture-test" to "com.example.a7metros.architecturetest",
)

class ModulePackageRootPlacementTest {
    @Test
    fun `every module's classes live under its expected package root`() {
        MODULE_PACKAGE_ROOTS.forEach { (module, packageRoot) ->
            Konsist.scopeFromModule(module)
                .classes()
                .assertTrue(strict = true) { it.resideInPackage("$packageRoot..") }
        }
    }
}
