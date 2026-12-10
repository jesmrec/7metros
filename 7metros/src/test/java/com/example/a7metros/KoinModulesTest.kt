package com.example.a7metros

import com.example.a7metros.data.dataModule
import com.example.a7metros.datasource.datasourceModule
import com.example.a7metros.domain.domainModule
import com.example.a7metros.network.networkModule
import com.example.a7metros.presentation.presentationModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.koin.test.check.checkKoinModules

@OptIn(ExperimentalCoroutinesApi::class)
class KoinModulesTest {

    // ScoresViewModel's init block launches on viewModelScope (Dispatchers.Main), which
    // has no Android Looper to back it in a plain JVM test - swap in a test dispatcher so
    // resolving that binding below doesn't crash.
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // checkKoinModules is Koin 4.2.2's deprecated-in-favor-of-verify() API, but verify()
    // relies on KSP-generated metadata this project's classic-DSL-only setup doesn't
    // produce - checkKoinModules is the one that still works for a plain module { } graph.
    @Suppress("DEPRECATION")
    @Test
    fun `combined Koin module graph resolves`() {
        checkKoinModules(listOf(networkModule, datasourceModule, dataModule, domainModule, presentationModule))
    }
}
