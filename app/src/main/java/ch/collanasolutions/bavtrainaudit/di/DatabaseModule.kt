// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.di

import ch.collanasolutions.bavtrainaudit.data.local.database.TrainAuditDatabase
import ch.collanasolutions.bavtrainaudit.data.repository.ActiveTrainAuditRepository
import ch.collanasolutions.bavtrainaudit.data.repository.ActiveWagonDataRepository
import ch.collanasolutions.bavtrainaudit.data.repository.ActiveWagonErrorRepository
import ch.collanasolutions.bavtrainaudit.data.repository.AuditorRepository
import ch.collanasolutions.bavtrainaudit.data.repository.EvuRepository
import ch.collanasolutions.bavtrainaudit.data.repository.ImportMetadataRepository
import ch.collanasolutions.bavtrainaudit.data.repository.MeasuresRepository
import ch.collanasolutions.bavtrainaudit.data.repository.TrainStationRepository
import ch.collanasolutions.bavtrainaudit.data.repository.ErrorCatalogueRepository
import ch.collanasolutions.bavtrainaudit.data.repository.TrainBorderStationRepository
import ch.collanasolutions.bavtrainaudit.data.repository.TrainlistRepository
import ch.collanasolutions.bavtrainaudit.data.service.DataCleanupManager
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
    
    // Provide ErrorCatalogueDao
    single {
        get<TrainAuditDatabase>().errorCatalogueDao()
    }
    
    // Provide ErrorCatalogueRepository
    single {
        ErrorCatalogueRepository(get())
    }
    
    // Provide TrainlistDao
    single {
        get<TrainAuditDatabase>().trainlistDao()
    }
    
    // Provide TrainlistRepository
    single {
        TrainlistRepository(get())
    }
    
    // Provide TrainStationDao
    single {
        get<TrainAuditDatabase>().trainStationDao()
    }
    
    // Provide TrainStationRepository
    single {
        TrainStationRepository(get())
    }
    
    // Provide AuditorDao
    single {
        get<TrainAuditDatabase>().auditorDao()
    }
    
    // Provide AuditorRepository
    single {
        AuditorRepository(get())
    }
    
    // Provide TrainBorderStationDao
    single {
        get<TrainAuditDatabase>().trainBorderStationDao()
    }
    
    // Provide TrainBorderStationRepository
    single {
        TrainBorderStationRepository(get())
    }
    
    // Provide EvuDao
    single {
        get<TrainAuditDatabase>().evuDao()
    }
    
    // Provide EvuRepository
    single {
        EvuRepository(get())
    }
    
    // Provide MeasuresDao
    single {
        get<TrainAuditDatabase>().measuresDao()
    }
    
    // Provide MeasuresRepository
    single {
        MeasuresRepository(get())
    }
    
    // Provide ActiveTrainAuditDao
    single {
        get<TrainAuditDatabase>().activeTrainAuditDao()
    }
    
    // Provide ActiveTrainAuditRepository
    single {
        ActiveTrainAuditRepository(get())
    }
    
    // Provide ActiveWagonDataDao
    single {
        get<TrainAuditDatabase>().activeWagonDataDao()
    }
    
    // Provide ActiveWagonDataRepository
    single {
        ActiveWagonDataRepository(get())
    }
    
    // Provide ActiveWagonErrorDao
    single {
        get<TrainAuditDatabase>().activeWagonErrorDao()
    }
    
    // Provide ActiveWagonErrorRepository
    single {
        ActiveWagonErrorRepository(get())
    }
    
    // Provide ImportMetadataDao
    single {
        get<TrainAuditDatabase>().importMetadataDao()
    }
    
    // Provide ImportMetadataRepository
    single {
        ImportMetadataRepository(get())
    }

    // DataCleanupManager
    single {
        DataCleanupManager(
            context = androidContext(),
            trainlistDao = get(),
            activeTrainAuditDao = get()
        )
    }

    // DatabaseService
    single<DatabaseService> {
        DatabaseServiceImpl(
            // Inject DATABASE or IMPORT repositories here:
             trainlistRepository = get(),
             trainStationRepository = get(),
             evuRepository = get(),
             trainBorderStationRepository = get(),
             errorCatalogueRepository = get(),
             auditorRepository = get(),
             measuresRepository = get(),
             activeTrainAuditRepository = get(),
             activeWagonDataRepository = get(),
             activeWagonErrorRepository = get()
        )
    }
}
