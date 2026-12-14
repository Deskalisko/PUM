package pl.kuras.motolog.domain.logic

import pl.kuras.motolog.domain.model.FuelKind
import java.time.LocalDate

object Validation {

    fun vehicle(
        make: String,
        model: String,
        plate: String,
        year: Int,
        capacity: Double
    ): List<String> {
        val errors = mutableListOf<String>()
        if (make.trim().length < 2) errors.add("Marka musi mieć co najmniej 2 znaki.")
        if (model.trim().isEmpty()) errors.add("Model nie może być pusty.")
        if (plate.trim().length < 3) errors.add("Numer rejestracyjny musi mieć co najmniej 3 znaki.")
        val currentYear = LocalDate.now().year
        if (year < 1900 || year > currentYear + 1) errors.add("Rok musi być realistyczny.")
        if (capacity < 1.0 || capacity > 300.0) errors.add("Pojemność musi być w zakresie 1–300.")
        return errors
    }

    fun odometer(odometer: Long, previous: Long?, next: Long?): List<String> {
        val errors = mutableListOf<String>()
        if (previous != null && odometer <= previous) {
            errors.add("Przebieg musi być większy od poprzedniego.")
        }
        if (next != null && odometer >= next) {
            errors.add("Przebieg musi być mniejszy od następnego wpisu.")
        }
        return errors
    }

    fun refuelingCost(amount: Double, unitPrice: Long, cost: Long): List<String> {
        val errors = mutableListOf<String>()
        if (amount <= 0.0) errors.add("Ilość paliwa musi być większa od zera.")
        if (unitPrice <= 0L) errors.add("Cena jednostkowa musi być większa od zera.")
        if (cost <= 0L) errors.add("Koszt musi być większy od zera.")
        if (amount > 0.0 && unitPrice > 0L) {
            val expected = Math.round(amount * unitPrice)
            if (Math.abs(expected - cost) > 1L) {
                errors.add("Koszt nie zgadza się z ilością i ceną jednostkową.")
            }
        }
        return errors
    }

    fun powerSources(sources: List<Pair<FuelKind, Double?>>): List<String> {
        val errors = mutableListOf<String>()
        if (sources.isEmpty()) {
            errors.add("Pojazd musi mieć co najmniej jedno źródło zasilania.")
            return errors
        }
        if (sources.size > 2) {
            errors.add("Pojazd może mieć maksymalnie 2 źródła zasilania.")
        }
        if (sources.map { it.first }.distinct().size != sources.size) {
            errors.add("Źródła zasilania muszą być różnych rodzajów.")
        }
        if (sources.any { (_, cap) -> cap == null || cap < 1.0 || cap > 300.0 }) {
            errors.add("Pojemność każdego źródła musi być w zakresie 1–300.")
        }
        return errors
    }
}
