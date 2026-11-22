package pl.kuras.motolog.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "refueling",
    foreignKeys = [
        ForeignKey(
            entity = EntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PowerSourceEntity::class,
            parentColumns = ["id"],
            childColumns = ["sourceId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("sourceId")]
)
data class RefuelingEntity(
    @PrimaryKey val entryId: Long,
    val sourceId: Long,
    val amount: Double,
    val unitPrice: Long,
    val full: Boolean,
    val skippedPrevious: Boolean
)
