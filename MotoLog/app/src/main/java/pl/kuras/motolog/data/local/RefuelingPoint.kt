package pl.kuras.motolog.data.local

data class RefuelingPoint(
    val entryId: Long,
    val date: Long,
    val odometer: Long?,
    val amount: Double,
    val isFull: Boolean,
    val wasSkipped: Boolean
)
