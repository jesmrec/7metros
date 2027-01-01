package com.example.a7metros.presentation

import coil3.ImageLoader
import coil3.SingletonImageLoader
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val presentationModule = module {
    single<ImageLoader> { SingletonImageLoader.get(get()) }
    single { CrestPreloader(get(), get()) }
    viewModel { ScoresViewModel(get(), get()) }
}
