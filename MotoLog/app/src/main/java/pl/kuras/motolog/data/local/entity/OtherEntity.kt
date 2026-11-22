package pl.kuras.motolog.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import pl.kuras.motolog.domain.model.Recurrence

@Entity(
    tableName = "other_expense",
    foreignKeys = [
        ForeignKey(
            entity = ExpenseEntity::class,
            parentColumns = ["entryId"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class OtherEntity(
    @PrimaryKey val entryId: Long,
    val nextDate: Long?,
    val recurrence: Recurrence
)
