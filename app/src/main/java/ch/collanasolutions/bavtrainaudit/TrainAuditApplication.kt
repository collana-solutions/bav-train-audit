// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit

import android.app.Application
import ch.collanasolutions.bavtrainaudit.data.service.DataCleanupManager
import ch.collanasolutions.bavtrainaudit.di.appModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import timber.log.Timber

class TrainAuditApplication : Application() {

    /** Application-scoped coroutine scope for background tasks like cleanup. */
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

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

        // Run data cleanup on every app start (deletes data and files older than 7 days)
        applicationScope.launch {
            try {
                val cleanupManager: DataCleanupManager = get()
                cleanupManager.performCleanup()
            } catch (e: Exception) {
                Timber.e(e, "Data cleanup failed on app start")
            }
        }
    }
}
