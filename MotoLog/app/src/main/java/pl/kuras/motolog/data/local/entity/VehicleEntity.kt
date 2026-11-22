package pl.kuras.motolog.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vehicle",
    indices = [Index(value = ["plate"], unique = true)]
)
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val make: String,
    val model: String,
    val plate: String,
    val year: Int,
    val initialOdometer: Long,
    val photoPath: String?,
    val createdAt: Long,
    val updatedAt: Long
)
