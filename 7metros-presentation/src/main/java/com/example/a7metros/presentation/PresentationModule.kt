package com.example.a7metros.presentation

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val presentationModule = module {
    viewModel { ScoresViewModel(get()) }
}
