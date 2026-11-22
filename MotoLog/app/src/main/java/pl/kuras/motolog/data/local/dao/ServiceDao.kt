package pl.kuras.motolog.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import pl.kuras.motolog.data.local.entity.ServiceEntity

@Dao
interface ServiceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(service: ServiceEntity)

    @Update
    suspend fun update(service: ServiceEntity)

    @Query("SELECT * FROM service WHERE entryId = :entryId")
    suspend fun getByEntry(entryId: Long): ServiceEntity?

    @Query("DELETE FROM service WHERE entryId = :entryId")
    suspend fun deleteByEntry(entryId: Long)
}
