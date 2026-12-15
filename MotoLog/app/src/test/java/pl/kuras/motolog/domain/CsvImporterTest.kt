package pl.kuras.motolog.domain

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import pl.kuras.motolog.data.local.MotoLogDatabase
import pl.kuras.motolog.data.repository.CsvImporter
import pl.kuras.motolog.data.repository.MotoLogRepository
import pl.kuras.motolog.domain.logic.CsvCodec
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.Vehicle

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CsvImporterTest {

    private lateinit var db: MotoLogDatabase
    private lateinit var repository: MotoLogRepository
    private lateinit var importer: CsvImporter

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, MotoLogDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = MotoLogRepository(db)
        importer = CsvImporter(repository)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun import_preservesExistingVehicles_skipsDuplicates_andUpdatesByEntryId() = runTest {
        repository.saveVehicle(
            Vehicle(
                id = 0L,
                make = "Honda",
                model = "CB500F",
                plate = "RZ 94MC",
                year = 2021,
                initialOdometer = 11200L,
                photoPath = null,
                sources = listOf(PowerSource(0L, 0L, FuelKind.PETROL_98, 17.1, 3.8))
            )
        )

        val csv = """
            make;model;plate;year;initial_odometer;type;date;odometer;cost;note;source_kind;amount;unit_price;source_capacity;source_consumption;full;skipped_previous;category;name;insurer;policy_number;valid_until;annual;inspection_station;inspection_next;service_category;workshop;parts_cost;labor_cost;service_next;service_next_odometer;installment_no;installments_total;leasing_next;recurrence;other_next;reminders
            Skoda;Octavia;RZ 100AA;2022;40000;REFUELING;20500;40500;25000;Miasto;PETROL_95;40.0;625;50;6.8;true;false;;;;;;;;;;;;;;;;;;;;
            Skoda;Octavia;RZ 100AA;2022;40000;EXPENSE;20505;;12000;Myjnia;;;;50;6.8;;;OTHER;Mycie;;;;;;;;;;;;;;;;NONE;;
        """.trimIndent()

        val first = importer.import(csv)
        assertEquals(1, first.vehicles)
        assertEquals(2, first.entriesAdded)
        assertEquals(0, first.entriesUpdated)
        assertEquals(0, first.entriesSkipped)
        assertEquals(2, repository.vehiclesOnce().size)

        val duplicate = importer.import(csv)
        assertEquals(0, duplicate.vehicles)
        assertEquals(0, duplicate.entriesAdded)
        assertEquals(0, duplicate.entriesUpdated)
        assertEquals(2, duplicate.entriesSkipped)
        assertEquals(2, repository.entriesOnce().size)

        val exported = CsvCodec.export(repository.vehiclesOnce(), repository.entriesOnce())
        val updatedCsv = exported.replace("25000;Miasto", "27500;Miasto po korekcie")
        val updated = importer.import(updatedCsv)
        assertEquals(0, updated.entriesAdded)
        assertEquals(1, updated.entriesUpdated)
        assertEquals(1, updated.entriesSkipped)

        val entries = repository.entriesOnce()
        assertEquals(2, entries.size)
        val ref = entries.first { it.refueling != null }
        assertEquals(27500L, ref.cost)
        assertEquals("Miasto po korekcie", ref.note)
    }
}
