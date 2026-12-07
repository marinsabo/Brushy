package hr.brushy.app.domain.model

import java.time.LocalDate

/** Child profile validation (PRODUCT_SPEC §2.3). */
object ProfileRules {
    const val MIN_BIRTH_YEAR = 2010
    const val NAME_MAX = 20
    private val NAME_CHARS = Regex("^[\\p{L} \\-]+$")

    /** Returns the trimmed name if valid, else null. */
    fun normalizeName(raw: String): String? =
        raw.trim().takeIf { it.length in 1..NAME_MAX && NAME_CHARS.matches(it) }

    fun isValidBirthYear(raw: String, currentYear: Int): Boolean {
        if (raw.length != 4 || !raw.all(Char::isDigit)) return false
        val year = raw.toIntOrNull() ?: return false
        return year in MIN_BIRTH_YEAR..currentYear
    }

    /** Age ≤ 8; the parent guide and the lab adapt to it. The quiz order does not (DECISIONS 2026-12-07). */
    fun isYoung(birthYear: Int, today: LocalDate): Boolean = today.year - birthYear <= 8
}
