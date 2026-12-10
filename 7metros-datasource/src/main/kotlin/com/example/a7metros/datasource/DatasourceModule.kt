package com.example.a7metros.datasource

import com.example.a7metros.datasource.asobal.AsobalCurrentJornadaResolver
import com.example.a7metros.datasource.asobal.AsobalDataSource
import org.koin.dsl.module

val datasourceModule = module {
    single<DataSource> { AsobalDataSource(get(), AsobalCurrentJornadaResolver(get())) }
}
