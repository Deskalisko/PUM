package pl.kuras.motolog.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "policy",
    foreignKeys = [
        ForeignKey(
            entity = ExpenseEntity::class,
            parentColumns = ["entryId"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PolicyEntity(
    @PrimaryKey val entryId: Long,
    val insurer: String?,
    val policyNumber: String?,
    val validUntil: Long?,
    val annual: Boolean
)
