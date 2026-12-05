package com.example.domain

import java.util.Calendar
import java.util.TimeZone

/**
 * Pure-Kotlin calendar date helper safe on Android API 24+ without requiring java.time desugaring.
 * Uses Howard Hinnant's proleptic Gregorian civil-from-days / days-from-civil algorithms.
 */
@JvmInline
value class KalaDate(val epochDay: Long) : Comparable<KalaDate> {

    fun toTriple(): Triple<Int, Int, Int> {
        var z = epochDay + 719468L
        val era = (if (z >= 0L) z else z - 146096L) / 146097L
        val doe = z - era * 146097L
        val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
        var y = yoe + era * 400L
        val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
        val mp = (5L * doy + 2L) / 153L
        val d = doy - (153L * mp + 2L) / 5L + 1L
        val m = mp + if (mp < 10L) 3L else -9L
        if (m <= 2L) y += 1L
        return Triple(y.toInt(), m.toInt(), d.toInt())
    }

    val year: Int get() = toTriple().first
    val month: Int get() = toTriple().second // 1..12
    val dayOfMonth: Int get() = toTriple().third // 1..31

    /** 1 = Monday .. 7 = Sunday (ISO-8601) */
    val dayOfWeek: Int
        get() = (((epochDay + 3L) % 7L + 7L) % 7L).toInt() + 1

    fun plusDays(days: Long): KalaDate = KalaDate(epochDay + days)

    fun minusDays(days: Long): KalaDate = KalaDate(epochDay - days)

    fun toIsoString(): String {
        val (y, m, d) = toTriple()
        return "%04d-%02d-%02d".format(y, m, d)
    }

    /** Start of the ISO week (Monday). */
    fun startOfWeek(): KalaDate = minusDays((dayOfWeek - 1).toLong())

    fun weekDays(): List<KalaDate> {
        val monday = startOfWeek()
        return (0..6).map { monday.plusDays(it.toLong()) }
    }

    /** ISO-8601 week key formatted as YYYY-Www (e.g. 2026-W49). */
    fun isoWeekKey(): String {
        val thursday = startOfWeek().plusDays(3)
        val isoYear = thursday.year
        val jan1 = of(isoYear, 1, 1)
        val dayOfYear = (thursday.epochDay - jan1.epochDay).toInt() + 1
        val weekNumber = ((dayOfYear - 1) / 7) + 1
        return "%04d-W%02d".format(isoYear, weekNumber)
    }

    fun formatIndonesianHeader(): String {
        val dayName = INDONESIAN_DAYS[dayOfWeek - 1]
        val monthShort = INDONESIAN_MONTHS_SHORT[month - 1]
        return "$dayName, $dayOfMonth $monthShort"
    }

    fun formatFullIndonesian(): String {
        val dayName = INDONESIAN_DAYS[dayOfWeek - 1]
        val monthFull = INDONESIAN_MONTHS_FULL[month - 1]
        return "$dayName, $dayOfMonth $monthFull $year"
    }

    fun formatShortDayMonth(): String = "$dayOfMonth ${INDONESIAN_MONTHS_SHORT[month - 1]}"

    fun dayInitialShort(): String = INDONESIAN_DAYS_SHORT[dayOfWeek - 1]

    fun dayOneLetter(): String = INDONESIAN_DAYS_ONE_LETTER[dayOfWeek - 1]

    fun monthShortLabel(): String = INDONESIAN_MONTHS_SHORT[month - 1]

    fun formatMonthYearIndonesian(): String = "${INDONESIAN_MONTHS_FULL[month - 1]} $year"

    override fun compareTo(other: KalaDate): Int = epochDay.compareTo(other.epochDay)

    companion object {
        private val INDONESIAN_DAYS = listOf(
            "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"
        )
        private val INDONESIAN_DAYS_SHORT = listOf(
            "Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"
        )
        private val INDONESIAN_DAYS_ONE_LETTER = listOf(
            "S", "S", "R", "K", "J", "S", "M"
        )
        private val INDONESIAN_MONTHS_SHORT = listOf(
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
        )
        private val INDONESIAN_MONTHS_FULL = listOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )

        fun today(): KalaDate {
            val cal = Calendar.getInstance(TimeZone.getDefault())
            return of(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun of(year: Int, month: Int, dayOfMonth: Int): KalaDate {
            var y = year.toLong()
            val m = month.toLong()
            val d = dayOfMonth.toLong()
            if (m <= 2L) y -= 1L
            val era = (if (y >= 0L) y else y - 399L) / 400L
            val yoe = y - era * 400L
            val doy = (153L * (m + if (m > 2L) -3L else 9L) + 2L) / 5L + d - 1L
            val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
            return KalaDate(era * 146097L + doe - 719468L)
        }

        fun daysInMonth(year: Int, month: Int): Int {
            val start = of(year, month, 1)
            val next = if (month == 12) of(year + 1, 1, 1) else of(year, month + 1, 1)
            return (next.epochDay - start.epochDay).toInt()
        }

        fun shiftMonth(year: Int, month: Int, deltaMonths: Int): Pair<Int, Int> {
            val total = year * 12 + (month - 1) + deltaMonths
            val nextYear = Math.floorDiv(total, 12)
            val nextMonth = Math.floorMod(total, 12) + 1
            return nextYear to nextMonth
        }

        fun parse(isoString: String): KalaDate? {
            val parts = isoString.split("-")
            if (parts.size != 3) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            val d = parts[2].toIntOrNull() ?: return null
            if (m !in 1..12 || d !in 1..31) return null
            return of(y, m, d)
        }

        fun formatWeekRange(monday: KalaDate): String {
            val sunday = monday.plusDays(6)
            val weekNum = monday.isoWeekKey().substringAfter("W")
            return if (monday.month == sunday.month) {
                "Minggu $weekNum · ${monday.dayOfMonth}–${sunday.dayOfMonth} ${sunday.monthShortLabel()}"
            } else {
                "Minggu $weekNum · ${monday.formatShortDayMonth()} – ${sunday.formatShortDayMonth()}"
            }
        }
    }
}
