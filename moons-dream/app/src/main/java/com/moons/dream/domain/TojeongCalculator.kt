package com.moons.dream.domain

import java.time.LocalDate

class TojeongCalculator(
    private val monthTable: Map<Int, Int>,
    private val dayTable: Map<Int, Map<Int, Int>>,
) {
    fun calculate(
        birthYear: Int,
        month: Int,
        day: Int,
        queryYear: Int = LocalDate.now().year,
    ): String? {
        if (birthYear <= 0 || birthYear > queryYear) return null
        if (month !in 1..12 && month != LEAP_MONTH) return null
        if (day !in 1..31) return null

        val offset = queryYear - birthYear + 1
        if (offset < 1) return null

        val upper = mapYear(offset)
        val middle = monthTable[month] ?: return null
        val lower = dayTable[month]?.get(day) ?: return null

        return "$upper$middle$lower"
    }

    private fun mapYear(offset: Int): Int {
        val normalized = ((offset - 1) % 8 + 8) % 8
        return YEAR_CYCLE[normalized]
    }

    companion object {
        const val LEAP_MONTH = 31
        private val YEAR_CYCLE = intArrayOf(5, 6, 7, 8, 1, 2, 3, 4)
    }
}
