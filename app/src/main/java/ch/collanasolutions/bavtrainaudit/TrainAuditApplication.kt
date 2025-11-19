package ch.collanasolutions.bavtrainaudit

import android.app.Application
import ch.collanasolutions.bavtrainaudit.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import timber.log.Timber

class TrainAuditApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize Timber for logging
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        // Initialize Koin
        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@TrainAuditApplication)
            modules(appModule)
        }

        // BuildConfig.FLAVOR will always return 'dev', 'staging' or 'prod'.
        Timber.d("BAV Train Audit Application started in ${BuildConfig.FLAVOR} flavor")
    }
}
