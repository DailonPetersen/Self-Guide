package com.selfguide.di

import org.koin.core.context.startKoin

@ObjCName("InitKoin")
fun initKoin(context: Any?) {
    startKoin {
        modules(platformModule, dataModule, domainModule, presentationModule)
    }
}