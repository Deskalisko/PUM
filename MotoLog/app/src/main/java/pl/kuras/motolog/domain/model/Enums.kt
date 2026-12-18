package pl.kuras.motolog.domain.model

enum class FuelKind(
    val label: String,
    val unit: String,
    val labelEn: String = label,
    val shortLabel: String = label
) {
    PETROL_95("Benzyna", "l", "Petrol", "PB"),
    PETROL_98("Benzyna", "l", "Petrol", "PB"),
    DIESEL("Diesel", "l", "Diesel", "ON"),
    LPG("LPG", "l", "LPG", "LPG"),
    ELECTRIC("Prąd", "kWh", "Electric", "EV");

    fun isPetrol(): Boolean = this == PETROL_95 || this == PETROL_98

    fun matchesCategory(other: FuelKind): Boolean =
        this == other || (isPetrol() && other.isPetrol())

    fun label(english: Boolean): String = if (english) labelEn else label

    companion object {
        val selectableValues: List<FuelKind> = listOf(PETROL_95, DIESEL, LPG, ELECTRIC)
    }
}

enum class EntryType { REFUELING, EXPENSE }

enum class ExpenseCategory(val label: String, val labelEn: String = label) {
    INSURANCE("Polisa", "Insurance"),
    INSPECTION("Przegląd", "Inspection"),
    SERVICE("Serwis", "Service"),
    LEASING("Leasing / rata", "Leasing / loan"),
    OTHER("Inny wydatek", "Other expense");

    fun label(english: Boolean): String = if (english) labelEn else label
}

enum class ServiceCategory(val label: String, val labelEn: String = label) {
    OIL_FILTERS("Olej i filtry", "Oil & filters"),
    BRAKES("Hamulce", "Brakes"),
    ENGINE("Silnik", "Engine"),
    GEARBOX_DRIVE("Skrzynia i napęd", "Gearbox & drive"),
    SUSPENSION("Zawieszenie", "Suspension"),
    STEERING("Układ kierowniczy", "Steering"),
    TIRES_WHEELS("Opony i koła", "Tires & wheels"),
    ELECTRICS_BATTERY("Elektryka i akumulator", "Electrics & battery"),
    AIR_CONDITIONING("Klimatyzacja", "Air conditioning"),
    BODY_INTERIOR("Nadwozie i wnętrze", "Body & interior");

    fun label(english: Boolean): String = if (english) labelEn else label
}

enum class Recurrence(val label: String, val labelEn: String = label) {
    NONE("Brak", "None"),
    WEEKLY("Tygodniowa", "Weekly"),
    MONTHLY("Miesięczna", "Monthly"),
    YEARLY("Roczna", "Yearly"),
    CUSTOM("Własna", "Custom");

    fun label(english: Boolean): String = if (english) labelEn else label
}

enum class RecurrenceUnit(val label: String, val labelEn: String = label) {
    WEEKS("tygodni", "weeks"),
    MONTHS("miesięcy", "months"),
    YEARS("lat", "years");

    fun label(english: Boolean): String = if (english) labelEn else label
}
