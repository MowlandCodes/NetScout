package id.my.mowlandcodes.netscout.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_sessions")
data class ScanSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val target: String,
    val type: String,
    val timestamp: Long = System.currentTimeMillis()
)
