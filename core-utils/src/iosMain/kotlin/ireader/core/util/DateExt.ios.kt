package ireader.core.util

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
actual fun LocalDate.asRelativeTimeString(): String {
    val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    return when (val diffDays = this.daysUntil(today)) {
        0 -> "Today"
        1 -> "Yesterday"
        in 2..6 -> "$diffDays days ago"
        -1 -> "Tomorrow"
        else -> toString()
    }
}

actual class DateTimeFormatter actual constructor(pattern: String) {
    private val pattern: String = pattern

    fun format(dateTime: LocalDateTime): String {
        val year = dateTime.year.toString().padStart(4, '0')
        val month = dateTime.monthNumber.toString().padStart(2, '0')
        val day = dateTime.dayOfMonth.toString().padStart(2, '0')
        val hour = dateTime.hour.toString().padStart(2, '0')
        val minute = dateTime.minute.toString().padStart(2, '0')
        val second = dateTime.second.toString().padStart(2, '0')
        return pattern
            .replace("yyyy", year)
            .replace("yy", year.takeLast(2))
            .replace("MM", month)
            .replace("dd", day)
            .replace("HH", hour)
            .replace("mm", minute)
            .replace("ss", second)
    }
}

actual fun LocalDateTime.format(formatter: DateTimeFormatter): String {
    return formatter.format(this)
}
