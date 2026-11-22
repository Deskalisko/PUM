package pl.kuras.motolog.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import pl.kuras.motolog.data.local.entity.PolicyEntity

@Dao
interface PolicyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(policy: PolicyEntity)

    @Update
    suspend fun update(policy: PolicyEntity)

    @Query("SELECT * FROM policy WHERE entryId = :entryId")
    suspend fun getByEntry(entryId: Long): PolicyEntity?

    @Query("DELETE FROM policy WHERE entryId = :entryId")
    suspend fun deleteByEntry(entryId: Long)
}
