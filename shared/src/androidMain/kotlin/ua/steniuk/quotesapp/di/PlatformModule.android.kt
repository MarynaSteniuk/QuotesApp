package ua.steniuk.quotesapp.di

import android.content.Context
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.android.ext.koin.androidApplication
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.dsl.module
import ua.steniuk.quotesapp.data.local.getDatabaseBuilder
import ua.steniuk.quotesapp.data.local.getRoomDatabase

actual val platformModule = module {
    single { KSafe(androidApplication()) }
    single { getRoomDatabase(getDatabaseBuilder(androidApplication())) }
}

fun initKoin(context: Context) {
    startKoin {
        androidContext(context)
        modules(appModule)
    }
}