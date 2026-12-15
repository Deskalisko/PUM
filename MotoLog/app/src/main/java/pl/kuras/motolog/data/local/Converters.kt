package pl.kuras.motolog.data.local

import androidx.room.TypeConverter
import pl.kuras.motolog.domain.model.EntryType
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.Recurrence
import pl.kuras.motolog.domain.model.RecurrenceUnit
import pl.kuras.motolog.domain.model.ServiceCategory

class Converters {
    @TypeConverter fun fuelKindToString(v: FuelKind): String = v.name
    @TypeConverter fun stringToFuelKind(v: String): FuelKind = FuelKind.valueOf(v)

    @TypeConverter fun entryTypeToString(v: EntryType): String = v.name
    @TypeConverter fun stringToEntryType(v: String): EntryType = EntryType.valueOf(v)

    @TypeConverter fun expenseCategoryToString(v: ExpenseCategory): String = v.name
    @TypeConverter fun stringToExpenseCategory(v: String): ExpenseCategory = ExpenseCategory.valueOf(v)

    @TypeConverter fun serviceCategoryToString(v: ServiceCategory): String = v.name
    @TypeConverter fun stringToServiceCategory(v: String): ServiceCategory = ServiceCategory.valueOf(v)

    @TypeConverter fun recurrenceToString(v: Recurrence): String = v.name
    @TypeConverter fun stringToRecurrence(v: String): Recurrence = Recurrence.valueOf(v)

    @TypeConverter fun recurrenceUnitToString(v: RecurrenceUnit): String = v.name
    @TypeConverter fun stringToRecurrenceUnit(v: String): RecurrenceUnit = RecurrenceUnit.valueOf(v)
}
