package hu.turanaplo.app

import java.math.BigDecimal

private val distancePattern = Regex("[0-9]{1,6}(?:[,.][0-9]{1,3})?")
private const val maxDistanceMeters = 1_000_000L

internal fun parseDistanceMeters(input: String): Long? {
    val value = input.trim()
    if (!distancePattern.matches(value)) return null

    return BigDecimal(value.replace(',', '.'))
        .movePointRight(3)
        .longValueExact()
        .takeIf { it in 1..maxDistanceMeters }
}

internal fun formatKilometers(meters: Long): String =
    BigDecimal.valueOf(meters, 3).stripTrailingZeros().toPlainString().replace('.', ',')
