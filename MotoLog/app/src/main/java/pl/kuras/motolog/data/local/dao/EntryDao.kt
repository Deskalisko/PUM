package pl.kuras.motolog.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import pl.kuras.motolog.data.local.EntryWithDetails
import pl.kuras.motolog.data.local.entity.EntryEntity

@Dao
interface EntryDao {
    @Transaction
    @Query("SELECT * FROM entry WHERE vehicleId = :vehicleId ORDER BY date DESC, id DESC")
    fun observeByVehicle(vehicleId: Long): Flow<List<EntryWithDetails>>

    @Transaction
    @Query("SELECT * FROM entry ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<EntryWithDetails>>

    @Transaction
    @Query("SELECT * FROM entry WHERE id = :id")
    suspend fun getById(id: Long): EntryWithDetails?

    @Transaction
    @Query("SELECT * FROM entry ORDER BY date ASC, id ASC")
    suspend fun getAll(): List<EntryWithDetails>

    @Transaction
    @Query("SELECT * FROM entry WHERE vehicleId = :vehicleId ORDER BY date ASC, id ASC")
    suspend fun getByVehicle(vehicleId: Long): List<EntryWithDetails>

    @Transaction
    @Query("SELECT * FROM entry WHERE vehicleId IN (:vehicleIds) ORDER BY date ASC, id ASC")
    suspend fun getByVehicles(vehicleIds: List<Long>): List<EntryWithDetails>

    @Insert
    suspend fun insert(entry: EntryEntity): Long

    @Update
    suspend fun update(entry: EntryEntity)

    @Delete
    suspend fun delete(entry: EntryEntity)

    @Query("DELETE FROM entry WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT MAX(odometer) FROM entry WHERE vehicleId = :vehicleId")
    suspend fun maxOdometer(vehicleId: Long): Long?
}
