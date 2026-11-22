package pl.kuras.motolog.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import pl.kuras.motolog.data.local.RefuelingPoint
import pl.kuras.motolog.data.local.entity.RefuelingEntity

@Dao
interface RefuelingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(refueling: RefuelingEntity)

    @Update
    suspend fun update(refueling: RefuelingEntity)

    @Query("SELECT * FROM refueling WHERE entryId = :entryId")
    suspend fun getByEntry(entryId: Long): RefuelingEntity?

    @Query("DELETE FROM refueling WHERE entryId = :entryId")
    suspend fun deleteByEntry(entryId: Long)

    @Query("""SELECT r.entryId AS entryId, e.date AS date, e.odometer AS odometer, r.amount AS amount, r."full" AS isFull, r.skippedPrevious AS wasSkipped FROM refueling r JOIN entry e ON e.id = r.entryId WHERE r.sourceId = :sourceId AND e.vehicleId = :vehicleId ORDER BY e.date ASC, e.id ASC""")
    suspend fun pointsForSource(vehicleId: Long, sourceId: Long): List<RefuelingPoint>

    @Query("SELECT COUNT(*) FROM refueling WHERE sourceId = :sourceId")
    suspend fun countForSource(sourceId: Long): Int
}
