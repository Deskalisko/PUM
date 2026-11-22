package pl.kuras.motolog.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import pl.kuras.motolog.domain.model.EntryType

@Entity(
    tableName = "entry",
    foreignKeys = [
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("vehicleId"), Index("date")]
)
data class EntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val type: EntryType,
    val date: Long,
    val odometer: Long?,
    val cost: Long,
    val note: String?,
    val createdAt: Long,
    val updatedAt: Long
)
