package com.example.a7metros

import android.content.Context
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
import org.koin.android.ext.koin.androidContext
import org.koin.test.check.checkKoinModules
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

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
    //
    // Since presentationModule added an ImageLoader/CrestPreloader binding, this graph now
    // needs a real android.content.Context to resolve - this is a plain JVM test (no
    // Robolectric), so there's no real one to give it. A Mockito mock stands in instead;
    // Coil's ImageLoader.Builder reads context.applicationContext once while building the
    // default ImageLoader, so that single call is stubbed to return the mock itself -
    // everything else Coil might touch on it (memory/disk cache sizing) is already wrapped
    // in try/catch upstream and falls back to defaults, which is why no further stubbing is
    // needed here.
    @Suppress("DEPRECATION")
    @Test
    fun `combined Koin module graph resolves`() {
        val context = mock<Context>()
        whenever(context.applicationContext).thenReturn(context)

        checkKoinModules(
            modules = listOf(networkModule, datasourceModule, dataModule, domainModule, presentationModule),
            appDeclaration = { androidContext(context) },
        )
    }
}
