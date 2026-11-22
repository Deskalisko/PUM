package pl.kuras.motolog.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import pl.kuras.motolog.data.local.entity.LeasingEntity

@Dao
interface LeasingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(leasing: LeasingEntity)

    @Update
    suspend fun update(leasing: LeasingEntity)

    @Query("SELECT * FROM leasing WHERE entryId = :entryId")
    suspend fun getByEntry(entryId: Long): LeasingEntity?

    @Query("DELETE FROM leasing WHERE entryId = :entryId")
    suspend fun deleteByEntry(entryId: Long)
}
