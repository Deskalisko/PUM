package pl.kuras.motolog.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import pl.kuras.motolog.data.local.MotoLogDatabase
import pl.kuras.motolog.data.repository.MotoLogRepository
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.domain.model.PowerSource
import pl.kuras.motolog.domain.model.Vehicle

@RunWith(AndroidJUnit4::class)
class RepositoryFlowTest {

    private lateinit var db: MotoLogDatabase
    private lateinit var repository: MotoLogRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, MotoLogDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = MotoLogRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun savingVehicleAndRefuelingExposesEntryThroughRepositoryFlow() = runTest {
        val vehicleId = repository.saveVehicle(
            Vehicle(
                id = 0L,
                make = "Toyota",
                model = "Corolla",
                plate = "RZ 1KT",
                year = 2020,
                initialOdometer = 1000L,
                photoPath = null,
                sources = listOf(PowerSource(0L, 0L, FuelKind.PETROL_95, 50.0, 7.0))
            )
        )

        val vehicle = repository.vehicle(vehicleId)
        assertNotNull(vehicle)
        val sourceId = vehicle!!.sources.first().id

        repository.saveRefueling(
            entryId = null,
            vehicleId = vehicleId,
            date = 100L,
            odometer = 1200L,
            cost = 25000L,
            note = null,
            sourceId = sourceId,
            amount = 30.0,
            unitPrice = 833L,
            full = true,
            skippedPrevious = false
        )

        val entries = repository.entries(vehicleId).first()

        assertEquals(1, entries.size)
        assertEquals(25000L, entries.first().cost)
        assertEquals(1200L, entries.first().odometer)
        assertNotNull(entries.first().refueling)
        assertEquals(sourceId, entries.first().refueling!!.sourceId)
    }

    @Test
    fun deletingVehicleCascadesHistory() = runTest {
        val vehicleId = repository.saveVehicle(
            Vehicle(0L, "Honda", "CB500F", "RZ 2M45", 2020, 1000L, null, listOf(PowerSource(0L, 0L, FuelKind.PETROL_95, 17.0, 4.0)))
        )
        val vehicle = repository.vehicle(vehicleId)!!
        repository.saveRefueling(null, vehicleId, 100L, 1200L, 8000L, null, vehicle.sources.first().id, 12.0, 667L, true, false)

        repository.deleteVehicle(vehicleId)

        assertEquals(0, repository.entries(vehicleId).first().size)
    }
}
