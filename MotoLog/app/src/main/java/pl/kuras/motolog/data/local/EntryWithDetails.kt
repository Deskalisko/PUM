package pl.kuras.motolog.data.local

import androidx.room.Embedded
import androidx.room.Relation
import pl.kuras.motolog.data.local.entity.EntryEntity
import pl.kuras.motolog.data.local.entity.ExpenseEntity
import pl.kuras.motolog.data.local.entity.InspectionEntity
import pl.kuras.motolog.data.local.entity.LeasingEntity
import pl.kuras.motolog.data.local.entity.OtherEntity
import pl.kuras.motolog.data.local.entity.PolicyEntity
import pl.kuras.motolog.data.local.entity.RefuelingEntity
import pl.kuras.motolog.data.local.entity.ReminderEntity
import pl.kuras.motolog.data.local.entity.ServiceEntity

data class EntryWithDetails(
    @Embedded val entry: EntryEntity,
    @Relation(parentColumn = "id", entityColumn = "entryId") val refueling: List<RefuelingEntity>,
    @Relation(parentColumn = "id", entityColumn = "entryId") val expense: List<ExpenseEntity>,
    @Relation(parentColumn = "id", entityColumn = "entryId") val policy: List<PolicyEntity>,
    @Relation(parentColumn = "id", entityColumn = "entryId") val inspection: List<InspectionEntity>,
    @Relation(parentColumn = "id", entityColumn = "entryId") val service: List<ServiceEntity>,
    @Relation(parentColumn = "id", entityColumn = "entryId") val leasing: List<LeasingEntity>,
    @Relation(parentColumn = "id", entityColumn = "entryId") val other: List<OtherEntity>,
    @Relation(parentColumn = "id", entityColumn = "entryId") val reminders: List<ReminderEntity>
)
