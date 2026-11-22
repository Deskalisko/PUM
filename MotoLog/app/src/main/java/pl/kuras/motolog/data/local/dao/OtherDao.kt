package pl.kuras.motolog.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import pl.kuras.motolog.data.local.entity.OtherEntity

@Dao
interface OtherDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(other: OtherEntity)

    @Update
    suspend fun update(other: OtherEntity)

    @Query("SELECT * FROM other_expense WHERE entryId = :entryId")
    suspend fun getByEntry(entryId: Long): OtherEntity?

    @Query("DELETE FROM other_expense WHERE entryId = :entryId")
    suspend fun deleteByEntry(entryId: Long)
}
