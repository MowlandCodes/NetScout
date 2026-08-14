package id.my.mowlandcodes.netscout.data.local.model

import androidx.room.Embedded
import androidx.room.Relation
import id.my.mowlandcodes.netscout.data.local.entity.AuditNoteEntity
import id.my.mowlandcodes.netscout.data.local.entity.CveFindingEntity
import id.my.mowlandcodes.netscout.data.local.entity.HostResultEntity
import id.my.mowlandcodes.netscout.data.local.entity.PortResultEntity
import id.my.mowlandcodes.netscout.data.local.entity.ScanSessionEntity

data class ScanSessionWithDetails(
    @Embedded val session: ScanSessionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val hosts: List<HostResultEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val ports: List<PortResultEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val cves: List<CveFindingEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val notes: List<AuditNoteEntity>
)
