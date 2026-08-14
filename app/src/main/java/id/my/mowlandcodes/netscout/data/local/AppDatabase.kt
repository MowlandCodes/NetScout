package id.my.mowlandcodes.netscout.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import id.my.mowlandcodes.netscout.data.local.dao.AuditNoteDao
import id.my.mowlandcodes.netscout.data.local.dao.ScanSessionDao
import id.my.mowlandcodes.netscout.data.local.entity.AuditNoteEntity
import id.my.mowlandcodes.netscout.data.local.entity.CveFindingEntity
import id.my.mowlandcodes.netscout.data.local.entity.HostResultEntity
import id.my.mowlandcodes.netscout.data.local.entity.PortResultEntity
import id.my.mowlandcodes.netscout.data.local.entity.ScanSessionEntity

@Database(
    entities = [
        ScanSessionEntity::class,
        HostResultEntity::class,
        PortResultEntity::class,
        CveFindingEntity::class,
        AuditNoteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun scanSessionDao(): ScanSessionDao
    abstract fun auditNoteDao(): AuditNoteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "netscout_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
