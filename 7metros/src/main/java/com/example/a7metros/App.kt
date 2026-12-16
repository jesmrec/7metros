package com.example.a7metros

import android.app.Application
import coil3.ComponentRegistry
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.svg.SvgDecoder
import com.example.a7metros.data.dataModule
import com.example.a7metros.datasource.datasourceModule
import com.example.a7metros.domain.domainModule
import com.example.a7metros.network.networkModule
import com.example.a7metros.presentation.presentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class App : Application(), SingletonImageLoader.Factory {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@App)
            modules(networkModule, datasourceModule, dataModule, domainModule, presentationModule)
        }
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context).components(svgComponentRegistry()).build()
}

// Extracted so it can be unit-tested without a PlatformContext - this module has no
// Robolectric/instrumented test setup to construct a real Android Context from.
//
// Coil 3 ships no network-fetching capability by default (split out of the core
// artifact for multiplatform reasons, unlike Coil 2) - without OkHttpNetworkFetcherFactory
// registered here too, every remote crest URL fails at fetch time with "Unable to create
// a fetcher that supports: <url>", never reaching the SVG decoder at all. Found by
// actually running the app and seeing no crests render, not by code review.
internal fun svgComponentRegistry(): ComponentRegistry =
    ComponentRegistry.Builder()
        .add(OkHttpNetworkFetcherFactory())
        .add(SvgDecoder.Factory())
        .build()
