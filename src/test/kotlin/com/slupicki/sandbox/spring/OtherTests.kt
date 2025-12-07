package com.slupicki.sandbox.spring

import de.focus_shift.jollyday.core.HolidayCalendar
import de.focus_shift.jollyday.core.HolidayManager
import de.focus_shift.jollyday.core.ManagerParameters
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.io.path.Path
import kotlin.io.path.invariantSeparatorsPathString

class OtherTests {
    @Test
    fun `path from file name`() {
        fun pathAndName(fileWithPath: String) {
            val path = Path(fileWithPath)
            val fileName = path.fileName.toString()
            val fileDir = path.parent?.invariantSeparatorsPathString
            println("File with path: $fileWithPath")
            println("File: $fileName")
            println("Path: $fileDir")
            println("Is path exist: ${fileDir.isNullOrBlank()}")
        }

        pathAndName("a/b/c/t.txt")
        println()
        pathAndName("t.txt")
    }

    @Test
    fun Jollyday() {
        val testDates = listOf(
            // 2024-12-31 - should return 2025-01-03
            Pair(LocalDate.of(2024, 12, 31), LocalDate.of(2025, 1, 3)),
            // 2024-08-14 - should return 2024-08-16
            Pair(LocalDate.of(2024, 8, 14), LocalDate.of(2024, 8, 16)),
            // 2024-12-23 - should return 2024-12-24
            Pair(LocalDate.of(2024, 12, 23), LocalDate.of(2024, 12, 24)),
            // 2024-06-07 - should return 2024-06-10
            Pair(LocalDate.of(2024, 6, 7), LocalDate.of(2024, 6, 10)),
            // 2024-07-31 - should return 2024-08-02
            Pair(LocalDate.of(2024, 7, 31), LocalDate.of(2024, 8, 2)),
        )

        testDates.forEach {
            val nextWorkingDay = getNextWorkingDay(it.first)
            println("For ${it.first} next working day is $nextWorkingDay, expected ${it.second} - ${nextWorkingDay == it.second}")
        }
    }

    val holidayManager = HolidayManager.getInstance(ManagerParameters.create(HolidayCalendar.SWITZERLAND));

    fun getNextWorkingDay(date: LocalDate): LocalDate {
        var nextDay = date.plusDays(1)
        while (isHolidayOrWeekend(nextDay)) {
            nextDay = nextDay.plusDays(1)
        }
        return nextDay
    }

    private fun isHolidayOrWeekend(date: LocalDate): Boolean {
        return holidayManager.isHoliday(date) || isWeekend(date)
    }

    private fun isWeekend(date: LocalDate): Boolean {
        val dayOfWeek = date.dayOfWeek
        return dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY
    }

}