package ch.collanasolutions.bavtrainaudit.di

import ch.collanasolutions.bavtrainaudit.data.local.database.TrainAuditDatabase
import ch.collanasolutions.bavtrainaudit.data.repository.ErrorKatalogueRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/**
 * Koin module for database-related dependencies
 */
val databaseModule = module {
    
    // Provide Room Database instance (singleton)
    single {
        TrainAuditDatabase.getInstance(androidContext())
    }
    
    // Provide ErrorKatalogueDao
    single {
        get<TrainAuditDatabase>().errorKatalogueDao()
    }
    
    // Provide ErrorKatalogueRepository
    single {
        ErrorKatalogueRepository(get())
    }
    
    // Add other DAOs and repositories here as they are created
}
