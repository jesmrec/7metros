package com.example.a7metros.data

import com.example.a7metros.domain.ScoresRepository
import org.koin.dsl.module

val dataModule = module {
    single<ScoresRepository> { AsobalScoresRepository(get()) }
}
