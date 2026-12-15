package pl.kuras.motolog.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import pl.kuras.motolog.data.local.entity.ReminderEntity

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminder ORDER BY date ASC, time ASC")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminder ORDER BY date ASC, time ASC")
    suspend fun getAll(): List<ReminderEntity>

    @Query("SELECT * FROM reminder WHERE entryId = :entryId ORDER BY date ASC")
    suspend fun getByEntry(entryId: Long): List<ReminderEntity>

    @Query("SELECT * FROM reminder WHERE id = :id")
    suspend fun getById(id: Long): ReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: ReminderEntity): Long

    @Update
    suspend fun update(reminder: ReminderEntity)

    @Delete
    suspend fun delete(reminder: ReminderEntity)

    @Query("DELETE FROM reminder WHERE entryId = :entryId")
    suspend fun deleteByEntry(entryId: Long)
}
