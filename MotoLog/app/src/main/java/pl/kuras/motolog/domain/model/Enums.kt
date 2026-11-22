package pl.kuras.motolog.domain.model

enum class FuelKind(val label: String, val unit: String) {
    PETROL_95("Benzyna 95", "l"),
    PETROL_98("Benzyna 98", "l"),
    DIESEL("Diesel", "l"),
    LPG("LPG", "l"),
    ELECTRIC("Prąd", "kWh");

    val isElectric: Boolean get() = this == ELECTRIC
}

enum class EntryType { REFUELING, EXPENSE }

enum class ExpenseCategory(val label: String) {
    INSURANCE("Polisa"),
    INSPECTION("Przegląd"),
    SERVICE("Serwis"),
    LEASING("Leasing / rata"),
    OTHER("Inny wydatek")
}

enum class ServiceCategory(val label: String) {
    OIL_FILTERS("Olej i filtry"),
    BRAKES("Hamulce"),
    ENGINE("Silnik"),
    GEARBOX_DRIVE("Skrzynia i napęd"),
    SUSPENSION("Zawieszenie"),
    STEERING("Układ kierowniczy"),
    TIRES_WHEELS("Opony i koła"),
    ELECTRICS_BATTERY("Elektryka i akumulator"),
    AIR_CONDITIONING("Klimatyzacja"),
    BODY_INTERIOR("Nadwozie i wnętrze")
}

enum class Recurrence(val label: String) {
    NONE("Brak"),
    MONTHLY("Miesięczna"),
    YEARLY("Roczna")
}
