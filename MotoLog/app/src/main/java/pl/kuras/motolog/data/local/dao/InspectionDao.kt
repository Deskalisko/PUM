package pl.kuras.motolog.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import pl.kuras.motolog.data.local.entity.InspectionEntity

@Dao
interface InspectionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(inspection: InspectionEntity)

    @Update
    suspend fun update(inspection: InspectionEntity)

    @Query("SELECT * FROM inspection WHERE entryId = :entryId")
    suspend fun getByEntry(entryId: Long): InspectionEntity?

    @Query("DELETE FROM inspection WHERE entryId = :entryId")
    suspend fun deleteByEntry(entryId: Long)
}
