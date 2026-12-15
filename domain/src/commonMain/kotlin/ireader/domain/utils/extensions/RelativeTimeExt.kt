package ireader.domain.utils.extensions

import kotlinx.datetime.LocalDate

expect fun LocalDate.asRelativeTimeString(
    range: ireader.domain.models.prefs.PreferenceValues.RelativeTime = ireader.domain.models.prefs.PreferenceValues.RelativeTime.Day,
    dateFormat: String = "",
): String
