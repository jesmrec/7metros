package com.example.a7metros.network

import org.koin.dsl.module

val networkModule = module {
    single<NetworkClient> { OkHttpNetworkClient() }
}
