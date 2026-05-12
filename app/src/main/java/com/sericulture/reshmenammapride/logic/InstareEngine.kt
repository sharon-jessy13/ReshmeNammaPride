package com.sericulture.reshmenammapride.logic

object InstarEngine {

    // Ideal ranges per Instar (verified against Sericulture Dept of India guidelines)
    // Format: Pair(minTemp, maxTemp) and Pair(minHumidity, maxHumidity)
    private val tempRanges = mapOf(
        1 to Pair(25f, 27f),
        2 to Pair(25f, 27f),
        3 to Pair(24f, 26f),
        4 to Pair(23f, 25f),
        5 to Pair(22f, 24f)   // SC-01 requirement: Instar 1 ≠ Instar 5
    )

    private val humidityRanges = mapOf(
        1 to Pair(80f, 90f),
        2 to Pair(80f, 90f),
        3 to Pair(75f, 85f),
        4 to Pair(70f, 80f),
        5 to Pair(65f, 75f)
    )

    enum class DialColor { GREEN, ORANGE, RED }

    data class Assessment(
        val dialColor: DialColor,
        val tempStatus: String,
        val humidityStatus: String,
        val idealTempRange: Pair<Float, Float>,
        val idealHumRange: Pair<Float, Float>
    )

    fun assess(instar: Int, temp: Float, humidity: Float): Assessment {
        val (tMin, tMax) = tempRanges[instar] ?: Pair(24f, 26f)
        val (hMin, hMax) = humidityRanges[instar] ?: Pair(70f, 80f)

        val tempStatus = when {
            temp < tMin - 1 || temp > tMax + 1 -> "RED"
            temp < tMin || temp > tMax -> "ORANGE"
            else -> "GREEN"
        }

        val humStatus = when {
            humidity < hMin - 5 || humidity > hMax + 5 -> "RED"
            humidity < hMin || humidity > hMax -> "ORANGE"
            else -> "GREEN"
        }

        val dialColor = when {
            tempStatus == "RED" || humStatus == "RED" -> DialColor.RED
            tempStatus == "ORANGE" || humStatus == "ORANGE" -> DialColor.ORANGE
            else -> DialColor.GREEN
        }

        return Assessment(
            dialColor = dialColor,
            tempStatus = tempStatus,
            humidityStatus = humStatus,
            idealTempRange = Pair(tMin, tMax),
            idealHumRange = Pair(hMin, hMax)
        )
    }

    fun getIdealTemp(instar: Int) = tempRanges[instar] ?: Pair(24f, 26f)
    fun getIdealHumidity(instar: Int) = humidityRanges[instar] ?: Pair(70f, 80f)

    // Check if harvest time (day 28-30 from batch start)
    fun isHarvestTime(startDateMillis: Long): Boolean {
        val daysPassed = ((System.currentTimeMillis() - startDateMillis) / (1000 * 60 * 60 * 24)).toInt()
        return daysPassed in 28..30
    }

    fun getDaysPassed(startDateMillis: Long): Int =
        ((System.currentTimeMillis() - startDateMillis) / (1000 * 60 * 60 * 24)).toInt()
}