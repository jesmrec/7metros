package com.example.a7metros.architecturetest

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withNameEndingWith
import com.lemonappdev.konsist.api.ext.list.withNameStartingWith
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.Test

private const val DOMAIN_PACKAGE_PREFIX = "com.example.a7metros.domain."

class ViewModelOnlyDomainAccessTest {
    @Test
    fun `only ViewModel classes in presentation import domain types`() {
        // Production code only: test fixtures legitimately construct domain types to
        // drive a ViewModel under test, without the fixture class itself being a ViewModel.
        val presentationFiles = Konsist.scopeFromProduction("7metros-presentation", "main").files

        presentationFiles
            .filter { file -> file.functions().any { it.hasAnnotationWithName("Composable") } }
            .assertFalse(strict = true) {
                it.imports.withNameStartingWith(DOMAIN_PACKAGE_PREFIX).isNotEmpty()
            }

        presentationFiles
            .filter { it.imports.withNameStartingWith(DOMAIN_PACKAGE_PREFIX).isNotEmpty() }
            .assertTrue(strict = true) {
                it.classes().withNameEndingWith("ViewModel").isNotEmpty()
            }
    }
}
