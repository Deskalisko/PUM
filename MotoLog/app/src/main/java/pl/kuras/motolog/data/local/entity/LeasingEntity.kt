package pl.kuras.motolog.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import pl.kuras.motolog.domain.model.Recurrence
import pl.kuras.motolog.domain.model.RecurrenceUnit

@Entity(
    tableName = "leasing",
    foreignKeys = [
        ForeignKey(
            entity = ExpenseEntity::class,
            parentColumns = ["entryId"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class LeasingEntity(
    @PrimaryKey val entryId: Long,
    val installmentNo: Int?,
    val installmentsTotal: Int?,
    val nextDate: Long?,
    val recurrence: Recurrence,
    val intervalMonths: Int = 1,
    val endDate: Long? = null,
    val intervalUnit: RecurrenceUnit = RecurrenceUnit.MONTHS
)
