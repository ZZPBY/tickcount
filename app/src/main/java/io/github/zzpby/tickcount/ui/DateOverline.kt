package io.github.zzpby.tickcount.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.domain.Lunar
import io.github.zzpby.tickcount.ui.components.rememberDateFormatter
import java.time.LocalDate

/**
 * The date that leads a root screen: the day, its weekday, and the lunar day
 * beside it when the lunar table can name one.
 */
@Composable
fun dateOverline(today: LocalDate): String {
    val formatter = rememberDateFormatter(R.string.date_format_day)
    val lunar = remember(today) { Lunar.fromSolar(today) }
    val lunarText = if (lunar != null) {
        lunarLabel(lunar.month, lunar.day, lunar.leap)
    } else {
        null
    }
    return listOfNotNull(today.format(formatter), lunarText).joinToString(" · ")
}
