package ua.steniuk.quotesapp.di

import eu.anifantakis.lib.ksafe.KSafe
import eu.anifantakis.lib.ksafe.KSafeConfig
import org.koin.dsl.module
import ua.steniuk.quotesapp.data.local.getDatabaseBuilder
import ua.steniuk.quotesapp.data.local.getRoomDatabase
import java.io.File

actual val platformModule = module {
    single {
        KSafe(
            baseDir = File(System.getProperty("user.home"), ".quotes_app"),
            config = KSafeConfig(appNamespace = "ua.steniuk.quotesapp"),
        )
    }
    single { getRoomDatabase(getDatabaseBuilder()) }
}