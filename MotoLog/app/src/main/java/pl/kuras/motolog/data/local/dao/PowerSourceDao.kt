package pl.kuras.motolog.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import pl.kuras.motolog.data.local.entity.PowerSourceEntity

@Dao
interface PowerSourceDao {
    @Query("SELECT * FROM power_source WHERE vehicleId = :vehicleId ORDER BY id")
    fun observeByVehicle(vehicleId: Long): Flow<List<PowerSourceEntity>>

    @Query("SELECT * FROM power_source WHERE vehicleId = :vehicleId ORDER BY id")
    suspend fun getByVehicle(vehicleId: Long): List<PowerSourceEntity>

    @Query("SELECT * FROM power_source WHERE id = :id")
    suspend fun getById(id: Long): PowerSourceEntity?

    @Insert
    suspend fun insert(source: PowerSourceEntity): Long

    @Update
    suspend fun update(source: PowerSourceEntity)

    @Delete
    suspend fun delete(source: PowerSourceEntity)

    @Query("DELETE FROM power_source WHERE vehicleId = :vehicleId")
    suspend fun deleteByVehicle(vehicleId: Long)
}
