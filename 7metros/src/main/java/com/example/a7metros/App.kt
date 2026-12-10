package com.example.a7metros

import android.app.Application
import com.example.a7metros.data.dataModule
import com.example.a7metros.datasource.datasourceModule
import com.example.a7metros.domain.domainModule
import com.example.a7metros.network.networkModule
import com.example.a7metros.presentation.presentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@App)
            modules(networkModule, datasourceModule, dataModule, domainModule, presentationModule)
        }
    }
}
