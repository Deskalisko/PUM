package pl.kuras.motolog.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import pl.kuras.motolog.data.local.entity.ExpenseEntity

@Dao
interface ExpenseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: ExpenseEntity)

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Query("SELECT * FROM expense WHERE entryId = :entryId")
    suspend fun getByEntry(entryId: Long): ExpenseEntity?

    @Query("DELETE FROM expense WHERE entryId = :entryId")
    suspend fun deleteByEntry(entryId: Long)
}
