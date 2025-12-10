package ch.collanasolutions.bavtrainaudit.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import ch.collanasolutions.bavtrainaudit.data.local.dao.AuditorDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.EvuDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.MeasuresDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.TrainStationDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.ErrorCatalogueDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.TrainBorderStationDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.TrainlistDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.AuditorEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.EvuEntity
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
        MeasuresEntity::class
        // Add other entities here as they are created
        // TrainInspectionEntity::class,
        // WagonEntity::class,
        // WagonErrorEntity::class,
        // etc.
    ],
    version = 12,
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
    
    // Add other DAOs here as they are created
    // abstract fun trainInspectionDao(): TrainInspectionDao
    // abstract fun wagonDao(): WagonDao
    // abstract fun wagonErrorDao(): WagonErrorDao
    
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
