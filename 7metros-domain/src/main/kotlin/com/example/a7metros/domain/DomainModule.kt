package com.example.a7metros.domain

import org.koin.dsl.module

val domainModule = module {
    factory { GetCurrentJornadaMatchesUseCase(get()) }
}
