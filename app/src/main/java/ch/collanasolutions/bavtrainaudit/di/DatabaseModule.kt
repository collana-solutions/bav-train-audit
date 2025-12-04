package ch.collanasolutions.bavtrainaudit.di

import ch.collanasolutions.bavtrainaudit.data.local.database.TrainAuditDatabase
import ch.collanasolutions.bavtrainaudit.data.repository.AuditorRepository
import ch.collanasolutions.bavtrainaudit.data.repository.BahnhofeRepository
import ch.collanasolutions.bavtrainaudit.data.repository.ErrorKatalogueRepository
import ch.collanasolutions.bavtrainaudit.data.repository.GrenzbahnhofeRepository
import ch.collanasolutions.bavtrainaudit.data.repository.ZuglisteRepository
import ch.collanasolutions.bavtrainaudit.data.service.DatabaseService
import ch.collanasolutions.bavtrainaudit.data.service.DatabaseServiceImpl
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
    
    // Provide ZuglisteDao
    single {
        get<TrainAuditDatabase>().zuglisteDao()
    }
    
    // Provide ZuglisteRepository
    single {
        ZuglisteRepository(get())
    }
    
    // Provide BahnhofeDao
    single {
        get<TrainAuditDatabase>().bahnhofeDao()
    }
    
    // Provide BahnhofeRepository
    single {
        BahnhofeRepository(get())
    }
    
    // Provide AuditorDao
    single {
        get<TrainAuditDatabase>().auditorDao()
    }
    
    // Provide AuditorRepository
    single {
        AuditorRepository(get())
    }
    
    // Provide GrenzbahnhofeDao
    single {
        get<TrainAuditDatabase>().grenzbahnhofeDao()
    }
    
    // Provide GrenzbahnhofeRepository
    single {
        GrenzbahnhofeRepository(get())
    }
    
    // Add other DAOs and repositories here as they are created

    // DatabaseService
    single<DatabaseService> {
        DatabaseServiceImpl(
            // Inject DATABASE or IMPORT repositories here:
            // errorKatalogueRepository = get(),
            // zuglisteRepository = get(),
            // ...
        )
    }
}
