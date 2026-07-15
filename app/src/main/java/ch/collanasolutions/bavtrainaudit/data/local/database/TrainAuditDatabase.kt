// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import ch.collanasolutions.bavtrainaudit.data.local.dao.ActiveTrainAuditDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.ActiveWagonDataDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.ActiveWagonErrorDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.AuditorDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.EvuDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.ImportMetadataDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.MeasuresDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.TrainStationDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.ErrorCatalogueDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.TrainBorderStationDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.TrainlistDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveTrainAuditEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveWagonDataEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveWagonErrorEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.AuditorEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.EvuEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ImportMetadataEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.MeasuresEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainStationEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ErrorCatalogueEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainBorderStationEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.TrainlistEntity

/**
 * Room Database for BAV Train Audit
 * Contains all entities and provides access to DAOs
 */
@Database(
    entities = [
        ErrorCatalogueEntity::class,
        TrainlistEntity::class,
        TrainStationEntity::class,
        AuditorEntity::class,
        TrainBorderStationEntity::class,
        EvuEntity::class,
        MeasuresEntity::class,
        ActiveTrainAuditEntity::class,
        ActiveWagonDataEntity::class,
        ActiveWagonErrorEntity::class,
        ImportMetadataEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class TrainAuditDatabase : RoomDatabase() {
    
    /**
     * Provides access to ErrorCatalogueDao
     */
    abstract fun errorCatalogueDao(): ErrorCatalogueDao
    
    /**
     * Provides access to TrainlistDao
     */
    abstract fun trainlistDao(): TrainlistDao
    
    /**
     * Provides access to TrainStationDao
     */
    abstract fun trainStationDao(): TrainStationDao
    
    /**
     * Provides access to AuditorDao
     */
    abstract fun auditorDao(): AuditorDao
    
    /**
     * Provides access to TrainBorderStationDao
     */
    abstract fun trainBorderStationDao(): TrainBorderStationDao
    
    /**
     * Provides access to EvuDao
     */
    abstract fun evuDao(): EvuDao
    
    /**
     * Provides access to MeasuresDao
     */
    abstract fun measuresDao(): MeasuresDao
    
    /**
     * Provides access to ActiveTrainAuditDao
     */
    abstract fun activeTrainAuditDao(): ActiveTrainAuditDao
    
    /**
     * Provides access to ActiveWagonDataDao
     */
    abstract fun activeWagonDataDao(): ActiveWagonDataDao
    
    /**
     * Provides access to ActiveWagonErrorDao
     */
    abstract fun activeWagonErrorDao(): ActiveWagonErrorDao
    
    /**
     * Provides access to ImportMetadataDao
     */
    abstract fun importMetadataDao(): ImportMetadataDao
    
    companion object {
        private const val DATABASE_NAME = "bav_train_audit.db"
        
        @Volatile
        private var INSTANCE: TrainAuditDatabase? = null
        
        /**
         * Get database instance (Singleton pattern)
         */
        fun getInstance(context: Context): TrainAuditDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TrainAuditDatabase::class.java,
                    DATABASE_NAME
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Set UTF-8 encoding for proper German character support
                            db.execSQL("PRAGMA encoding = 'UTF-8'")
                        }
                    })
                    .fallbackToDestructiveMigration() // For development only
                    .build()
                
                INSTANCE = instance
                instance
            }
        }
        
        /**
         * Clear the database instance (for testing purposes)
         */
        fun clearInstance() {
            INSTANCE = null
        }
    }
}
