package pl.kuras.motolog.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import pl.kuras.motolog.data.local.dao.EntryDao
import pl.kuras.motolog.data.local.dao.ExpenseDao
import pl.kuras.motolog.data.local.dao.InspectionDao
import pl.kuras.motolog.data.local.dao.LeasingDao
import pl.kuras.motolog.data.local.dao.OtherDao
import pl.kuras.motolog.data.local.dao.PolicyDao
import pl.kuras.motolog.data.local.dao.PowerSourceDao
import pl.kuras.motolog.data.local.dao.RefuelingDao
import pl.kuras.motolog.data.local.dao.ReminderDao
import pl.kuras.motolog.data.local.dao.ServiceDao
import pl.kuras.motolog.data.local.dao.VehicleDao
import pl.kuras.motolog.data.local.entity.EntryEntity
import pl.kuras.motolog.data.local.entity.ExpenseEntity
import pl.kuras.motolog.data.local.entity.InspectionEntity
import pl.kuras.motolog.data.local.entity.LeasingEntity
import pl.kuras.motolog.data.local.entity.OtherEntity
import pl.kuras.motolog.data.local.entity.PolicyEntity
import pl.kuras.motolog.data.local.entity.PowerSourceEntity
import pl.kuras.motolog.data.local.entity.RefuelingEntity
import pl.kuras.motolog.data.local.entity.ReminderEntity
import pl.kuras.motolog.data.local.entity.ServiceEntity
import pl.kuras.motolog.data.local.entity.VehicleEntity

@Database(
    entities = [
        VehicleEntity::class,
        PowerSourceEntity::class,
        EntryEntity::class,
        RefuelingEntity::class,
        ExpenseEntity::class,
        PolicyEntity::class,
        InspectionEntity::class,
        ServiceEntity::class,
        LeasingEntity::class,
        OtherEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class MotoLogDatabase : RoomDatabase() {
    abstract fun vehicleDao(): VehicleDao
    abstract fun powerSourceDao(): PowerSourceDao
    abstract fun entryDao(): EntryDao
    abstract fun refuelingDao(): RefuelingDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun policyDao(): PolicyDao
    abstract fun inspectionDao(): InspectionDao
    abstract fun serviceDao(): ServiceDao
    abstract fun leasingDao(): LeasingDao
    abstract fun otherDao(): OtherDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        @Volatile
        private var instance: MotoLogDatabase? = null

        fun getInstance(context: Context): MotoLogDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MotoLogDatabase::class.java,
                    "motolog.db"
                )
                    .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
                    .build()
                    .also { instance = it }
            }
    }
}
