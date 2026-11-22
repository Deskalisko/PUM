package pl.kuras.motolog.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import pl.kuras.motolog.domain.model.ServiceCategory

@Entity(
    tableName = "service",
    foreignKeys = [
        ForeignKey(
            entity = ExpenseEntity::class,
            parentColumns = ["entryId"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ServiceEntity(
    @PrimaryKey val entryId: Long,
    val serviceCategory: ServiceCategory,
    val workshop: String?,
    val partsCost: Long?,
    val laborCost: Long?,
    val nextDate: Long?,
    val nextOdometer: Long?
)
