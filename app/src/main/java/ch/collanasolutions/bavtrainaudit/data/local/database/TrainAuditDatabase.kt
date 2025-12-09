package ch.collanasolutions.bavtrainaudit.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import ch.collanasolutions.bavtrainaudit.data.local.dao.AuditorDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.BahnhofeDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.ErrorKatalogueDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.GrenzbahnhofeDao
import ch.collanasolutions.bavtrainaudit.data.local.dao.ZuglisteDao
import ch.collanasolutions.bavtrainaudit.data.local.entities.AuditorEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.BahnhofeEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ErrorKatalogueEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.GrenzbahnhofeEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ZuglisteEntity

/**
 * Room Database for BAV Train Audit
 * Contains all entities and provides access to DAOs
 */
@Database(
    entities = [
        ErrorKatalogueEntity::class,
        ZuglisteEntity::class,
        BahnhofeEntity::class,
        AuditorEntity::class,
        GrenzbahnhofeEntity::class
        // Add other entities here as they are created
        // TrainInspectionEntity::class,
        // WagonEntity::class,
        // WagonErrorEntity::class,
        // etc.
    ],
    version = 6,
    exportSchema = true
)
abstract class TrainAuditDatabase : RoomDatabase() {
    
    /**
     * Provides access to ErrorKatalogueDao
     */
    abstract fun errorKatalogueDao(): ErrorKatalogueDao
    
    /**
     * Provides access to ZuglisteDao
     */
    abstract fun zuglisteDao(): ZuglisteDao
    
    /**
     * Provides access to BahnhofeDao
     */
    abstract fun bahnhofeDao(): BahnhofeDao
    
    /**
     * Provides access to AuditorDao
     */
    abstract fun auditorDao(): AuditorDao
    
    /**
     * Provides access to GrenzbahnhofeDao
     */
    abstract fun grenzbahnhofeDao(): GrenzbahnhofeDao
    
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
